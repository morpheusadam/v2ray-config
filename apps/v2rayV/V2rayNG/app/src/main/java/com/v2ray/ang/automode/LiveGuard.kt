package com.v2ray.ang.automode

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.health.Health
import com.v2ray.ang.automode.health.HealthGuard
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.helper.MessageHelper
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Watches the live tunnel from the VPN/core process (:RunSoLibV2RayDaemon), which keeps
 * running when the UI process is killed. Started in CoreServiceManager.launchCore, stopped in
 * stopCoreLoop; a restart simply starts a fresh loop with a new post-connect check.
 *
 *  - ~3 s after connect: a live check THROUGH the tunnel (>=2 of 3 targets + >=256 KB, KB/s
 *    against the active speed gate). Fail -> the config is trashed (zombie/slow) and the next
 *    verified config is selected at once.
 *  - every 60 s: one small real HTTP fetch; 2 consecutive failures switch.
 *  - every 5 min: one speed sample against the gate; below it switches. The same tick also
 *    measures one of the user's own (manual) configs and prefers it when clearly faster.
 *
 * Only multi-process MMKV stores are touched, so the UI process can be gone.
 */
object LiveGuard {
    private const val SETTLE_MS = 3_000L
    private const val RETRY_MS = 1_500L
    private const val HEALTH_MS = 60_000L
    private const val SPEED_MS = 300_000L
    private const val SKIP_MS = 600_000L
    private const val TAG = "LiveGuard"

    private val hysteresis = HealthHysteresis()
    private val skipped = ConcurrentHashMap<String, Long>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var job: Job? = null
    private var manualCursor = 0

