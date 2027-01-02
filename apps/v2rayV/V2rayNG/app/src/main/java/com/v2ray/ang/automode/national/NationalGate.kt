package com.v2ray.ang.automode.national

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.AutoModeSpeedTester
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.SocketTimeoutException
import java.net.URL
import java.util.concurrent.atomic.AtomicLong

/**
 * The relaxed go-live gate for national mode. On a tiered line a working config is slow, so the
 * normal gate's thresholds would reject exactly what we want: here a PASS is 64 KB down inside a
 * 10 s cap and a trickle is a SOFT result (see [NationalGateLogic]). Upload is measured too,
 * because a CDN-fronted config that downloads but cannot upload is useless for anything but reading.
 * [com.v2ray.ang.automode.gate.GoLiveGate] stays untouched.
 */
object NationalGate {
    private const val G1_URL = "https://www.gstatic.com/generate_204"
    private const val DOWN_URL = "https://speed.cloudflare.com/__down?bytes=262144"
    private const val DOWN_URL_B = "https://cachefly.cachefly.net/1mb.test"
    private const val UP_URL = "https://speed.cloudflare.com/__up"
    private const val STEP_MS = 10_000
    private const val DOH_URL = "https://cloudflare-dns.com/dns-query?name=www.gstatic.com&type=A"

    data class Outcome(val verdict: NVerdict, val downBytes: Long, val upBytes: Long, val ms: Long, val dnsFallback: Boolean = false, val kbps: Double = 0.0)

    suspend fun run(context: Context, guid: String, needUpload: Boolean): Outcome = withContext(Dispatchers.IO) {
        val t0 = System.currentTimeMillis()
        val deadline = t0 + NationalGateLogic.CAP_MS
        fun left() = (deadline - System.currentTimeMillis()).coerceAtLeast(0)
        fun elapsed() = System.currentTimeMillis() - t0
        fun fail() = Outcome(NVerdict.FAIL, 0, 0, elapsed())

        val warm = try { AutoModeSpeedTester.start(context, guid) } catch (_: Throwable) { null }
        if (warm == null || !warm.usable) {
            warm?.stop()
            return@withContext fail()
        }
        val proxy = warm.proxy!!
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            var g1 = httpOk(proxy, G1_URL, minOf(STEP_MS.toLong(), left()))
            var viaDoh = false
            if (!g1 && NationalGateLogic.shouldRetryViaDoh(false, false, left())) {
                // P5: the first request may have died only on DNS (poisoned/timeout). One DoH lookup through the tunnel,
                // then one retry by IP. Bounded by the gate's own cap; a pass is flagged dnsFallback.
                val ip = dohLookup(proxy, minOf(STEP_MS.toLong(), left()))
                if (ip != null && httpOk(proxy, "http://$ip/generate_204", minOf(STEP_MS.toLong(), left()), "www.gstatic.com")) {
                    g1 = true; viaDoh = true
                }
            }
            if (!g1) return@withContext fail()
            val down = AtomicLong(0)
            val up = AtomicLong(0)
            val downMs = AtomicLong(0)
            val dl = scope.async { download(proxy, down, downMs, deadline) }
            val ul = scope.async { if (needUpload) upload(proxy, up, deadline) }
            withTimeoutOrNull(left()) { dl.await() }
            withTimeoutOrNull(left()) { ul.await() }
            val d = down.get()
            val u = up.get()
            Outcome(NationalGateLogic.verdict(true, d, u, needUpload, viaDoh), d, u, elapsed(), viaDoh, d / 1024.0 / (downMs.get().coerceAtLeast(1) / 1000.0))
        } finally {
            scope.cancel()
            warm.stop()
        }
    }

    private fun open(proxy: Proxy, url: String, timeoutMs: Int): HttpURLConnection {
        val c = URL(url).openConnection(proxy) as HttpURLConnection
        c.connectTimeout = timeoutMs
        c.readTimeout = timeoutMs
        c.useCaches = false
        c.instanceFollowRedirects = false
        c.setRequestProperty("User-Agent", "Mozilla/5.0")
        return c
    }

    private fun dohLookup(proxy: Proxy, budgetMs: Long): String? {
        if (budgetMs <= 100) return null
        var c: HttpURLConnection? = null
        return try {
            c = open(proxy, DOH_URL, budgetMs.toInt())
            c.setRequestProperty("Accept", "application/dns-json")
            if (c.responseCode != 200) null
            else NationalGateLogic.firstPublicA(c.inputStream.bufferedReader().readText().take(4096))
        } catch (_: Throwable) { null } finally { try { c?.disconnect() } catch (_: Throwable) {} }
    }

    private fun httpOk(proxy: Proxy, url: String, budgetMs: Long, hostHeader: String? = null): Boolean {
        if (budgetMs <= 100) return false
        var c: HttpURLConnection? = null
        return try {
            c = open(proxy, url, budgetMs.toInt())
            if (hostHeader != null) c.setRequestProperty("Host", hostHeader)
            c.responseCode in 200..399
        } catch (_: Throwable) { false } finally { try { c?.disconnect() } catch (_: Throwable) {} }
    }

    /** [ms] = time from the answer's headers to the last byte, so [Outcome.kbps] compares with SpeedProbe's. */
    private fun download(proxy: Proxy, bytes: AtomicLong, ms: AtomicLong, deadline: Long) {
        for (url in listOf(DOWN_URL, DOWN_URL_B)) {
            if (bytes.get() > 0) return
            val budget = deadline - System.currentTimeMillis()
            if (budget < 500) return
            var c: HttpURLConnection? = null
            try {
                c = open(proxy, url, minOf(budget, STEP_MS.toLong()).toInt())
                if (c.responseCode != 200) continue
                val t0 = System.currentTimeMillis()
                val buf = ByteArray(16 * 1024)
                c.inputStream.use { ins ->
                    // Slow is fine; the only limits are the byte target and the wall-clock cap.
                    while (bytes.get() < NationalGateLogic.PASS_BYTES * 2 && System.currentTimeMillis() < deadline) {
                        val n = try { ins.read(buf) } catch (_: SocketTimeoutException) { -1 }
                        if (n < 0) break
                        bytes.addAndGet(n.toLong())
                        ms.set(System.currentTimeMillis() - t0)
                    }
                    ms.set(System.currentTimeMillis() - t0) // a stall at the end counts too, as in SpeedProbe
                }
                return
            } catch (e: Throwable) {
                LogUtil.d(AppConfig.TAG, "national gate download: ${e.javaClass.simpleName}")
            } finally { try { c?.disconnect() } catch (_: Throwable) {} }
        }
    }

    /** Posts [NationalGateLogic.UPLOAD_BYTES] and counts them only when the server answers 2xx. */
    private fun upload(proxy: Proxy, bytes: AtomicLong, deadline: Long) {
        val budget = deadline - System.currentTimeMillis()
        if (budget < 500) return
        var c: HttpURLConnection? = null
        try {
            c = open(proxy, UP_URL, minOf(budget, 8_000L).toInt())
            c.requestMethod = "POST"
            c.doOutput = true
            c.setFixedLengthStreamingMode(NationalGateLogic.UPLOAD_BYTES)
            c.outputStream.use { it.write(ByteArray(NationalGateLogic.UPLOAD_BYTES)) }
            if (c.responseCode in 200..299) bytes.addAndGet(NationalGateLogic.UPLOAD_BYTES.toLong())
        } catch (e: Throwable) {
            LogUtil.d(AppConfig.TAG, "national gate upload: ${e.javaClass.simpleName}")
        } finally { try { c?.disconnect() } catch (_: Throwable) {} }
    }
}
