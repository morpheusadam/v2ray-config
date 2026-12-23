package com.v2ray.ang.automode.sup

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.LastGoodPool
import com.v2ray.ang.automode.V3Tuning
import com.v2ray.ang.automode.ZombieGuard
import com.v2ray.ang.automode.ZombieReason
import com.v2ray.ang.core.CoreServiceManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.helper.MessageHelper
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap

/**
 * P3 Supervisor: the single owner of "replace the live config" in the core process
 * (:RunSoLibV2RayDaemon). LiveGuard (health, zombie), the SmartSwitch / handover broadcasts and manual
 * picks all end up here. It debounces ([SwitchGovernor]: 1 switch / 20 s, 3 in 2 min pause 2 min and
 * keep the config we have), picks the target (hot standby first, else a short gate race), and applies
 * it by restarting ONLY the core ([CoreServiceManager.switchOutbound]): VpnService, TUN / hev tunnel and
 * notification stay up. With the flag off ([V3Tuning.supervisorEnabled]) it falls back to the old full
 * service restart and no debounce.
 */
object Supervisor {
    enum class Kind { SWITCHED, DEFERRED, PAUSED, NO_CANDIDATE }
    data class Result(val kind: Kind, val untilMs: Long = 0L, val target: String? = null)

    private const val TAG = "Supervisor"
    private const val SKIP_MS = 600_000L
    private const val RACE_N = 3

    private val governor = SwitchGovernor()
    private val skipped = ConcurrentHashMap<String, Long>()
    private val lock = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile var liveGuid: String? = null
        private set

    fun enabled(): Boolean = V3Tuning.supervisorEnabled()

    /**
     * For callers in any process that already saved the new selection: with the Supervisor on, the core
     * process restarts only the core ([onSwitchMessage]); off = the old full service restart.
     */
    fun sendSwitch(ctx: Context, reason: SwitchReason, why: String) {
        if (enabled()) MessageHelper.sendMsg2Service(ctx, AppConfig.MSG_CORE_SWITCH, "${reason.name}|$why")
        else MessageHelper.sendMsg2Service(ctx, AppConfig.MSG_STATE_RESTART, "")
    }

    fun onCoreStarted(ctx: Context, guid: String) {
        liveGuid = guid
        StandbyManager.onLive(ctx)
    }

    fun onCoreStopped() {
        liveGuid = null
        StandbyManager.stop()
    }

    private fun log(msg: String) = LogUtil.i(AppConfig.TAG, "$TAG: $msg")

    /**
     * LiveGuard asks to replace [current]. [markAs] trashes it (non-manual configs only); [forced] is a
     * target already chosen by the caller (PREFER). Suspends while a gate race runs (<= ~7.5 s).
     */
    suspend fun request(
        ctx: Context,
        reason: SwitchReason,
        why: String,
        current: String,
        markAs: ZombieReason? = null,
        forced: String? = null,
    ): Result = lock.withLock {
        val now = System.currentTimeMillis()
        if (enabled()) {
            when (val d = governor.decide(reason, now)) {
                is SwitchDecision.Defer -> { log("defer $reason until +${(d.untilMs - now) / 1000}s"); return@withLock Result(Kind.DEFERRED, d.untilMs) }
                is SwitchDecision.Paused -> { log("paused (3 switches in 2 min), keeping the current config for +${(d.untilMs - now) / 1000}s"); return@withLock Result(Kind.PAUSED, d.untilMs) }
                SwitchDecision.Allow -> {}
            }
        }
        if (reason != SwitchReason.PREFER) {
            skipped[current] = now
            val profile = MmkvManager.decodeServerConfig(current)
            if (markAs != null && profile != null && current !in StandbyManager.manualGuids()) {
                try { ZombieGuard.markZombie(profile, markAs) } catch (_: Throwable) {}
                LastGoodPool.drop(current)
            }
        }
        val target = if (forced != null) forced.takeIf { SwitchPlan.usable(it, current) } else chooseTarget(ctx, current)
        if (target == null) { log("no alternative for ${current.take(6)} ($reason: $why)"); return@withLock Result(Kind.NO_CANDIDATE) }
        log("$reason: ${current.take(6)} -> ${target.take(6)} ($why)")
        apply(ctx, reason, why, target)
        Result(Kind.SWITCHED, 0L, target)
    }

