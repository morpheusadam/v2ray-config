package com.v2ray.ang.automode

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.health.Health
import com.v2ray.ang.automode.health.HealthGuard
import com.v2ray.ang.automode.national.NationalGateLogic
import com.v2ray.ang.automode.sup.LiveTiming
import com.v2ray.ang.automode.sup.StandbyManager
import com.v2ray.ang.automode.sup.Supervisor
import com.v2ray.ang.automode.sup.SwitchReason
import com.v2ray.ang.core.CoreServiceManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select

/**
 * Watches the live tunnel from the VPN/core process (:RunSoLibV2RayDaemon), which keeps
 * running when the UI process is killed. Started in CoreServiceManager.launchCore, stopped in
 * stopCoreLoop; a (core) restart simply starts a fresh loop with a new post-connect check.
 *
 *  - ~3 s after connect: a live check THROUGH the tunnel (>=2 of 3 targets + >=256 KB, KB/s
 *    against the active speed gate). Fail -> the config is trashed (zombie/slow) and replaced.
 *  - every 30 s: one small real HTTP fetch. A failed probe is re-probed after 6 s; the 2nd failure in a
 *    row is a HARD failure and switches (worst case about 60 s from the first drop).
 *  - every 5 min: one speed sample against the gate; below it switches. The same tick judges the
 *    config against its health baseline: the 1st BAD verdict schedules ONE quick recheck 45 s later
 *    (3 s capped probe), the 2nd BAD switches. The tick also measures one of the user's own configs
 *    and prefers it when clearly faster.
 *
 * Every switch is a request to [Supervisor] (debounce, target choice, core-only restart). Only
 * multi-process MMKV stores are touched, so the UI process can be gone.
 */
object LiveGuard {
    private const val SETTLE_MS = 3_000L
    private const val RETRY_MS = 1_500L
    private const val HEALTH_MS = LiveTiming.HEALTH_MS
    private const val SPEED_MS = 300_000L
    private const val TAG = "LiveGuard"

    private val hysteresis = HealthHysteresis()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var job: Job? = null
    @Volatile private var settled = false
    @Volatile private var holdUntil = 0L
    @Volatile private var connectedAt = 0L
    @Volatile private var dropNoted = false
    @Volatile private var nudgeAt = 0L
    @Volatile private var lastNudge = 0L
    private var manualCursor = 0

    /**
     * Asks for an early health probe (network change +2 s, or a burst of failing hosts). Rate limited;
     * the probe goes through the normal 2-strike hysteresis and the Supervisor's hold / burst limits,
     * so a nudge can never cause a switch storm. No-op while no loop runs.
     */
    fun nudge(delayMs: Long, now: Long = System.currentTimeMillis()) {
        if (job == null || !LiveTiming.mayNudge(lastNudge, now)) return
        lastNudge = now
        nudgeAt = now + delayMs
    }

    fun start(context: Context) {
        stop()
        nudgeAt = 0L
        FailureWatcher.start()
        val app = context.applicationContext
        job = scope.launch { try { loop(app) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Throwable) { LogUtil.e(AppConfig.TAG, "$TAG failed", e) } }
    }

    fun stop() {
        settled = false
        FailureWatcher.stop()
        job?.cancel()
        job = null
    }

    /** The post-connect check passed and the last health probe was fine: safe moment for background work. */
    fun healthy(): Boolean = settled && hysteresis.consecutiveFails() == 0

    /** No new search for a faster server before this, while a slow one still works. */
    @Volatile private var slowSearchAt = 0L
    /** The live server is kept only for want of a better one. */
    @Volatile private var slow = false
    private var slowRounds = 0

    private data class Sample(val targetsOk: Int, val bytes: Long, val kbps: Double)