    fun start(context: Context) {
        stop()
        val app = context.applicationContext
        job = scope.launch { try { loop(app) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Throwable) { LogUtil.e(AppConfig.TAG, "$TAG failed", e) } }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    private data class Sample(val targetsOk: Int, val bytes: Long, val kbps: Double)

    private suspend fun loop(ctx: Context) {
        delay(SETTLE_MS)
        val current = MmkvManager.getSelectServer() ?: return
        var verdict = judge(measure(withSpeed = true))
        if (verdict != LiveVerdict.OK) {
            delay(RETRY_MS) // one retry: a cold tunnel can miss the very first request
            verdict = judge(measure(withSpeed = true))
        }
        if (verdict != LiveVerdict.OK) { fail(ctx, current, verdict, "post-connect"); return }
        LogUtil.i(AppConfig.TAG, "$TAG: live check ok")
        var lastSpeed = System.currentTimeMillis()
        while (true) {
            delay(HEALTH_MS)
            val guid = MmkvManager.getSelectServer() ?: return
            val ok = fetchOk()
            if (hysteresis.onHealth(ok)) { fail(ctx, guid, LiveVerdict.ZOMBIE, "health 2x"); return }
            val now = System.currentTimeMillis()
            if (ok && now - lastSpeed >= SPEED_MS) {
                lastSpeed = now
                val s = measure(withSpeed = true, fetchTargets = false)
                val gate = gate()
                if (s.bytes < LiveCheck.MIN_BYTES) {
                    if (hysteresis.onHealth(false)) { fail(ctx, guid, LiveVerdict.ZOMBIE, "speed sample failed 2x"); return }
                } else {
                    SpeedStore.put(guid, s.kbps)
                    if (hysteresis.onSpeed(s.kbps, gate)) { fail(ctx, guid, LiveVerdict.SLOW, "${s.kbps.toInt()} KB/s < $gate"); return }
                    // v3 health (supervisor hook): same judge as at connect, against this config baseline.
                    // A single BAD is only a warning: switch after 2 consecutive BAD verdicts for this config.
                    if (hysteresis.onHealthVerdict(guid, HealthGuard.checkNow(s.kbps) == Health.BAD)) { fail(ctx, guid, LiveVerdict.SLOW, "health BAD 2x vs baseline"); return }
                    if (preferManual(ctx, guid, s.kbps)) return
                }
            }
        }
    }

    private fun gate(): Long =
        FastSettings.thresholdKBps(try { LineBaseline.get(AutoModeHistory.networkKey) } catch (_: Throwable) { 0L })

    private fun judge(s: Sample): LiveVerdict = LiveCheck.judge(s.targetsOk, s.bytes, s.kbps, gate())

    private fun fetchOk(): Boolean {
        val proxy = SpeedProbe.localProxy()
        for (url in VerifyTargets.GLOBAL) {
            val r = SpeedProbe.download(url, proxy, maxBytes = 2048, maxMs = 4000)
            if (r.httpCode in 200..399) return true
        }
        return false
    }

    /** Small fetches against every target (stops at 2 ok) plus, optionally, the 256 KB sample. */
    private fun measure(withSpeed: Boolean, fetchTargets: Boolean = true): Sample {
        val proxy = SpeedProbe.localProxy()
        var ok = 0
        if (fetchTargets) {
            for ((i, url) in VerifyTargets.GLOBAL.withIndex()) {
                if (SpeedProbe.download(url, proxy, maxBytes = 2048, maxMs = 4000).httpCode in 200..399) ok++
                if (ok >= LiveCheck.MIN_TARGETS || ok + (VerifyTargets.GLOBAL.size - i - 1) < LiveCheck.MIN_TARGETS) break
            }
        } else ok = LiveCheck.MIN_TARGETS
        if (!withSpeed) return Sample(ok, 0, 0.0)
        val f = SpeedProbe.foreign(proxy)
        return Sample(ok, f?.bytes ?: 0, f?.kbps ?: 0.0)
    }

    /** Trash the live config (user's own configs are only skipped, never trashed) and switch. */
    private fun fail(ctx: Context, guid: String, verdict: LiveVerdict, why: String) {
        LogUtil.i(AppConfig.TAG, "$TAG: $guid $verdict ($why)")
        val profile = MmkvManager.decodeServerConfig(guid)
        skipped[guid] = System.currentTimeMillis()
        if (profile != null && guid !in manualGuids()) {
            try { ZombieGuard.markZombie(profile, if (verdict == LiveVerdict.SLOW) ZombieReason.FLAKY else ZombieReason.DEAD_AFTER_CONNECT) } catch (_: Throwable) {}
            LastGoodPool.drop(guid)
        }
        val next = nextCandidate(guid)
        if (next == null) {
            LogUtil.i(AppConfig.TAG, "$TAG: no verified alternative yet, searching")
            // Keep watching: the loop restarts on the next launch; until then try again soon.
            job = scope.launch { delay(HEALTH_MS); retryLater(ctx, guid) }
            return
        }
        switchTo(ctx, next, why)
    }

    private suspend fun retryLater(ctx: Context, dead: String) {
        while (true) {
            val next = nextCandidate(dead)
            if (next != null) { switchTo(ctx, next, "found an alternative"); return }
            delay(HEALTH_MS)
        }
    }

    private fun switchTo(ctx: Context, guid: String, reason: String) {
        hysteresis.recordSwitch(System.currentTimeMillis())
        MmkvManager.setSelectServer(guid)
        MessageHelper.sendMsg2UI(ctx, AppConfig.MSG_SMART_SWITCH, "Live check: $reason")
        MessageHelper.sendMsg2Service(ctx, AppConfig.MSG_STATE_RESTART, "")
    }

    private fun manualGuids(): Set<String> = try {
        MmkvManager.decodeServerList(AppConfig.DEFAULT_SUBSCRIPTION_ID).toSet()
    } catch (_: Throwable) { emptySet() }

    /** Verified, gated alternatives first (best measured KB/s), then the user's own configs. */
    private fun nextCandidate(current: String): String? {
        val now = System.currentTimeMillis()
        skipped.entries.removeIf { now - it.value > SKIP_MS }
        val manual = manualGuids()
        val top = try { AutoModeReserve.servers() } catch (_: Throwable) { emptyList<String>() }
        val good = try { LastGoodPool.refs().map { it.guid } } catch (_: Throwable) { emptyList<String>() }
        val pool = top + good
        return (pool + manual).distinct()
            .filter { it != current && !skipped.containsKey(it) }
            .filter { g -> MmkvManager.decodeServerConfig(g)?.let { !ZombieGuard.isBlocked(it) } == true }
            .sortedWith(compareBy<String> { g -> MmkvManager.decodeServerConfig(g)?.let { ZombieGuard.isDemoted(it) || HealthGuard.isDemotedLite(it) } == true }.thenByDescending { SpeedStore.get(it) })
            .firstOrNull()
    }

    /** Measures one manual config (round robin) and switches to it when clearly faster. */
    private fun preferManual(ctx: Context, live: String, liveKBps: Double): Boolean {
        val manual = manualGuids().filter { it != live && !skipped.containsKey(it) }
            .filter { g -> MmkvManager.decodeServerConfig(g)?.let { !ZombieGuard.isBlocked(it) } == true }
        if (manual.isEmpty()) return false
        val g = manual[manualCursor++ % manual.size]
        val warm = AutoModeSpeedTester.start(ctx, g) ?: return false
        val kbps = try { if (!warm.usable) 0.0 else SpeedProbe.foreign(warm.proxy)?.kbps ?: 0.0 } finally { warm.stop() }
        if (kbps > 0) SpeedStore.put(g, kbps)
        val now = System.currentTimeMillis()
        if (!hysteresis.mayPrefer(liveKBps, kbps, now)) return false
        LogUtil.i(AppConfig.TAG, "$TAG: own config ${kbps.toInt()} KB/s beats live ${liveKBps.toInt()} KB/s")
        switchTo(ctx, g, "your own config is faster")
        return true
    }
}
