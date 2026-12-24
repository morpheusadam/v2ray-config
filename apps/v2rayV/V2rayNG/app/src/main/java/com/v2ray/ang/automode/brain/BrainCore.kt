package com.v2ray.ang.automode.brain

import com.tencent.mmkv.MMKV
import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.MmkvManager
import java.util.Calendar

/**
 * Brain 2.7: additive, bounded, default-safe learning on top of the Auto Mode algorithm.
 *
 * Rule for every piece in this package: the CURRENT constants stay as the default and the fallback.
 * A learned value is clamped to a safe band around the constant, and with no (or too little) data the
 * answer is EXACTLY the constant. Every entry point is wrapped so a storage failure also means "old
 * behavior". Nothing here replaces an on-phone test: the tests still run, only their budgets move.
 */
object Brain {
    /** Per-feature kill switches (default on). A false value gives exactly the pre-2.7 behavior. */
    fun on(pref: String): Boolean = try {
        MmkvManager.decodeSettingsBool(pref, true)
    } catch (_: Throwable) { true }

    fun timeoutsOn() = on(AppConfig.PREF_AUTO_BRAIN_TIMEOUTS)
    fun switchOn() = on(AppConfig.PREF_AUTO_BRAIN_SWITCH)
    fun contextOn() = on(AppConfig.PREF_AUTO_BRAIN_CONTEXT)
    fun fragmentOn() = on(AppConfig.PREF_AUTO_BRAIN_FRAGMENT)
    fun prewarmOn() = on(AppConfig.PREF_AUTO_BRAIN_PREWARM)

    @Volatile private var override: KV? = null

    /** Shared small store (own MMKV file). Tests inject an in-memory one. */
    val store: KV
        get() = override ?: MmkvKV

    internal fun useStore(kv: KV?) { override = kv }

    /** Lower factor, upper factor of a learned value around its constant. Value is returned as a Double. */
    fun clamp(v: Double, base: Double, lo: Double, hi: Double): Double = v.coerceIn(base * lo, base * hi)
}

/** Tiny string store so the logic is plain-JVM testable. */
interface KV {
    fun get(key: String): String?
    fun put(key: String, value: String)
    fun remove(key: String)
}

class MemKV : KV {
    private val m = HashMap<String, String>()
    @Synchronized override fun get(key: String): String? = m[key]
    @Synchronized override fun put(key: String, value: String) { m[key] = value }
    @Synchronized override fun remove(key: String) { m.remove(key) }
}

/** MMKV-backed store; any failure behaves as "no data" / dropped write. */
object MmkvKV : KV {
    private val mm by lazy { MMKV.mmkvWithID("AUTO_MODE_BRAIN", MMKV.MULTI_PROCESS_MODE) }
    override fun get(key: String): String? = try { mm.decodeString(key) } catch (_: Throwable) { null }
    override fun put(key: String, value: String) { try { mm.encode(key, value) } catch (_: Throwable) {} }
    override fun remove(key: String) { try { mm.removeValueForKey(key) } catch (_: Throwable) {} }
}

/** Network context: type (from the existing network key), carrier/SSID hash (inside the key) and a 6 h hour bucket. */
object NetCtx {
    enum class Kind { CELL, WIFI, UNKNOWN }

    fun kind(networkKey: String): Kind = when {
        networkKey.startsWith("op:") -> Kind.CELL
        networkKey.startsWith("wifi:") -> Kind.WIFI
        else -> Kind.UNKNOWN
    }

    /** 0..3 : 00-06, 06-12, 12-18, 18-24. */
    fun hourBucket(hour: Int): Int = hour.coerceIn(0, 23) / 6

    fun nowHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    /** The scoring context: network (type + carrier/SSID) plus hour bucket. */
    fun contextKey(networkKey: String, hour: Int = nowHour()): String = "$networkKey|h${hourBucket(hour)}"
}

/** Rolling-window quantiles. */
object Quantiles {
    /** Nearest-rank quantile of [values] (any order); null when empty. */
    fun of(values: List<Long>, q: Double): Long? {
        if (values.isEmpty()) return null
        val s = values.sorted()
        val idx = Math.ceil(q.coerceIn(0.0, 1.0) * s.size).toInt().coerceIn(1, s.size) - 1
        return s[idx]
    }

    fun ofD(values: List<Double>, q: Double): Double? {
        if (values.isEmpty()) return null
        val s = values.sorted()
        val idx = Math.ceil(q.coerceIn(0.0, 1.0) * s.size).toInt().coerceIn(1, s.size) - 1
        return s[idx]
    }
}