    private suspend fun loop(ctx: Context) {
        settled = false
        slowSearchAt = 0L
        slow = false
        slowRounds = 0
        downLooks = 0
        connectedAt = System.currentTimeMillis()
        dropNoted = false
        delay(SETTLE_MS)
        val current = MmkvManager.getSelectServer() ?: return
        var verdict = judge(measure(withSpeed = true))
        // On a cut line the check already waited [LiveTiming.PATIENT_MS] on two sites, and slow is the normal state.
        if (verdict != LiveVerdict.OK && !StandbyManager.cut()) {
            delay(RETRY_MS) // one retry: a cold tunnel can miss the very first request
            verdict = judge(measure(withSpeed = true))
        }
        var nextHealthAt = System.currentTimeMillis() + HEALTH_MS
        if (verdict != LiveVerdict.OK) {
            if (fail(ctx, current, verdict, "post-connect", SwitchReason.HEALTH)) return
            nextHealthAt = maxOf(nextHealthAt, holdUntil)
        } else {
            LogUtil.i(AppConfig.TAG, "$TAG: live check ok")
            settled = true
        }
        var lastSpeed = System.currentTimeMillis()
        var recheckAt = 0L
        while (true) {
            val due = if (recheckAt > 0L) minOf(nextHealthAt, recheckAt) else nextHealthAt
            while (true) { // sleeps in 1 s slices so a nudge() can wake the probe early
                val t = System.currentTimeMillis()
                val na = nudgeAt
                if (na in 1..t) { nudgeAt = 0L; nextHealthAt = LiveTiming.nudgedHealthAt(nextHealthAt, t, holdUntil); break }
                if (t >= due) break
                delay(minOf(due - t, 1_000L))
            }
            val guid = MmkvManager.getSelectServer() ?: return
            var now = System.currentTimeMillis()

            // Marked a zombie by another process (gate, standby, reserve scan): replace it now.
            if (!StandbyManager.isManual(guid) && MmkvManager.decodeServerConfig(guid)?.let { runCatching { ZombieGuard.isBlocked(it) }.getOrDefault(false) } == true) {
                if (fail(ctx, guid, LiveVerdict.ZOMBIE, "blocked as zombie", SwitchReason.ZOMBIE, mark = false)) return
                nextHealthAt = maxOf(now + HEALTH_MS, holdUntil)
                continue
            }

            // The quick recheck after a first BAD health verdict.
            if (recheckAt in 1..now) {
                recheckAt = 0L
                val bad = HealthGuard.checkNow() == Health.BAD
                if (hysteresis.onHealthVerdict(guid, bad)) {
                    if (fail(ctx, guid, LiveVerdict.SLOW, "health BAD 2x vs baseline", SwitchReason.HEALTH)) return
                    nextHealthAt = maxOf(nextHealthAt, holdUntil)
                }
                continue
            }

            if (now < nextHealthAt) continue
            val ok = fetchOk()
            if (ok) downLooks = 0
            if (ok && StandbyManager.cut() && slow && now >= slowSearchAt) {
                hysteresis.onHealth(true) // it answered: a spare may be prepared
                if (leaveSlow(ctx, guid)) return // kept for want of a better one: look again
                nextHealthAt = holdUntil
                continue
            }
            if (ok) settled = true // also after a post-connect check that fell into a dead line
            // On a cut line the check already waited [LiveTiming.PATIENT_MS] on two sites, and fail() asks once more.
            if (hysteresis.onHealth(ok) || !ok && StandbyManager.cut()) {
                if (fail(ctx, guid, LiveVerdict.ZOMBIE, "tunnel probe failed 2x", SwitchReason.HARD_FAIL)) return
                nextHealthAt = maxOf(System.currentTimeMillis() + LiveTiming.HARD_RECHECK_MS, holdUntil)
                continue
            }
            now = System.currentTimeMillis()
            nextHealthAt = now + LiveTiming.nextHealthDelay(hysteresis.consecutiveFails())
            if (ok && now - lastSpeed >= SPEED_MS) {
                lastSpeed = now
                val s = measure(withSpeed = true, fetchTargets = false)
                val gate = gate()
                if (s.bytes < LiveCheck.MIN_BYTES) {
                    if (hysteresis.onHealth(false)) {
                        if (fail(ctx, guid, LiveVerdict.ZOMBIE, "speed sample failed 2x", SwitchReason.HARD_FAIL)) return
                        nextHealthAt = maxOf(nextHealthAt, holdUntil)
                    } else nextHealthAt = now + LiveTiming.HARD_RECHECK_MS
                } else {
                    SpeedStore.put(guid, s.kbps)
                    com.v2ray.ang.automode.brain.LearnedSwitch.record(AutoModeHistory.networkKey, s.kbps)
                    if (hysteresis.onSpeed(s.kbps, gate)) {
                        if (fail(ctx, guid, LiveVerdict.SLOW, "${s.kbps.toInt()} KB/s < $gate", SwitchReason.HEALTH)) return
                        nextHealthAt = maxOf(nextHealthAt, holdUntil)
                        continue
                    }
                    // v3 health: same judge as at connect, against this config's baseline. The 1st BAD is a
                    // warning and schedules ONE quick recheck; the 2nd consecutive BAD switches.
                    val bad = HealthGuard.checkNow(s.kbps) == Health.BAD
                    if (hysteresis.onHealthVerdict(guid, bad)) {
                        if (fail(ctx, guid, LiveVerdict.SLOW, "health BAD 2x vs baseline", SwitchReason.HEALTH)) return
                        nextHealthAt = maxOf(nextHealthAt, holdUntil)
                        continue
                    }
                    if (hysteresis.recheckPending(guid)) {
                        recheckAt = System.currentTimeMillis() + LiveTiming.BAD_RECHECK_MS
                        LogUtil.i(AppConfig.TAG, "$TAG: health BAD once, rechecking in ${LiveTiming.BAD_RECHECK_MS / 1000} s")
                    } else if (preferManual(ctx, guid, s.kbps)) return
                }
            }
        }
    }

