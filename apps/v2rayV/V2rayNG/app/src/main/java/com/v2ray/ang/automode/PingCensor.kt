package com.v2ray.ang.automode

import kotlin.math.abs

/**
 * Decides which pings are lies.
 *
 * Several different hosts reporting the same ping to the millisecond is the local network
 * answering on the proxy's behalf; that is marked suspect, and suspect pings are never
 * evidence of speed. A trustworthy ping is worth only a small tiebreak.
 *
 * The old "under 120 ms = fake" rule was dropped on the 23 Dec lab data: fast is not fake
 * (half of the <120 ms TCP passers worked), so there is no general floor any more
 * ([MIN_PLAUSIBLE_MS] = 0); only the Iranian-address floor remains.
 */
object PingCensor {
    const val MIN_PLAUSIBLE_MS = 0L
    const val IRAN_FLOOR_MS = 15L
    const val PING_TTL_MS = 30L * 60_000
    fun isFresh(measuredAt: Long, now: Long = System.currentTimeMillis()) = now - measuredAt in 0..PING_TTL_MS
    const val IDENT_N = 4
    const val IDENT_TOL_MS = 2L

    /** Floor for one run: none (see class doc). */
    fun floorFor(@Suppress("UNUSED_PARAMETER") results: Collection<Long>, base: Long = MIN_PLAUSIBLE_MS): Long = base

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
