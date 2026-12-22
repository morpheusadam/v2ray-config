package com.v2ray.ang.automode

import kotlin.math.abs

/**
 * Decides which pings are lies.
 *
 * A proxied request that completes in under ~120 ms from a phone is almost always the
 * local network answering on the proxy's behalf (a transparent interceptor or a captive
 * resolver), and several different hosts reporting the same ping to the millisecond is the
 * same thing seen from the other side. Both are marked suspect; suspect pings are never
 * evidence of speed. A trustworthy ping is worth only a small tiebreak.
 */
object PingCensor {
    const val MIN_PLAUSIBLE_MS = 120L
    const val RAISED_FLOOR_MS = 200L
    const val IRAN_FLOOR_MS = 15L
    const val PING_TTL_MS = 30L * 60_000
    fun isFresh(measuredAt: Long, now: Long = System.currentTimeMillis()) = now - measuredAt in 0..PING_TTL_MS
    const val IDENT_N = 4
    const val IDENT_TOL_MS = 2L

    /** Floor for one run: raised when a third of its results sit under the normal one. */
    fun floorFor(results: Collection<Long>, base: Long = MIN_PLAUSIBLE_MS): Long {
        val ok = results.filter { it > 0 }
        if (ok.size < 6) return base
        val under = ok.count { it < base }
        return if (under * 10 > ok.size * 3) maxOf(base, RAISED_FLOOR_MS) else base
    }

    fun belowFloor(ms: Long, floor: Long = MIN_PLAUSIBLE_MS): Boolean = ms in 1 until floor

    /** Keys whose ping belongs to a cluster of at least [IDENT_N] results within the tolerance. */
    fun identicalCluster(pings: Map<String, Long>, n: Int = IDENT_N, tol: Long = IDENT_TOL_MS): Set<String> {
        val sorted = pings.entries.filter { it.value > 0 }.sortedBy { it.value }
        val out = HashSet<String>()
        var i = 0
        while (i < sorted.size) {
            var j = i
            while (j + 1 < sorted.size && abs(sorted[j + 1].value - sorted[i].value) <= tol) j++
            if (j - i + 1 >= n) for (k in i..j) out.add(sorted[k].key)
            i = j + 1
        }
        return out
    }

    fun isSuspect(ms: Long, key: String, pings: Map<String, Long>, floor: Long = MIN_PLAUSIBLE_MS): Boolean =
        belowFloor(ms, floor) || key in identicalCluster(pings)

    /** Ping term for ordering: nothing when suspect, else a tiny tiebreak in 0..PING_TIEBREAK. */
    fun tiebreak(ms: Long, suspect: Boolean): Double =
        if (suspect || ms <= 0) 0.0 else ScoreWeights.PING_TIEBREAK / (1.0 + ms / 1500.0)
}