    /** The speed gate: today's formula, then moved at most +-30% by what this network's own speeds looked like (2.7). */
    private fun gate(): Long {
        val net = AutoModeHistory.networkKey
        val base = FastSettings.thresholdKBps(try { LineBaseline.get(net) } catch (_: Throwable) { 0L })
        return com.v2ray.ang.automode.brain.LearnedSwitch.gateKBps(base, net)
    }

    private fun judge(s: Sample): LiveVerdict = LiveCheck.judge(s.targetsOk, s.bytes, s.kbps, gate())

    /** The tunnel is healthy only when a real site opens, not just the check URLs. */
    private suspend fun fetchOk(): Boolean = webOk(SpeedProbe.localProxy())

    /** All [urls] at once in [scope]: the first good answer decides and a hanging one is not waited for. */
    private suspend fun anyAnswers(urls: List<String>, bytes: Int, waitMs: Int, good: (SpeedResult) -> Boolean): Boolean {
        val proxy = SpeedProbe.localProxy()
        val answers = Channel<Boolean>(urls.size)
        urls.forEach { u -> scope.launch { answers.trySend(good(SpeedProbe.download(u, proxy, bytes, waitMs + SpeedTargets.MAX_MS, waitMs))) } }
        repeat(urls.size) { if (answers.receive()) return true }
        return false
    }

    /**
     * Slow is not dead: real data, not just headers, still arrives when given time, or the user's own traffic still flows.
     * Null when the line itself is down, so nobody can be judged.
     */
    private suspend fun aliveButSlow(ctx: Context): Boolean? {
        StandbyManager.refreshLine(ctx)
        val line = scope.launch { StandbyManager.refreshLine(ctx, 0L) }
        // The long wait is for a cut line; elsewhere a dead server has to be replaced quickly.
        val wait = if (StandbyManager.cut()) LiveTiming.PATIENT_MS else LineLatency.scale(4000L).toInt().coerceAtMost(LiveTiming.PATIENT_MS)
        val cut = StandbyManager.cut()
        val before = CoreServiceManager.proxyDownBytes()
        val data = anyAnswers(SpeedTargets.FOREIGN, LiveTiming.ALIVE_BYTES, wait) { it.bytes >= LiveTiming.ALIVE_BYTES }
        // A whitelist-only server passes the speed URLs, so a real site has to open as well. Without that data the two
        // probes got less than ALIVE_BYTES each, and what the counter shows beyond them is the user's own traffic.
        val alive = if (data) anyAnswers(VerifyTargets.OPEN_WEB, 2048, wait) { it.httpCode in 200..399 }
            else cut && CoreServiceManager.proxyDownBytes() - before >= 3 * LiveTiming.ALIVE_BYTES
        if (alive) { downLooks = 0; return true }
        line.join()
        // The line was cut a moment ago: the limits above were too short for that, ask again with the long ones.
        if (!cut && StandbyManager.cut() && !StandbyManager.lineDown()) return aliveButSlow(ctx)
        // Not for ever: the look may have used another network than the one in use.
        if (StandbyManager.lineDown() && ++downLooks <= LiveTiming.MAX_DOWN_LOOKS) return null
        downLooks = 0
        return false
    }

    private var downLooks = 0

    /** The last [measure] saw the check URLs answer while every real site failed. */
    @Volatile private var lastWhitelist = false

    private suspend fun webOk(proxy: java.net.Proxy): Boolean =
        if (StandbyManager.cut()) anyAnswers(VerifyTargets.OPEN_WEB, 2048, LiveTiming.PATIENT_MS) { it.httpCode in 200..399 }
        else VerifyTargets.OPEN_WEB.any { SpeedProbe.download(it, proxy, maxBytes = 2048, maxMs = 4000).httpCode in 200..399 }

