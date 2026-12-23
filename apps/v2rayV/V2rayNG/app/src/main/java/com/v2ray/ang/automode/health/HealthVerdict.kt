package com.v2ray.ang.automode.health

enum class Health { STABLE, DEGRADED, BAD, UNKNOWN }

/** Pure verdict: how does this connect compare with what the config did before. */
object HealthVerdict {
    const val MIN_SAMPLES = 3
    const val RTT_STABLE_X = 1.5
    const val RTT_BAD_X = 3.0
    const val SPEED_STABLE_X = 0.6
    const val SPEED_BAD_X = 0.3

    /**
     * [kbps] <= 0 means no throughput sample this connect: judge on RTT only.
     * A failed probe ([probeOk] false or [rttMs] <= 0) is BAD whatever the baseline holds.
     */
    fun judge(b: HealthBaseline.Snapshot?, rttMs: Long, kbps: Double, probeOk: Boolean = true): Health {
        if (!probeOk || rttMs <= 0) return Health.BAD
        if (b == null || b.samples < MIN_SAMPLES) return Health.UNKNOWN
        val speedKnown = kbps > 0 && b.kbps > 0
        val rttBad = rttMs > b.rttMs * RTT_BAD_X
        val speedBad = speedKnown && kbps < b.kbps * SPEED_BAD_X
        if (rttBad || speedBad) return Health.BAD
        val rttOk = rttMs <= b.rttMs * RTT_STABLE_X + 2 * b.rttDev
        val speedOk = !speedKnown || kbps >= b.kbps * SPEED_STABLE_X
        return if (rttOk && speedOk) Health.STABLE else Health.DEGRADED
    }
}
