package com.v2ray.ang.automode.sup

import com.v2ray.ang.automode.LiveVerdict

/**
 * Pure decisions of the P3 Supervisor (single owner of "switch the live config"). No Android, no
 * I/O: everything here is unit tested.
 */
enum class SwitchReason {
    /** Tunnel probe failed twice in a row (hard failure). */
    HARD_FAIL,
    /** Two BAD health verdicts / a speed sample under the gate. */
    HEALTH,
    /** The live config became blocked as a zombie (marked by another process). */
    ZOMBIE,
    /** A faster user-own config was measured. */
    PREFER,
    /** Network handover: the old server stopped answering. */
    HANDOVER,
    /** SmartSwitch: sustained bad throughput. */
    SMART,
    /** The user picked a config by hand. Never debounced, never counted towards a pause. */
    MANUAL,
}

sealed interface SwitchDecision {
    data object Allow : SwitchDecision
    /** Too soon after the previous switch; try again at [untilMs]. */
    data class Defer(val untilMs: Long) : SwitchDecision
    /** Too many switches in a short window: hold the current (best) config until [untilMs]. */
    data class Paused(val untilMs: Long) : SwitchDecision
}

/**
 * Debounce: at most one automatic switch per [minGapMs]; [burstN] automatic switches within
 * [burstWindowMs] pause automatic switching for [pauseMs]. MANUAL always passes.
 */
class SwitchGovernor(
    private val minGapMs: Long = 20_000L,
    private val burstN: Int = 3,
    private val burstWindowMs: Long = 120_000L,
    private val pauseMs: Long = 120_000L,
) {
    private var lastAt = -1L
    private var pausedUntil = 0L
    private val auto = ArrayDeque<Long>()

    @Synchronized
    fun decide(reason: SwitchReason, now: Long): SwitchDecision {
        if (reason == SwitchReason.MANUAL) return SwitchDecision.Allow
        if (now < pausedUntil) return SwitchDecision.Paused(pausedUntil)
        if (lastAt >= 0 && now - lastAt < minGapMs) return SwitchDecision.Defer(lastAt + minGapMs)
        return SwitchDecision.Allow
    }

    @Synchronized
    fun recordSwitch(reason: SwitchReason, now: Long) {
        lastAt = now
        if (reason == SwitchReason.MANUAL) { auto.clear(); pausedUntil = 0L; return }
        while (auto.isNotEmpty() && now - auto.first() > burstWindowMs) auto.removeFirst()
        auto.addLast(now)
        if (auto.size >= burstN) { pausedUntil = now + pauseMs; auto.clear() }
    }

    @Synchronized
    fun pausedUntilMs(): Long = pausedUntil
}

/** Timing of the live watcher (quick rechecks), kept pure so the numbers are tested. */
object LiveTiming {
    const val HEALTH_MS = 30_000L
    const val HARD_RECHECK_MS = 6_000L
    const val BAD_RECHECK_MS = 45_000L
    /** A slow server on a cut line took 3.6 to 8.5 s per page (2 Jan 2027); this long before the only way out counts as dead. */
    const val PATIENT_MS = 20_000
    /** This much real data counts as alive; filters that stall a stream let about 16 KB through. */
    const val ALIVE_BYTES = 32 * 1024
    /** This many "the line itself is down" looks in a row are believed. */
    const val MAX_DOWN_LOOKS = 3
    /** Pause between searches while that slow server still works: each search shares the line with the user. */
    const val ALONE_HOLD_MS = 180_000L
    /** A speed sample on a cut line: the least [LiveCheck.judge] accepts, not the usual 2 MB. */
    const val CUT_SAMPLE_BYTES = 256 * 1024
    /** A working server is left only for one measured at least this many times faster. */
    const val CLEARLY_FASTER = 2.0
    /** Early probes (network change, failing-host burst) at most this often. */
    const val NUDGE_MIN_GAP_MS = 10_000L

    fun mayNudge(lastNudgeAt: Long, now: Long): Boolean = now - lastNudgeAt >= NUDGE_MIN_GAP_MS

    /** A nudge pulls the next probe forward to [now] but never inside the switch hold-off ([holdUntil]). */
    fun nudgedHealthAt(nextHealthAt: Long, now: Long, holdUntil: Long): Long = maxOf(minOf(nextHealthAt, now), holdUntil)

    /** Only a dead / no-traffic drop counts towards a pool demotion; a merely slow line must not. */
    fun countsAsEarlyDrop(verdict: LiveVerdict): Boolean = verdict != LiveVerdict.SLOW

    /** After a failed tunnel probe the next probe comes quickly; healthy = the normal tick. */
    fun nextHealthDelay(consecutiveFails: Int): Long = if (consecutiveFails > 0) HARD_RECHECK_MS else HEALTH_MS

    /** Worst case from the first failed probe to the switch decision: 2 probes + the quick recheck. */
    fun hardFailBudgetMs(probeCapMs: Long): Long = HEALTH_MS + probeCapMs + HARD_RECHECK_MS + probeCapMs
}

/** What an incoming switch request should do once the governor spoke. */
object SwitchPlan {
    /** Recorded manual/automatic switches that must not be repeated into the config just left. */
    fun usable(target: String?, live: String?): Boolean = !target.isNullOrBlank() && target != live
}