    /** Small fetches against every target (stops at 2 ok) plus, optionally, the 256 KB sample. */
    private suspend fun measure(withSpeed: Boolean, fetchTargets: Boolean = true): Sample {
        val proxy = SpeedProbe.localProxy()
        var ok = 0
        lastWhitelist = false
        if (fetchTargets && StandbyManager.cut()) { // one real page decides there
            if (webOk(proxy)) ok = LiveCheck.MIN_TARGETS
        } else if (fetchTargets) {
            for ((i, url) in VerifyTargets.GLOBAL.withIndex()) {
                if (SpeedProbe.download(url, proxy, maxBytes = 2048, maxMs = 4000).httpCode in 200..399) ok++
                if (ok >= LiveCheck.MIN_TARGETS || ok + (VerifyTargets.GLOBAL.size - i - 1) < LiveCheck.MIN_TARGETS) break
            }
            // 2 check URLs alone are not enough: a whitelist-only server passes those.
            if (ok >= LiveCheck.MIN_TARGETS && !webOk(proxy)) { ok = LiveCheck.MIN_TARGETS - 1; lastWhitelist = true }
        } else ok = LiveCheck.MIN_TARGETS
        // Too few targets answered: the verdict is ZOMBIE whatever the speed sample says, and
        // that sample costs up to 8 s per URL on a dead tunnel. Skipping it is what lets a
        // dead server be replaced in seconds rather than a minute after connecting.
        if (!withSpeed || ok < LiveCheck.MIN_TARGETS) return Sample(ok, 0, 0.0)
        // On a cut line servers change often and the user's pages need the little there is: a short sample will do.
        val f = SpeedProbe.foreign(proxy, maxBytes = if (StandbyManager.cut()) LiveTiming.CUT_SAMPLE_BYTES else SpeedTargets.MAX_BYTES)
        return Sample(ok, f?.bytes ?: 0, f?.kbps ?: 0.0)
    }

    /**
     * Ask the Supervisor to replace the live config (it trashes non-manual configs, picks the target and
     * restarts the core). Returns true when the config was switched (this loop ends: the core start
     * launches a fresh one). False: deferred / paused by the debounce ([holdUntil] says until when).
     * With no alternative yet it keeps asking every health tick.
     */
    private suspend fun fail(ctx: Context, guid: String, verdict: LiveVerdict, why: String, reason: SwitchReason, mark: Boolean = true): Boolean {
        LogUtil.i(AppConfig.TAG, "$TAG: $guid $verdict ($why)")
        val livedMs = System.currentTimeMillis() - connectedAt
        var ready: String? = null
        // The silence began on a cut line: its end a second later does not make the server dead.
        var wasCut = StandbyManager.cut()
        if (mark && verdict == LiveVerdict.ZOMBIE && StandbyManager.cut()) {
            // It missed one long wait already: the last look at it and the search for another run side by side.
            val other = scope.async { Supervisor.findVerified(ctx, guid, reason) }
            val look = scope.async { aliveButSlow(ctx) }
            try {
                ready = select { other.onAwait { it }; look.onAwait { null } }
                if (ready == null) when (look.await()) {
                    true -> { other.cancel(); return leaveSlow(ctx, guid) } // its speed is measured alone
                    null -> { other.cancel(); Supervisor.forgiveLastRace(); return lineDown() }
                    false -> ready = other.await()
                }
            } finally { other.cancel(); look.cancel() }
        }
        // Off a cut a slow server is replaced at once, as before; a silent one gets its last look. Blocked by another
        // process (no mark): nothing to ask, it has to go.
        else if (mark && (wasCut || verdict == LiveVerdict.ZOMBIE)) when (aliveButSlow(ctx)) { true -> return leaveSlow(ctx, guid); null -> return lineDown(); false -> {} }
        // Foreign servers flip within minutes on a cut line: there a failed one only rests. Asked after the look at the line.
        fun judged() = mark && ready == null && !wasCut && !StandbyManager.cut()
        fun markAs() = if (!judged()) null else if (verdict == LiveVerdict.SLOW) ZombieReason.FLAKY
            else if (lastWhitelist) ZombieReason.WHITELIST else ZombieReason.DEAD_AFTER_CONNECT
        // UDP config that connected and died within ~30 s: count it towards a pool demotion (bounded, 2 strikes).
        if (judged() && !dropNoted) try { dropNoted = true; MmkvManager.decodeServerConfig(guid)?.let { com.v2ray.ang.automode.ai.KeyOutcomes.fail(it); if (LiveTiming.countsAsEarlyDrop(verdict)) LastGoodPool.noteEarlyDrop(it, livedMs) } } catch (_: Throwable) {}
        var res = Supervisor.request(ctx, reason, why, guid, markAs(), forced = ready, markIfAlone = false)
        var pause = 5_000L
        while (res.kind == Supervisor.Kind.NO_CANDIDATE) {
            LogUtil.i(AppConfig.TAG, "$TAG: no verified alternative yet, searching")
            delay(pause)
            pause = minOf(pause * 2, HEALTH_MS)
            wasCut = StandbyManager.cut()
            if (mark) when (aliveButSlow(ctx)) {
                true -> return leaveSlow(ctx, guid)
                null -> { Supervisor.forgiveLastRace(); continue }
                false -> {}
            }
            res = Supervisor.request(ctx, reason, "found an alternative", guid, markAs(), markIfAlone = false)
        }
        return when (res.kind) {
            Supervisor.Kind.SWITCHED -> { hysteresis.recordSwitch(System.currentTimeMillis()); true }
            else -> { holdUntil = res.untilMs; false }
        }
    }