    private suspend fun apply(ctx: Context, reason: SwitchReason, why: String, target: String) {
        governor.recordSwitch(reason, System.currentTimeMillis())
        MmkvManager.setSelectServer(target)
        MessageHelper.sendMsg2UI(ctx, AppConfig.MSG_SMART_SWITCH, "Live check: $why")
        StandbyManager.consume(target)
        reload(ctx, target)
    }

    private fun legacyRestart(ctx: Context) {
        MessageHelper.sendMsg2Service(ctx, AppConfig.MSG_STATE_RESTART, "")
    }

    /** Core-only restart onto [target] (already saved as the selection), full restart as the last resort. */
    private suspend fun reload(ctx: Context, target: String) {
        if (!enabled()) { legacyRestart(ctx); return }
        repeat(4) {
            when (CoreServiceManager.switchOutbound(target)) {
                CoreServiceManager.Switch.DONE -> return
                CoreServiceManager.Switch.NOT_RUNNING -> return // stopped meanwhile: the selection is kept for the next start
                CoreServiceManager.Switch.BUSY -> delay(700)
                CoreServiceManager.Switch.FAILED -> { log("core reload failed, full restart"); legacyRestart(ctx); return }
            }
        }
        legacyRestart(ctx)
    }

    /**
     * Switch target: a valid hot standby (no race, ~0 s of decision time); else up to [RACE_N] of the
     * best candidates verified in parallel through the go-live gate, first PASS wins; else the best
     * candidate that was not tried (unverified, still better than staying on a dead config).
     */
    private suspend fun chooseTarget(ctx: Context, current: String): String? {
        val now = System.currentTimeMillis()
        skipped.entries.removeIf { now - it.value > SKIP_MS }
        val cur = MmkvManager.decodeServerConfig(current)
        val fp = cur?.let { runCatching { ZombieGuard.fingerprint(it) }.getOrNull() }
        val subnet = StandbyLogic.subnet24(cur?.server)
        fun ordered(): List<StandbyCand> {
            val cands = StandbyManager.candidates()
            val strict = StandbyLogic.order(cands, current, fp, subnet, skipped.keys)
            return strict.ifEmpty { StandbyLogic.order(cands, current, fp, null, skipped.keys) }
        }
        val first = ordered()
        if (first.isEmpty()) return null
        StandbyManager.take(current)?.let { g -> if (!skipped.containsKey(g)) { log("using hot standby ${g.take(6)}"); return g } }
        val winner = raceTop(ctx, first.take(RACE_N))
        if (winner != null) return winner
        return ordered().firstOrNull()?.guid
    }

    private suspend fun raceTop(ctx: Context, cands: List<StandbyCand>): String? = coroutineScope {
        if (cands.isEmpty()) return@coroutineScope null
        val ch = Channel<Pair<String, Boolean>>(cands.size)
        val jobs = cands.map { c -> launch { ch.trySend(c.guid to StandbyManager.verify(ctx, c.guid).ok) } }
        var winner: String? = null
        withTimeoutOrNull(V3Tuning.GATE_CAP_MS + 1_500L) {
            for (i in cands.indices) {
                val (g, ok) = ch.receive()
                if (ok) { winner = g; break }
                skipped[g] = System.currentTimeMillis()
            }
        }
        jobs.forEach { it.cancel() }
        winner
    }

    /**
     * MSG_CORE_SWITCH from the other callers (handover, SmartSwitch, manual pick). The sender already
     * saved the new selection; "REASON|why". A denied automatic switch puts the old selection back.
     */
    fun onSwitchMessage(ctx: Context, content: String) {
        val reason = content.substringBefore('|').let { r -> SwitchReason.values().firstOrNull { it.name == r } } ?: SwitchReason.MANUAL
        val why = content.substringAfter('|', "switch")
        scope.launch {
            lock.withLock {
                val target = MmkvManager.getSelectServer() ?: return@withLock
                val live = liveGuid
                if (enabled() && reason != SwitchReason.MANUAL) {
                    var d = governor.decide(reason, System.currentTimeMillis())
                    if (d is SwitchDecision.Defer) {
                        delay((d.untilMs - System.currentTimeMillis()).coerceIn(0L, 20_000L))
                        d = governor.decide(reason, System.currentTimeMillis())
                    }
                    if (d !is SwitchDecision.Allow) {
                        log("$reason denied ($d), keeping ${live?.take(6)}")
                        if (live != null) MmkvManager.setSelectServer(live)
                        return@withLock
                    }
                }
                log("$reason -> ${target.take(6)} ($why)")
                governor.recordSwitch(reason, System.currentTimeMillis())
                StandbyManager.consume(target)
                reload(ctx, target)
            }
        }
    }
}
