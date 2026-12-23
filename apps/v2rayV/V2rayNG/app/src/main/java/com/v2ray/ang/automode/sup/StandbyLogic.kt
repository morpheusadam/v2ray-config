package com.v2ray.ang.automode.sup

/**
 * Pure logic of the P4 hot standby: which candidate to keep pre-verified, when it is still valid
 * and when the background loop may spend traffic. No Android, no I/O.
 */
data class StandbyCand(
    val guid: String,
    /** Config fingerprint (same server+auth+transport): never the live one. */
    val fp: String,
    /** 0 = golden, 1 = reserve / last-good, 2 = the user's own configs. */
    val tier: Int,
    /** Higher is better inside a tier (measured KB/s). */
    val score: Double,
    /** /24 of an IPv4 literal server, null for hostnames. */
    val subnet: String?,
    val demoted: Boolean,
    val blocked: Boolean,
)

data class Standby(val guid: String, val fp: String, val verifiedAt: Long, val kbps: Double)

object StandbyLogic {
    /** A verdict is valid for 10 minutes. */
    const val TTL_MS = 600_000L
    /** Re-verify when the verdict is this old (leaves headroom before it expires). */
    const val REFRESH_AGE_MS = 420_000L
    /** Attempts are at least this far apart (capped rate: one gate run per 3 min). */
    const val MIN_GAP_MS = 180_000L
    /** First standby 2 min after a stable connect (this loop is also the background scout). */
    const val FIRST_DELAY_MS = 120_000L
    /** A failed candidate is not retried for this long. */
    const val FAIL_SKIP_MS = 600_000L

    /** /24 of "a.b.c.d", null otherwise. */
    fun subnet24(host: String?): String? {
        val p = host?.trim()?.split('.') ?: return null
        if (p.size != 4 || p.any { it.toIntOrNull() == null || it.toInt() !in 0..255 }) return null
        return p.take(3).joinToString(".")
    }

    /**
     * Candidates in switch order: never the live guid or fingerprint, never blocked, never the same
     * /24 as the live server, never in [skip]; demoted last, then tier, then score.
     */
    fun order(cands: List<StandbyCand>, liveGuid: String?, liveFp: String?, liveSubnet: String?, skip: Set<String>): List<StandbyCand> =
        cands.asSequence()
            .filter { it.guid != liveGuid && (liveFp == null || it.fp != liveFp) }
            .filter { !it.blocked && it.guid !in skip }
            .filter { liveSubnet == null || it.subnet == null || it.subnet != liveSubnet }
            .sortedWith(compareBy<StandbyCand> { it.demoted }.thenBy { it.tier }.thenByDescending { it.score })
            .toList()

    /** Best candidate to verify next (head of [order]). */
    fun pick(cands: List<StandbyCand>, liveGuid: String?, liveFp: String?, liveSubnet: String?, skip: Set<String>): StandbyCand? =
        order(cands, liveGuid, liveFp, liveSubnet, skip).firstOrNull()

    fun isValid(s: Standby?, now: Long, liveGuid: String?, liveFp: String?): Boolean =
        s != null && now - s.verifiedAt in 0..TTL_MS && s.guid != liveGuid && (liveFp == null || s.fp != liveFp)

    /** Time to (re)verify: nothing valid yet, or the verdict is getting old; never faster than [MIN_GAP_MS]. */
    fun due(s: Standby?, now: Long, lastAttemptAt: Long, connectedAt: Long, liveGuid: String?, liveFp: String?): Boolean {
        if (now - connectedAt < FIRST_DELAY_MS) return false
        if (lastAttemptAt > 0 && now - lastAttemptAt < MIN_GAP_MS) return false
        return !isValid(s, now, liveGuid, liveFp) || now - (s?.verifiedAt ?: 0L) >= REFRESH_AGE_MS
    }

    /** Background traffic is fine on an unmetered network, or on a metered one while the battery is not low. */
    fun canRun(metered: Boolean, batteryLow: Boolean): Boolean = !metered || !batteryLow

    /** Metered networks also get a tight byte budget (the gate downloads ~256 KB per run). */
    fun withinBudget(metered: Boolean, bytesLastHour: Long, perRun: Long = 300_000L, cap: Long = 3_000_000L): Boolean =
        !metered || bytesLastHour + perRun <= cap
}
