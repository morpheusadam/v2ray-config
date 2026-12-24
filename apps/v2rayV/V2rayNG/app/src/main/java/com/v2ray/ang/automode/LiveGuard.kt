package com.v2ray.ang.automode

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.health.Health
import com.v2ray.ang.automode.health.HealthGuard
import com.v2ray.ang.automode.sup.LiveTiming
import com.v2ray.ang.automode.sup.Supervisor
import com.v2ray.ang.automode.sup.SwitchReason
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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

    private data class Sample(val targetsOk: Int, val bytes: Long, val kbps: Double)

    private suspend fun loop(ctx: Context) {
        settled = false
        connectedAt = System.currentTimeMillis()
        dropNoted = false
        delay(SETTLE_MS)
        val current = MmkvManager.getSelectServer() ?: return
        var verdict = judge(measure(withSpeed = true))
        if (verdict != LiveVerdict.OK) {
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
            if (guid !in manualGuids() && MmkvManager.decodeServerConfig(guid)?.let { runCatching { ZombieGuard.isBlocked(it) }.getOrDefault(false) } == true) {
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
            if (hysteresis.onHealth(ok)) {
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
    private fun fetchOk(): Boolean = webOk(SpeedProbe.localProxy())

    /** The last [measure] saw the check URLs answer while every real site failed. */
    @Volatile private var lastWhitelist = false

    private fun webOk(proxy: java.net.Proxy): Boolean = VerifyTargets.OPEN_WEB.any {
        SpeedProbe.download(it, proxy, maxBytes = 2048, maxMs = 4000).httpCode in 200..399
    }

    /** Small fetches against every target (stops at 2 ok) plus, optionally, the 256 KB sample. */
    private fun measure(withSpeed: Boolean, fetchTargets: Boolean = true): Sample {
        val proxy = SpeedProbe.localProxy()
        var ok = 0
        lastWhitelist = false
        if (fetchTargets) {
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
        val f = SpeedProbe.foreign(proxy)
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
        val markAs = if (!mark) null else if (verdict == LiveVerdict.SLOW) ZombieReason.FLAKY
            else if (lastWhitelist) ZombieReason.WHITELIST else ZombieReason.DEAD_AFTER_CONNECT
        // UDP config that connected and died within ~30 s: count it towards a pool demotion (bounded, 2 strikes).
        if (mark && !dropNoted) try { dropNoted = true; MmkvManager.decodeServerConfig(guid)?.let { com.v2ray.ang.automode.ai.KeyOutcomes.fail(it); if (LiveTiming.countsAsEarlyDrop(verdict)) LastGoodPool.noteEarlyDrop(it, System.currentTimeMillis() - connectedAt) } } catch (_: Throwable) {}
        var res = Supervisor.request(ctx, reason, why, guid, markAs)
        while (res.kind == Supervisor.Kind.NO_CANDIDATE) {
            LogUtil.i(AppConfig.TAG, "$TAG: no verified alternative yet, searching")
            delay(HEALTH_MS)
            res = Supervisor.request(ctx, reason, "found an alternative", guid, null)
        }
        return when (res.kind) {
            Supervisor.Kind.SWITCHED -> { hysteresis.recordSwitch(System.currentTimeMillis()); true }
            else -> { holdUntil = res.untilMs; false }
        }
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
        val res = Supervisor.request(ctx, SwitchReason.PREFER, "your own config is faster", live, null, forced = g)
        if (res.kind != Supervisor.Kind.SWITCHED) return false
        hysteresis.recordSwitch(System.currentTimeMillis())
        return true
    }
}
