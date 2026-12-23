package com.v2ray.ang.automode.health

import kotlin.math.abs

/**
 * Per config and per network: what this config normally does (gate RTT in ms, throughput in KB/s).
 * Pure and clock-injected so it is unit-testable; [HealthGuard] persists it through MmkvBook.
 *
 * A baseline is an EWMA (alpha 0.3) of the RTT and the throughput plus an EWMA of the absolute
 * RTT deviation. A BAD sample is never merged: it is stored as a strike instead.
 */
class HealthBaseline(
    private val now: () -> Long = { System.currentTimeMillis() },
    private val maxEntries: Int = MAX_ENTRIES,
) {
    data class Snapshot(val rttMs: Double, val rttDev: Double, val kbps: Double, val samples: Int, val updated: Long)

    /** [verdict] was judged against [before] (the baseline as it stood, before this sample). */
    data class Outcome(val verdict: Health, val before: Snapshot?, val strikeHandoff: Boolean)

    private class E(
        val key: String, val net: String,
        var rtt: Double = 0.0, var dev: Double = 0.0, var kbps: Double = 0.0, var samples: Int = 0,
        var updated: Long = 0, var strike1: Long = 0, var strike2: Long = 0, var demotedUntil: Long = 0,
    )

    private val map = LinkedHashMap<String, E>()

    private fun k(key: String, net: String) = "$key@$net"
    private fun fresh(e: E) = now() - e.updated <= STALE_MS

    fun size(): Int = map.size

    fun get(key: String, net: String): Snapshot? {
        val e = map[k(key, net)] ?: return null
        if (!fresh(e) || e.samples <= 0) return null
        return Snapshot(e.rtt, e.dev, e.kbps, e.samples, e.updated)
    }

    private fun entry(key: String, net: String): E {
        val id = k(key, net)
        var e = map[id]
        if (e != null && !fresh(e)) { map.remove(id); e = null }
        if (e == null) { e = E(key.clean(), net.clean(), updated = now()); map[id] = e; trim() }
        return e
    }

    private fun String.clean() = replace('\t', ' ').replace('\n', ' ')

    private fun trim() {
        while (map.size > maxEntries) {
            val oldest = map.entries.minByOrNull { it.value.updated } ?: return
            map.remove(oldest.key)
        }
    }

    /** Merges one sample. [alpha] 0.3 normally, smaller for a gentle merge. kbps <= 0 = no speed sample. */
    fun update(key: String, net: String, rttMs: Long, kbps: Double, alpha: Double = ALPHA) {
        val e = entry(key, net)
        if (rttMs > 0) {
            if (e.samples == 0 || e.rtt <= 0.0) { e.rtt = rttMs.toDouble(); e.dev = 0.0 }
            else {
                e.dev = alpha * abs(rttMs - e.rtt) + (1 - alpha) * e.dev
                e.rtt = alpha * rttMs + (1 - alpha) * e.rtt
            }
        }
        if (kbps > 0) e.kbps = if (e.kbps <= 0.0) kbps else alpha * kbps + (1 - alpha) * e.kbps
        e.samples++
        e.updated = now()
        trim()
    }

    /** Records a BAD strike. True when this is the 2nd strike inside 24 h (hand to the zombie demote path). */
    fun strike(key: String, net: String): Boolean {
        val e = entry(key, net)
        val t = now()
        e.updated = t
        return if (e.strike1 != 0L && t - e.strike1 <= STRIKE_WINDOW_MS) {
            e.strike1 = 0; e.strike2 = 0
            true
        } else {
            e.strike1 = t
            false
        }
    }

    fun demoteLite(key: String, net: String, forMs: Long = DEMOTE_MS) {
        val e = entry(key, net)
        e.demotedUntil = now() + forMs
        e.updated = now()
    }

    fun isDemotedLite(key: String, net: String): Boolean = (map[k(key, net)]?.demotedUntil ?: 0L) > now()

    /**
     * Judges the sample against the baseline as it stands, THEN updates: STABLE/UNKNOWN merge fully,
     * DEGRADED merges gently and marks demoted-lite, BAD is not merged and becomes a strike.
     */
    fun observe(key: String, net: String, rttMs: Long, kbps: Double, probeOk: Boolean = true, merge: Boolean = true): Outcome {
        val before = get(key, net)
        val v = HealthVerdict.judge(before, rttMs, kbps, probeOk)
        var handoff = false
        when (v) {
            Health.STABLE, Health.UNKNOWN -> if (merge && probeOk) update(key, net, rttMs, kbps)
            Health.DEGRADED -> if (merge) { update(key, net, rttMs, kbps, GENTLE_ALPHA); demoteLite(key, net) }
            Health.BAD -> if (merge) handoff = strike(key, net)
        }
        return Outcome(v, before, handoff)
    }

    fun serialize(): String {
        val t = now()
        return map.values.filter { t - it.updated <= STALE_MS }.joinToString("\n") {
            listOf(it.key, it.net, it.rtt, it.dev, it.kbps, it.samples, it.updated, it.strike1, it.strike2, it.demotedUntil).joinToString("\t")
        }
    }

    fun load(s: String) {
        map.clear()
        for (line in s.lineSequence()) {
            val f = line.split("\t")
            if (f.size < 10) continue
            val e = E(
                f[0], f[1], f[2].toDoubleOrNull() ?: continue, f[3].toDoubleOrNull() ?: 0.0, f[4].toDoubleOrNull() ?: 0.0,
                f[5].toIntOrNull() ?: 0, f[6].toLongOrNull() ?: continue, f[7].toLongOrNull() ?: 0, f[8].toLongOrNull() ?: 0,
                f[9].toLongOrNull() ?: 0,
            )
            if (!fresh(e)) continue
            map[k(e.key, e.net)] = e
        }
        trim()
    }

    companion object {
        const val ALPHA = 0.3
        const val GENTLE_ALPHA = 0.1
        const val MAX_ENTRIES = 300
        const val STALE_MS = 14L * 24 * 3_600_000
        const val STRIKE_WINDOW_MS = 24L * 3_600_000
        const val DEMOTE_MS = 6L * 3_600_000
    }
}
