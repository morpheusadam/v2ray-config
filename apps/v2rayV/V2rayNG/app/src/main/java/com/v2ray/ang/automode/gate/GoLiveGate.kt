package com.v2ray.ang.automode.gate

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.AutoModeSpeedTester
import com.v2ray.ang.automode.LineLatency
import com.v2ray.ang.automode.V3Tuning
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.SocketTimeoutException
import java.net.URL
import java.util.concurrent.atomic.AtomicLong

/**
 * The go-live gate (v3 spec 2.1): one throwaway core per config, G1-G3 in parallel, G4 download
 * as soon as G1 passes, G5 speed gate on the result. Hard cap [V3Tuning.GATE_CAP_MS] in total.
 */
object GoLiveGate {

    data class Outcome(
        val verdict: GateVerdict,
        val reason: GateFail?,
        val kbps: Double,
        val bytes: Long,
        val ms: Long,
        val dnsFallback: Boolean,
    )

    private const val G1_URL = "https://www.gstatic.com/generate_204"
    private const val G3_URL = "https://www.cloudflare.com/cdn-cgi/trace"
    private const val G3_IRAN_URL = "https://www.aparat.com/"

    /** A filtered site that answers with a real page. The cookie skips the consent page shown in Europe. */
    private const val WEB_URL = "https://www.youtube.com/"
    private const val WEB_COOKIE = "SOCS=CAI"

    /** Past the point where the filter cuts a connection it lets start (about 16 KB). */
    private const val USABLE_BYTES = 32 * 1024L

    private class Progress {
        val bytes = AtomicLong(0)
        @Volatile var firstAt = 0L
        @Volatile var lastAt = 0L
    }

