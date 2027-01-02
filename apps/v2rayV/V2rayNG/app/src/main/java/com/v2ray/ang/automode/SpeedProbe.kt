package com.v2ray.ang.automode

import com.tencent.mmkv.MMKV
import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.SettingsManager
import com.v2ray.ang.util.LogUtil
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URL

/** Every probe target and threshold in one place. */
object SpeedTargets {
    const val TAG = "V2rayV-Speed"
    val FOREIGN = listOf(
        "https://speed.cloudflare.com/__down?bytes=2000000",
        "http://cachefly.cachefly.net/1mb.test",
    )
    val IRAN = listOf(
        "https://www.aparat.com/",
        "https://www.digikala.com/",
        "https://dl2.soft98.ir/",
    )
    const val MAX_BYTES = 2_000_000
    const val MAX_MS = 8_000L
    const val FOREIGN_MIN_BYTES = 256 * 1024
    const val IRAN_MIN_BYTES = 100 * 1024
}

data class SpeedResult(
    val ok: Boolean,
    val kbps: Double,
    val bytes: Long,
    val ttfbMs: Long,
    val httpCode: Int,
    val url: String,
)

data class SpeedReport(val foreign: SpeedResult?, val iranOk: Boolean) {
    fun summary(): String {
        val f = foreign?.let { "${it.kbps.toInt()} KB/s" } ?: "FAIL"
        return "foreign $f / Iran ${if (iranOk) "OK" else "FAIL"}"
    }
}

/** Downloads through the local core's SOCKS inbound (or the VPN when [proxy] is null). */
object SpeedProbe {

    /** Does data still flow? Enough bytes to get past the filter's cut after the first ~16 KB, no more. */
    fun alive(proxy: Proxy?): Boolean =
        listOf("https://speed.cloudflare.com/__down?bytes=65536", SpeedTargets.FOREIGN[1]).any { download(it, proxy, 65_536).bytes >= 32_768 }

    fun localProxy(): Proxy =
        Proxy(Proxy.Type.SOCKS, InetSocketAddress(AppConfig.LOOPBACK, SettingsManager.getSocksPort()))

    fun download(
        url: String,
        proxy: Proxy?,
        maxBytes: Int = SpeedTargets.MAX_BYTES,
        maxMs: Long = SpeedTargets.MAX_MS,
        /** How long one connect or one silent read may take. */
        waitMs: Int = 4000,
    ): SpeedResult {
        val start = System.currentTimeMillis()
        var conn: HttpURLConnection? = null
        var total = 0L
        var ttfb = -1L
        var code = -1
        try {
            val u = URL(url)
            conn = (if (proxy != null) u.openConnection(proxy) else u.openConnection()) as HttpURLConnection
            conn.connectTimeout = maxOf(5000, waitMs)
            conn.readTimeout = waitMs
            conn.instanceFollowRedirects = false
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) v2rayV")
            code = conn.responseCode
            ttfb = System.currentTimeMillis() - start
            val stream = try { conn.inputStream } catch (_: Exception) { null }
            if (stream != null) {
                val buf = ByteArray(16 * 1024)
                stream.use {
                    while (total < maxBytes && System.currentTimeMillis() - start < maxMs) {
                        val n = it.read(buf)
                        if (n < 0) break
                        total += n
                    }
                }
            }
        } catch (e: Exception) {
            LogUtil.d(SpeedTargets.TAG, "download $url failed: ${e.javaClass.simpleName}")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
        val dlMs = (System.currentTimeMillis() - start - maxOf(ttfb, 0)).coerceAtLeast(1)
        val kbps = if (total > 0) total / 1024.0 / (dlMs / 1000.0) else 0.0
        return SpeedResult(total > 0, kbps, total, ttfb, code, url)
    }

    /** First foreign target that yields at least [minBytes]; null when none does. */
    fun foreign(proxy: Proxy?, minBytes: Int = SpeedTargets.FOREIGN_MIN_BYTES, maxBytes: Int = SpeedTargets.MAX_BYTES): SpeedResult? {
        var last: SpeedResult? = null
        for (url in SpeedTargets.FOREIGN) {
            val r = download(url, proxy, maxBytes)
            last = r
            if (r.bytes >= minBytes) return r
        }
        return null.also { last?.let { l -> LogUtil.d(SpeedTargets.TAG, "foreign failed, last=${l.bytes}B") } }
    }

    /** Success when >=100 KB arrives or any 2xx/3xx answers within the time limit. */
    fun iranOk(proxy: Proxy?): Boolean {
        for (url in SpeedTargets.IRAN) {
            val r = download(url, proxy, maxBytes = SpeedTargets.IRAN_MIN_BYTES * 2, maxMs = SpeedTargets.MAX_MS)
            if (r.bytes >= SpeedTargets.IRAN_MIN_BYTES || r.httpCode in 200..399) return true
        }
        return false
    }

    /** The manual "Speed test" action. Blocking; call from an IO thread. */
    fun runFull(guid: String? = null, proxy: Proxy? = localProxy()): SpeedReport {
        val f = foreign(proxy)
        val ir = iranOk(proxy)
        val rep = SpeedReport(f, ir)
        if (guid != null && f != null) SpeedStore.put(guid, f.kbps)
        LogUtil.i(SpeedTargets.TAG, "speed test: ${rep.summary()} bytes=${f?.bytes} ttfb=${f?.ttfbMs}ms url=${f?.url}")
        return rep
    }
}

/** Last measured KB/s per config; a small positive signal for ordering. */
object SpeedStore {
    private val storage by lazy { MMKV.mmkvWithID("AUTO_MODE_KBPS", MMKV.MULTI_PROCESS_MODE) }

    fun put(guid: String, kbps: Double) {
        try { storage.encode(guid, kbps.toFloat()) } catch (_: Exception) {}
    }

    fun get(guid: String): Double =
        try { storage.decodeFloat(guid, 0f).toDouble() } catch (_: Exception) { 0.0 }

    /** 0..1 bonus: saturates at 2 MB/s. */
    fun signal(guid: String): Double = (get(guid) / 2048.0).coerceIn(0.0, 1.0)
}