    /**
     * The live server still opens pages, so it is not dead: no race on the user's line and no trash mark. Every
     * [LiveTiming.ALONE_HOLD_MS] a few others are measured one by one; only a clearly faster one takes over.
     */
    private suspend fun leaveSlow(ctx: Context, guid: String): Boolean {
        settled = true
        holdUntil = System.currentTimeMillis() + HEALTH_MS
        slow = true
        if (System.currentTimeMillis() < slowSearchAt) return false
        // Hold or hourly cap in force: no result could lead to a switch, so measure nothing.
        if (!hysteresis.mayPrefer(0.0, 1.0, System.currentTimeMillis(), LiveTiming.CLEARLY_FASTER)) {
            slowSearchAt = System.currentTimeMillis() + 2 * HEALTH_MS // the checks in between still run
            return false
        }
        LogUtil.i(AppConfig.TAG, "$TAG: slow but alive, keeping it unless another is clearly faster")
        // Each round that finds nothing waits longer: what it measures is the user's data.
        slowSearchAt = System.currentTimeMillis() + LiveTiming.ALONE_HOLD_MS * ++slowRounds
        // Same size and same clock as the candidates' gate. Not measurable = nothing to compare with = stay.
        val live = SpeedTargets.FOREIGN.firstNotNullOfOrNull { u ->
            SpeedProbe.download(u, SpeedProbe.localProxy(), NationalGateLogic.PASS_BYTES.toInt() * 2, LiveTiming.PATIENT_MS + SpeedTargets.MAX_MS, LiveTiming.PATIENT_MS)
                .takeIf { it.bytes >= LiveTiming.ALIVE_BYTES }?.kbps
        } ?: return false
        val faster = StandbyManager.findFaster(ctx, guid) { hysteresis.mayPrefer(live, it, System.currentTimeMillis(), LiveTiming.CLEARLY_FASTER) }
        return faster != null && switchTo(ctx, guid, faster, "a clearly faster server")
    }

    private fun lineDown(): Boolean {
        LogUtil.i(AppConfig.TAG, "$TAG: the line itself is down, judging nobody")
        holdUntil = System.currentTimeMillis() + HEALTH_MS
        return false
    }

    private suspend fun switchTo(ctx: Context, live: String, target: String, why: String): Boolean {
        if (Supervisor.request(ctx, SwitchReason.PREFER, why, live, null, forced = target).kind != Supervisor.Kind.SWITCHED) return false
        hysteresis.recordSwitch(System.currentTimeMillis())
        return true
    }

    private fun manualGuids(): Set<String> = try {
        MmkvManager.decodeServerList(AppConfig.DEFAULT_SUBSCRIPTION_ID).toSet()
    } catch (_: Throwable) { emptySet() }

    /** Measures one manual config (round robin) and switches to it when clearly faster. */
    private suspend fun preferManual(ctx: Context, live: String, liveKBps: Double): Boolean {
        val manual = manualGuids().filter { it != live }
            .filter { g -> MmkvManager.decodeServerConfig(g)?.let { !ZombieGuard.isBlocked(it) } == true }
        if (manual.isEmpty()) return false
        val g = manual[manualCursor++ % manual.size]
        val warm = AutoModeSpeedTester.start(ctx, g) ?: return false
        val kbps = try { if (!warm.usable) 0.0 else SpeedProbe.foreign(warm.proxy)?.kbps ?: 0.0 } finally { warm.stop() }
        if (kbps > 0) SpeedStore.put(g, kbps)
        val now = System.currentTimeMillis()
        if (!hysteresis.mayPrefer(liveKBps, kbps, now, com.v2ray.ang.automode.brain.LearnedSwitch.preferRatio(AutoModeHistory.networkKey))) return false
        LogUtil.i(AppConfig.TAG, "$TAG: own config ${kbps.toInt()} KB/s beats live ${liveKBps.toInt()} KB/s")
        return switchTo(ctx, live, g, "your own config is faster")
    }
}