    /**
     * @param thresholdFor maps this run's own sample (KB/s) to the KB/s needed to pass (G5).
     */
    suspend fun run(
        context: Context,
        guid: String,
        iranMode: Boolean,
        /** Once, as soon as a filtered site opened and some data flowed: good enough to connect, before the verdict. */
        onUsable: () -> Unit = {},
        thresholdFor: (sampleKBps: Double) -> Long,
    ): Outcome = withContext(Dispatchers.IO) {
        val t0 = System.currentTimeMillis()
        val deadline = t0 + LineLatency.scale(V3Tuning.GATE_CAP_MS)
        val stepMs = LineLatency.scale(V3Tuning.STEP_MS.toLong())
        fun left() = (deadline - System.currentTimeMillis()).coerceAtLeast(0)
        fun elapsed() = System.currentTimeMillis() - t0
        fun fail(r: GateFail, dnsFb: Boolean = false) =
            Outcome(GateVerdict.FAIL, r, 0.0, 0, elapsed(), dnsFb)

        val warm = try { AutoModeSpeedTester.start(context, guid) } catch (_: Throwable) { null }
        if (warm == null || !warm.usable) {
            warm?.stop()
            return@withContext fail(GateFail.HTTP)
        }
        val proxy = warm.proxy!!
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val prog = Progress()
            // One connection settles most candidates: a filtered page that opens and keeps flowing. Only then the rest.
            val webBytes = AtomicLong(0)
            val first = scope.async {
                if (iranMode) httpOk(proxy, G1_URL, minOf(stepMs, left())) else page(proxy, webBytes, minOf(stepMs, left()))
            }
            if (!(withTimeoutOrNull(left()) { first.await() } ?: false)) return@withContext fail(GateFail.HTTP)
            val dDns = scope.async { dns(proxy, left()) }
            val d3 = scope.async { httpOk(proxy, if (iranMode) G3_IRAN_URL else G3_URL, minOf(stepMs, left())) }
            val dl = scope.async {
                download(proxy, prog, deadline)
            }
            if (!iranMode) scope.launch {
                while (webBytes.get() + prog.bytes.get() < USABLE_BYTES) delay(50)
                onUsable()
            }
            withTimeoutOrNull(left()) { dl.await() }
            val dnsRes = withTimeoutOrNull(left()) { dDns.await() } ?: DnsResult.FAIL
            val g3 = withTimeoutOrNull(left()) { d3.await() } ?: false

            val bytes = prog.bytes.get()
            val kbps = kbpsOf(prog)
            val steps = GateSteps(true, dnsRes, g3, bytes, kbps)
            val res = GateLogic.verdict(steps, thresholdFor(kbps))
            Outcome(res.verdict, res.reason, kbps, bytes, elapsed(), res.dnsFallback)
        } finally {
            scope.cancel()
            warm.stop()
        }
    }

    private fun kbpsOf(p: Progress): Double {
        val b = p.bytes.get()
        if (b <= 0 || p.firstAt == 0L) return 0.0
        val ms = (p.lastAt - p.firstAt).coerceAtLeast(50)
        return (b / 1024.0) / (ms / 1000.0)
    }

    private fun open(proxy: Proxy, url: String, timeoutMs: Int, doh: Boolean = false): HttpURLConnection {
        val c = URL(url).openConnection(proxy) as HttpURLConnection
        c.connectTimeout = timeoutMs
        c.readTimeout = timeoutMs
        c.useCaches = false
        c.instanceFollowRedirects = false
        c.setRequestProperty("User-Agent", "Mozilla/5.0")
        if (doh) c.setRequestProperty("Accept", "application/dns-json")
        return c
    }

    private fun httpOk(proxy: Proxy, url: String, budgetMs: Long): Boolean {
        if (budgetMs <= 100) return false
        var c: HttpURLConnection? = null
        return try {
            c = open(proxy, url, budgetMs.toInt())
            val code = c.responseCode
            code in 200..399
        } catch (_: Throwable) { false } finally { try { c?.disconnect() } catch (_: Throwable) {} }
    }

    /** True when the page answered; [seen] counts what arrived, up to [USABLE_BYTES]. */
    private fun page(proxy: Proxy, seen: AtomicLong, budgetMs: Long): Boolean {
        if (budgetMs <= 100) return false
        var c: HttpURLConnection? = null
        return try {
            c = open(proxy, WEB_URL, budgetMs.toInt())
            c.setRequestProperty("Cookie", WEB_COOKIE)
            if (c.responseCode !in 200..399) return false
            try {
                val buf = ByteArray(8 * 1024)
                c.inputStream.use { while (seen.get() < USABLE_BYTES) { val n = it.read(buf); if (n < 0) break; seen.addAndGet(n.toLong()) } }
            } catch (_: java.io.IOException) {} // cut off after it opened: the download below decides
            true
        } catch (_: Throwable) { false } finally { try { c?.disconnect() } catch (_: Throwable) {} }
    }

    private fun dohOk(proxy: Proxy, url: String, budgetMs: Long): Boolean {
        if (budgetMs <= 100) return false
        var c: HttpURLConnection? = null
        return try {
            c = open(proxy, url, budgetMs.toInt(), doh = true)
            if (c.responseCode != 200) return false
            val body = c.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
            body.contains("\"Answer\"")
        } catch (_: Throwable) { false } finally { try { c?.disconnect() } catch (_: Throwable) {} }
    }

    private fun dns(proxy: Proxy, leftMs: Long): DnsResult {
        val stepMs = LineLatency.scale(V3Tuning.STEP_MS.toLong())
        val step = minOf(stepMs, leftMs)
        if (dohOk(proxy, V3Tuning.DOH_PRIMARY, step)) return DnsResult.PRIMARY
        val rest = minOf(stepMs, leftMs - step)
        return if (dohOk(proxy, V3Tuning.DOH_FALLBACK, maxOf(rest, 1000))) DnsResult.FALLBACK else DnsResult.FAIL
    }

    /** G4: up to 256 KB, aborted early when it stalls; counters live in [prog]. */
    private fun download(proxy: Proxy, prog: Progress, deadline: Long) {
        val stallMs = LineLatency.scale(V3Tuning.STALL_WINDOW_MS)
        for (url in V3Tuning.DOWNLOADS) {
            if (prog.bytes.get() > 0) return
            val budget = deadline - System.currentTimeMillis()
            if (budget < 500) return
            var c: HttpURLConnection? = null
            try {
                c = open(proxy, url, minOf(budget, LineLatency.scale(V3Tuning.STEP_MS.toLong())).toInt())
                c.readTimeout = stallMs.toInt()
                if (c.responseCode != 200) continue
                val stall = StallDetector(windowMs = stallMs)
                val buf = ByteArray(16 * 1024)
                c.inputStream.use { ins ->
                    while (prog.bytes.get() < V3Tuning.GATE_BYTES && System.currentTimeMillis() < deadline) {
                        val n = try { ins.read(buf) } catch (_: SocketTimeoutException) { -2 }
                        val now = System.currentTimeMillis()
                        if (n == -2) { stall.feed(0, now); break }
                        if (n < 0) break
                        if (prog.firstAt == 0L) prog.firstAt = now
                        prog.bytes.addAndGet(n.toLong())
                        prog.lastAt = now
                        if (stall.feed(n.toLong(), now)) break
                    }
                }
                return
            } catch (e: Throwable) {
                LogUtil.d(AppConfig.TAG, "gate download: ${e.javaClass.simpleName}")
            } finally { try { c?.disconnect() } catch (_: Throwable) {} }
        }
    }
}
