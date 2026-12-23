package com.v2ray.ang.automode

import com.tencent.mmkv.MMKV
import com.v2ray.ang.util.LogUtil
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL

/** User-tunable "good enough" range and pool size; read from MMKV, never from constants. */
object FastSettings {
    private val kv by lazy { MMKV.mmkvWithID("AUTO_MODE_FAST", MMKV.MULTI_PROCESS_MODE) }

    const val LEVEL_LOW = 0
    const val LEVEL_NORMAL = 1
    const val LEVEL_HIGH = 2
    const val LEVEL_CUSTOM = 3

    var level: Int
        get() = kv.decodeInt("level", LEVEL_NORMAL)
        set(v) { kv.encode("level", v.coerceIn(0, 3)) }
    var customPercent: Int
        get() = kv.decodeInt("customPct", 35)
        set(v) { kv.encode("customPct", v.coerceIn(10, 90)) }
    var customFloorKBps: Int
        get() = kv.decodeInt("customFloor", 250)
        set(v) { kv.encode("customFloor", v.coerceAtLeast(10)) }
    var poolTarget: Int
        get() = kv.decodeInt("pool", 6).coerceIn(3, 10)
        set(v) { kv.encode("pool", v.coerceIn(3, 10)) }

    fun ratio(): Double = when (level) {
        LEVEL_LOW -> 0.20
        LEVEL_HIGH -> 0.55
        LEVEL_CUSTOM -> customPercent / 100.0
        else -> 0.35
    }

    fun floorKBps(): Int = when (level) {
        LEVEL_LOW -> 150
        LEVEL_HIGH -> 500
        LEVEL_CUSTOM -> customFloorKBps
        else -> 250
    }

    fun thresholdKBps(lineKBps: Long): Long = maxOf((ratio() * lineKBps).toLong(), floorKBps().toLong())

    val levelLabels = listOf("کم (Low)", "نرمال (Normal)", "زیاد (High)", "سفارشی (Custom)")
}

/** Measures the phone's own line speed WITHOUT the tunnel (direct, Proxy.NO_PROXY). */
object LineBaseline {
    /** Iranian static files; edit freely. */
    val TARGETS = mutableListOf(
        "https://dl2.soft98.ir/",
        "https://cdn.asset.aparat.com/",
        "https://www.digikala.com/",
    )
    private const val MAX_MS = 4000L
    private const val REFRESH_MS = 30 * 60 * 1000L
    private const val DEFAULT_KBPS = 1024L
    private val kv by lazy { MMKV.mmkvWithID("AUTO_MODE_LINE", MMKV.MULTI_PROCESS_MODE) }

    /** Key per network; the caller supplies MCC+MNC or SSID. */
    fun cached(netKey: String): Long = kv.decodeLong("kbps_$netKey", 0)

    /** Age of the stored baseline in ms; Long.MAX_VALUE when none. */
    fun ageMs(netKey: String): Long {
        val at = kv.decodeLong("at_$netKey", 0)
        return if (at <= 0) Long.MAX_VALUE else (System.currentTimeMillis() - at).coerceAtLeast(0)
    }

    fun get(netKey: String, force: Boolean = false): Long {
        val at = kv.decodeLong("at_$netKey", 0)
        val c = cached(netKey)
        if (!force && c > 0 && System.currentTimeMillis() - at < REFRESH_MS) return c
        val m = measure()
        if (m > 0) {
            kv.encode("kbps_$netKey", m)
            kv.encode("at_$netKey", System.currentTimeMillis())
            return m
        }
        return if (c > 0) c else DEFAULT_KBPS
    }

    /** KB/s from the first target that yields data within 4 s total; 0 if all fail. */
    fun measure(): Long {
        for (t in TARGETS) {
            val kbps = runCatching { one(t) }.getOrDefault(0L)
            if (kbps > 0) { LogUtil.i(SpeedTargets.TAG, "line baseline $kbps KB/s via $t"); return kbps }
        }
        LogUtil.i(SpeedTargets.TAG, "line baseline failed, using cache/default")
        return 0
    }

    private fun one(url: String): Long {
        val c = URL(url).openConnection(Proxy.NO_PROXY) as HttpURLConnection
        c.connectTimeout = 2000
        c.readTimeout = 2000
        c.instanceFollowRedirects = true
        val t0 = System.currentTimeMillis()
        var total = 0L
        try {
            c.inputStream.use { ins ->
                val buf = ByteArray(16384)
                while (System.currentTimeMillis() - t0 < MAX_MS) {
                    val n = ins.read(buf)
                    if (n < 0) break
                    total += n
                }
            }
        } catch (_: Exception) { } finally { c.disconnect() }
        val ms = (System.currentTimeMillis() - t0).coerceAtLeast(1)
        return if (total >= 20_000) total * 1000 / ms / 1024 else 0
    }

    fun summary(lineKBps: Long, cfgKBps: Long): String {
        val pct = if (lineKBps > 0) cfgKBps * 100 / lineKBps else 0
        return "line $lineKBps KB/s, config $cfgKBps KB/s ($pct% of line)"
    }
}
