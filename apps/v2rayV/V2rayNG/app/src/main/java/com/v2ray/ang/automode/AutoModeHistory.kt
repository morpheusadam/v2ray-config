package com.v2ray.ang.automode

import android.content.Context
import android.net.wifi.WifiManager
import android.telephony.TelephonyManager
import com.tencent.mmkv.MMKV
import com.v2ray.ang.util.JsonUtil
import kotlin.math.pow

/**
 * Which configs worked on which network. Beta posteriors keyed by operator (MCC+MNC) or
 * Wi-Fi name, decayed with a 6 h half-life so yesterday's luck fades.
 */
object AutoModeHistory {
    private const val HALF_LIFE_MS = 6 * 3600_000.0
    private const val KEEP = 40

    data class Rec(
        var guid: String = "",
        var alpha: Double = 1.0,
        var beta: Double = 1.0,
        var lastOk: Long = 0,
        var ewmaMs: Double = 0.0,
        var verified: Int = 0,
    )

    private data class Book(var recs: MutableList<Rec> = mutableListOf())

    private val storage by lazy { MMKV.mmkvWithID("AUTO_MODE_HISTORY", MMKV.MULTI_PROCESS_MODE) }
    private var cacheKey: String? = null
    private var cache: Book = Book()

    @Volatile
    var networkKey: String = "unknown"

    @Suppress("DEPRECATION")
    fun refreshNetworkKey(context: Context) {
        networkKey = try {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val op = tm?.networkOperator
            if (!op.isNullOrBlank()) "op:$op" else {
                val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                "wifi:" + (wm?.connectionInfo?.ssid.orEmpty().hashCode())
            }
        } catch (_: Throwable) {
            "unknown"
        }
    }

    @Synchronized
    private fun book(): Book {
        if (cacheKey == networkKey) return cache
        cache = try {
            storage.decodeString(networkKey)?.let { JsonUtil.fromJsonSafe(it, Book::class.java) } ?: Book()
        } catch (_: Throwable) {
            Book()
        }
        @Suppress("SENSELESS_COMPARISON")
        if (cache.recs == null) cache.recs = mutableListOf()
        cacheKey = networkKey
        return cache
    }

    private fun decay(r: Rec, now: Long): Double =
        if (r.lastOk == 0L) 1.0 else 0.5.pow((now - r.lastOk).coerceAtLeast(0) / HALF_LIFE_MS)

    /** Thompson draw for a config on this network, null when it has no record. */
    @Synchronized
    fun draw(guid: String, now: Long = System.currentTimeMillis()): Double? {
        val r = book().recs.firstOrNull { it.guid == guid } ?: return null
        val d = decay(r, now)
        val a = 1 + (r.alpha - 1) * d
        val b = 1 + (r.beta - 1) * d
        // 2.7 contextual stats: blend in this context's own evidence (network + hour bucket) only once it has
        // enough samples; otherwise (a, b) is exactly the global posterior as before.
        val (ca, cb) = com.v2ray.ang.automode.brain.Contextual.adjust(networkKey, guid, a, b)
        return BetaSampler.sample(ca, cb)
    }

    /** Guids ordered best-first by one Thompson draw each; unknown guids go last. */
    @Synchronized
    fun order(guids: List<String>): List<String> {
        val now = System.currentTimeMillis()
        return guids.sortedByDrawDescending { draw(it, now) ?: -1.0 }
    }

    @Synchronized
    fun record(guid: String, ok: Boolean, ms: Long, verified: Boolean) {
        val b = book()
        val now = System.currentTimeMillis()
        var r = b.recs.firstOrNull { it.guid == guid }
        if (r == null) {
            r = Rec(guid = guid)
            b.recs.add(r)
        }
        val d = decay(r, now)
        r.alpha = 1 + (r.alpha - 1) * d
        r.beta = 1 + (r.beta - 1) * d
        if (ok) {
            r.alpha += 1.0
            r.lastOk = now
            r.ewmaMs = if (r.ewmaMs == 0.0) ms.toDouble() else 0.7 * r.ewmaMs + 0.3 * ms
            if (verified) r.verified++
        } else {
            r.beta += 1.0
        }
        if (b.recs.size > KEEP) {
            b.recs.sortByDescending { it.alpha / (it.alpha + it.beta) }
            while (b.recs.size > KEEP) b.recs.removeAt(b.recs.size - 1)
        }
        flush()
        com.v2ray.ang.automode.brain.Contextual.record(networkKey, guid, ok)
    }

    /** A DEGRADED connect: half a failure in the posterior (the config worked, but worse than before). */
    @Synchronized
    fun recordDegraded(guid: String) {
        val b = book()
        val r = b.recs.firstOrNull { it.guid == guid } ?: return
        r.beta += 0.5
        flush()
    }

    @Synchronized
    fun has(guid: String): Boolean = book().recs.any { it.guid == guid }

    @Synchronized
    fun mean(guid: String): Double =
        book().recs.firstOrNull { it.guid == guid }?.let { it.alpha / (it.alpha + it.beta) } ?: 0.5

    @Synchronized
    fun ewma(guid: String): Double = book().recs.firstOrNull { it.guid == guid }?.ewmaMs ?: 0.0

    private var lastFlush = 0L
    const val MAX_AGE_MS = 14L * 24 * 3600_000

    /** Drops records not seen working for 14 days. Returns how many went. */
    @Synchronized
    fun purgeStale(now: Long = System.currentTimeMillis()): Int {
        val b = book()
        val before = b.recs.size
        b.recs.removeAll { it.lastOk > 0 && now - it.lastOk > MAX_AGE_MS }
        if (b.recs.size != before) flushNow()
        return before - b.recs.size
    }

    /** Shrinks the MMKV file after a purge (MMKV only reclaims space on trim). */
    @Synchronized
    fun compact() {
        try { storage.trim(); storage.clearMemoryCache() } catch (_: Throwable) {}
    }

    private fun flush() {
        val now = System.currentTimeMillis()
        if (now - lastFlush < 2000) return
        lastFlush = now
        try { storage.encode(networkKey, JsonUtil.toJson(cache)) } catch (_: Throwable) {}
    }

    @Synchronized
    fun flushNow() {
        try { storage.encode(networkKey, JsonUtil.toJson(book())) } catch (_: Throwable) {}
    }
}
