package com.v2ray.ang.automode.sup

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.FastConnect
import com.v2ray.ang.automode.LastGoodPool
import com.v2ray.ang.automode.V3Tuning
import com.v2ray.ang.automode.ZombieGuard
import com.v2ray.ang.automode.ZombieReason
import com.v2ray.ang.core.CoreServiceManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.handler.SpeedtestManager
import com.v2ray.ang.helper.MessageHelper
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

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
    private const val RACE_N = 3

    /** The last race found no open port at all: the line was down. */
    @Volatile
    private var nobodyAnswered = false
    private const val RACE_ALL = 80
    private const val MAX_CHECKS = 12
    private const val KNOCK_GAP_MS = 60L
    private const val KNOCK_MS = 2_500
    private const val OWN_LEAD_MS = 1_000L
    private const val SHORT_REST_MS = 15_000L
    private const val RACE_CUT_MS = 45_000L

    private val governor = SwitchGovernor()
    /** Until when each one rests: fixed at the failure, so a cut that ends does not stretch it. */
    private val skipped = ConcurrentHashMap<String, Long>()

    /** Of the [skipped] ones, those that failed the full check: asking again costs data, not just a knock. */
    private val failedCheck = ConcurrentHashMap.newKeySet<String>()
    /** Put to rest by the latest race. */
    private val lastRested = java.util.concurrent.CopyOnWriteArrayList<String>()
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
        /** False: [markAs] applies only when there is a config to switch to; the only way out is never trashed. */
        markIfAlone: Boolean = true,
    ): Result = lock.withLock {
        val now = System.currentTimeMillis()
        if (enabled()) {
            when (val d = governor.decide(reason, now)) {
                is SwitchDecision.Defer -> { log("defer $reason until +${(d.untilMs - now) / 1000}s"); return@withLock Result(Kind.DEFERRED, d.untilMs) }
                is SwitchDecision.Paused -> { log("paused (3 switches in 2 min), keeping the current config for +${(d.untilMs - now) / 1000}s"); return@withLock Result(Kind.PAUSED, d.untilMs) }
                SwitchDecision.Allow -> {}
            }
        }
        fun trash() {
            val profile = MmkvManager.decodeServerConfig(current)
            if (markAs != null && profile != null && !StandbyManager.isManual(current)) {
                try { ZombieGuard.markZombie(profile, markAs) } catch (_: Throwable) {}
                LastGoodPool.drop(current)
            }
        }
        if (reason != SwitchReason.PREFER) {
            skipped[current] = now + StandbyManager.restMs()
            if (markIfAlone) trash()
        }
        val target = if (forced != null) forced.takeIf { SwitchPlan.usable(it, current) } else chooseTarget(ctx, current)
        if (target == null) { log("no alternative for ${current.take(6)} ($reason: $why)"); return@withLock Result(Kind.NO_CANDIDATE) }
        // The user picked another server while the candidates were tested: that pick wins.
        if (MmkvManager.getSelectServer() != current) { log("selection changed meanwhile, leaving it"); return@withLock Result(Kind.DEFERRED, System.currentTimeMillis()) }
        if (reason != SwitchReason.PREFER && !markIfAlone) trash()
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
     * candidate that was not tried (unverified, still better than staying on a dead config; never on a cut line).
     */
    private suspend fun chooseTarget(ctx: Context, current: String): String? {
        val now = System.currentTimeMillis()
        skipped.entries.removeIf { now > it.value }
        val cur = MmkvManager.decodeServerConfig(current)
        val fp = cur?.let { runCatching { ZombieGuard.fingerprint(it) }.getOrNull() }
        val subnet = StandbyLogic.subnet24(cur?.server)
        fun ordered(): List<StandbyCand> {
            val cands = StandbyManager.candidates()
            val strict = StandbyLogic.order(cands, current, fp, subnet, skipped.keys, StandbyManager.manualGuids())
            return strict.ifEmpty { StandbyLogic.order(cands, current, fp, null, skipped.keys, StandbyManager.manualGuids()) }
        }
        // The rested ones follow, the longest rested first: a closed port may be open again and a knock is cheap.
        // One that failed the full check waits out its rest, or every round would download again; on a cut a few may try.
        failedCheck.retainAll(skipped.keys)
        val (costly, cheap) = StandbyLogic.order(StandbyManager.candidates(), current, fp, null, emptySet())
            .sortedBy { skipped[it.guid] ?: 0L }.partition { it.guid in failedCheck }
        val first = (ordered() + cheap + costly.take(if (StandbyManager.cut()) RACE_N else 0)).distinctBy { it.guid }
        if (first.isEmpty()) return null
        val spare = StandbyManager.ready(current)?.takeIf { !skipped.containsKey(it) }
        if (spare != null && !StandbyManager.cut()) { log("using hot standby ${spare.take(6)}"); return spare }
        val winner = raceTop(ctx, current, withSpare(spare, first))
        if (winner != null) return winner
        // On a cut an untested server is no better than one that may be back in a minute: keep asking both.
        return if (StandbyManager.cut() || nobodyAnswered) null else ordered().firstOrNull()?.guid
    }

    /** On a cut a server that passed a minute ago may be gone: the spare only gets the first place in the race. */
    private fun withSpare(spare: String?, rest: List<StandbyCand>): List<StandbyCand> =
        (StandbyManager.candidates().filter { it.guid == spare } + rest).distinctBy { it.guid }.take(RACE_ALL)

    /** A server that works right now, for a live one that just missed a long wait on a cut line. Switches nothing. */
    suspend fun findVerified(ctx: Context, current: String, reason: SwitchReason): String? {
        if (enabled() && governor.decide(reason, System.currentTimeMillis()) != SwitchDecision.Allow) return null
        val p = MmkvManager.decodeServerConfig(current) ?: return null
        val now = System.currentTimeMillis()
        skipped.entries.removeIf { now > it.value }
        val fp = runCatching { ZombieGuard.fingerprint(p) }.getOrNull()
        val rest = StandbyLogic.order(StandbyManager.candidates(), current, fp, null, skipped.keys, StandbyManager.manualGuids())
        return raceTop(ctx, current, withSpare(StandbyManager.ready(current)?.takeIf { !skipped.containsKey(it) }, rest))
    }

    /** The line itself was down: what the race saw says nothing about those servers. */
    fun forgiveLastRace() = lastRested.forEach { skipped.remove(it) }

    /**
     * All of [cands], in order: a cheap knock on the port for each, the full check (at most [RACE_N] at once) for
     * those that answer. The first that passes wins; the next ones follow at once, without waiting for a new round.
     */
    private suspend fun raceTop(ctx: Context, current: String, cands: List<StandbyCand>): String? {
        lastRested.clear()
        if (cands.isEmpty()) return null
        val own = StandbyManager.manualGuids()
        val cut = StandbyManager.cut()
        val ch = Channel<Pair<String, Boolean?>>(cands.size)
        val sem = Semaphore(RACE_N)
        val checks = AtomicInteger(0)
        val asked = AtomicInteger(0)
        val open = AtomicInteger(0)
        val untested = ConcurrentHashMap.newKeySet<String>()
        val shut = ArrayList<String>()
        nobodyAnswered = false
        fun rest(g: String, brief: Boolean = false) {
            skipped[g] = System.currentTimeMillis() + if (brief || g in own) SHORT_REST_MS else StandbyManager.restMs()
            lastRested += g
            StandbyManager.consume(g)
        }
        // His own servers get a short start: the others must not take the places first.
        val lead = if (cands.any { it.guid in own }) OWN_LEAD_MS else 0L
        // In [scope], not a child: a dead loser sits in a blocking read and must not hold back the winner.
        val jobs = cands.mapIndexed { i, c ->
            scope.launch {
                delay(i * KNOCK_GAP_MS + if (c.guid in own) 0L else lead)
                val ok = if (!answers(c.guid, asked, open)) null else sem.withPermit {
                    if (c.guid !in own && checks.incrementAndGet() > MAX_CHECKS) { untested += c.guid; null }
                    else StandbyManager.verify(ctx, c.guid, c.guid in own).ok
                }
                ch.trySend(c.guid to ok)
            }
        }
        var winner: String? = null
        try { withTimeoutOrNull(if (cut) RACE_CUT_MS else StandbyManager.verifyCapMs() * 2) {
            for (i in cands.indices) {
                var got = ch.tryReceive().getOrNull()
                while (got == null) {
                    if (MmkvManager.getSelectServer() != current) return@withTimeoutOrNull // the user picked one: make way
                    delay(50)
                    got = ch.tryReceive().getOrNull()
                }
                val (g, ok) = got
                if (ok == true) { winner = g; break }
                if (g in untested) continue // over this round's budget: its turn comes in the next one
                if (ok == null) { shut += g; continue }
                rest(g)
                failedCheck += g
            }
        } } finally { jobs.forEach { it.cancel() } }
        // Not one door open: that is the line, not the servers.
        nobodyAnswered = winner == null && asked.get() > 0 && open.get() == 0
        // On a cut a closed port may be open again in seconds.
        if (!nobodyAnswered) shut.forEach { rest(it, brief = cut) }
        return winner
    }

    /** Does the port answer? UDP servers cannot be asked this way and count as yes. */
    private suspend fun answers(guid: String, asked: AtomicInteger, open: AtomicInteger): Boolean {
        val p = MmkvManager.decodeServerConfig(guid) ?: return false
        if (!FastConnect.needsKnock(p)) return true
        val port = p.serverPort?.toIntOrNull() ?: return false
        asked.incrementAndGet()
        val ms = withContext(Dispatchers.IO) { SpeedtestManager.socketConnectTime(p.server ?: return@withContext -1L, port, KNOCK_MS) }
        return (ms > -1L).also { if (it) open.incrementAndGet() }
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
