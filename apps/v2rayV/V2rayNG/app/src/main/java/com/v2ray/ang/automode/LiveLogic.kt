package com.v2ray.ang.automode

/**
 * Pure decisions behind "never put an unverified config live" and the live guard that keeps
 * watching the tunnel from the VPN process. No Android, no I/O: everything here is unit tested.
 */

/** What to do when the race reaches its hard stop. */
enum class HardStopAction {
    /** Not at the hard stop yet, or something is already live. */
    WAIT,
    /** Re-verify the fresh LastGoodPool configs; the first that passes goes live. */
    USE_POOL,
    /** Nothing verified and nothing to fall back on: keep searching, show "searching". */
    SEARCH,
}

object HardStop {
    /** Never returns an action that connects something unverified. */
    fun decide(elapsedMs: Long, hardStopMs: Long, anyVerified: Boolean, poolFresh: Int, poolTried: Boolean): HardStopAction = when {
        anyVerified || elapsedMs < hardStopMs -> HardStopAction.WAIT
        poolFresh > 0 && !poolTried -> HardStopAction.USE_POOL
        else -> HardStopAction.SEARCH
    }
}

enum class LiveVerdict { OK, ZOMBIE, SLOW }

object LiveCheck {
    const val MIN_TARGETS = 2
    const val MIN_BYTES = 256 * 1024L

    /**
     * [targetsOk] of the small fetches that answered, [bytes]/[kbps] from the download sample
     * (0 when it failed), [gateKBps] the active speed gate. A failed fetch or download is a
     * zombie; a working one below the gate is just slow.
     */
    fun judge(targetsOk: Int, bytes: Long, kbps: Double, gateKBps: Long): LiveVerdict = when {
        targetsOk < MIN_TARGETS || bytes < MIN_BYTES -> LiveVerdict.ZOMBIE
        kbps < gateKBps -> LiveVerdict.SLOW
        else -> LiveVerdict.OK
    }
}

/** The 60 s health check's memory: consecutive failures, switch rate and hold time. */
class HealthHysteresis(
    private val failLimit: Int = 2,
    private val holdMs: Long = 30_000L,
    private val maxPerHour: Int = 6,
    private val preferRatio: Double = 1.2,
) {
    private var fails = 0
    private var badGuid: String? = null
    private var badStreak = 0
    private val switches = ArrayDeque<Long>()

    /**
     * One LIVE health verdict (v3 baseline check). Switches only on [badLimit] CONSECUTIVE BAD verdicts
     * for the same config; any non-BAD verdict, or a different config, restarts the count.
     */
    fun onHealthVerdict(guid: String, bad: Boolean, badLimit: Int = 2): Boolean {
        if (!bad) { badGuid = null; badStreak = 0; return false }
        if (badGuid != guid) { badGuid = guid; badStreak = 0 }
        badStreak++
        return badStreak >= badLimit
    }

    /** Consecutive failed health probes so far (0 = the last probe was fine). */
    fun consecutiveFails(): Int = fails

    /** The first BAD verdict was seen for [guid] and the quick recheck is still due. */
    fun recheckPending(guid: String, badLimit: Int = 2): Boolean = badGuid == guid && badStreak in 1 until badLimit

    /** One health tick. Returns true when the live config must be replaced. */
    fun onHealth(ok: Boolean): Boolean {
        if (ok) { fails = 0; return false }
        fails++
        return fails >= failLimit
    }

    /** A throughput sample below the gate switches at once (the config is working but useless). */
    fun onSpeed(kbps: Double, gateKBps: Long): Boolean = kbps < gateKBps

    /**
     * Voluntary switch to a faster (manual) config: only when clearly faster, after the hold
     * time, and under the hourly cap. Failure-driven switches ignore all three.
     */
    fun mayPrefer(liveKBps: Double, otherKBps: Double, now: Long, ratio: Double = preferRatio): Boolean {
        if (otherKBps < liveKBps * ratio || otherKBps <= 0.0) return false
        val last = switches.lastOrNull()
        if (last != null && now - last < holdMs) return false
        prune(now)
        return switches.size < maxPerHour
    }

    fun recordSwitch(now: Long) { prune(now); switches.addLast(now); fails = 0; badGuid = null; badStreak = 0 }

    private fun prune(now: Long) { while (switches.isNotEmpty() && now - switches.first() > 3_600_000L) switches.removeFirst() }
}

/** First verify wave order: the user's own configs, then last-good, then everything else. */
object FirstWave {
    fun <T> order(manual: List<T>, lastGood: List<T>, rest: List<T>, guid: (T) -> String): List<T> =
        (manual + lastGood + rest).distinctBy(guid)
}
