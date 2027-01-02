package com.v2ray.ang.automode

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.gate.GateFail
import com.v2ray.ang.automode.gate.GateLogic
import com.v2ray.ang.automode.gate.GateVerdict
import com.v2ray.ang.automode.gate.GoLiveGate
import com.v2ray.ang.automode.brain.Brain
import com.v2ray.ang.automode.brain.FragmentTuner
import com.v2ray.ang.automode.brain.PreWarm
import com.v2ray.ang.automode.brain.Timeouts
import com.v2ray.ang.automode.gate.VerifyQueue
import com.v2ray.ang.automode.health.Health
import com.v2ray.ang.automode.health.HealthGuard
import com.v2ray.ang.automode.national.NVerdict
import com.v2ray.ang.automode.national.NationalEnv
import com.v2ray.ang.automode.national.NationalGate
import com.v2ray.ang.automode.national.WhiteSni
import com.v2ray.ang.core.CoreConfigManager
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.isComplexType
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.handler.SpeedtestManager
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/** Where a candidate is verified. Kept in one place, with the Iran variants. */
object VerifyTargets {
    val GLOBAL = listOf(
        "https://www.gstatic.com/generate_204",
        "https://www.cloudflare.com/cdn-cgi/trace",
        "https://www.youtube.com/generate_204",
    )
    val IRAN_EXTRA = listOf("https://www.aparat.com/", "https://www.digikala.com/")

    /**
     * Real sites a user opens. Some servers pass only the well-known check URLs (gstatic,
     * cloudflare) and reset every other TLS connection: connected, but YouTube/BBC never load.
     * Outside Iran mode a config must also open one of these.
     */
    const val PAGE = "https://www.youtube.com/"
    val OPEN_WEB = listOf("https://www.youtube.com/generate_204", "https://www.wikipedia.org/")

    fun list(iranMode: Boolean): List<String> =
        if (iranMode) listOf(IranMode.probeUrl(), IRAN_EXTRA[0], IRAN_EXTRA[1]) else GLOBAL
}

/**
 * Fast connect: race the saved reserve first, then a streaming race over fresh candidates,
 * connecting on the FIRST config that survives verification and filling a small pool of
 * verified configs behind it.
 *
 *  A  reserve race: top 8 by history, 250 ms stagger, 5 in flight
 *  B  streaming race: 8 knocks (TCP) feed 5 test workers with the servers that answered
 *  C  widen to 7 workers at 12 s while nothing has verified
 *  D  hard stop at 19 s: never an unverified config. A fresh LastGoodPool config that
 *     re-verifies (2 of 3 targets + >=256 KB) goes live; otherwise keep searching
 *     ("Searching for a verified server") and connect nothing. The live guard then
 *     checks the connected tunnel ~5 s later and every 60 s from the VPN process.
 *  E  pool fill behind the first winner: up to 6 verified (<=3 per source, <=2 per /24)
 */
class FastConnect(
    private val context: Context,
    private val iranMode: Boolean,
    private val maxDelayMs: () -> Long,
    private val report: (String) -> Unit,
    private val isStopped: () -> Boolean,
) {

    data class Verified(val ref: AutoModeEngine.ServerRef, val delayMs: Long, val score: Double)
    data class RaceResult(
        val verified: List<Verified>,
        /** Verified first, then configs that passed the first probe but not verification. */
        val working: List<AutoModeEngine.ServerRef>,
        val delays: Map<String, Long>,
    )

    private class Probe(
        val ref: AutoModeEngine.ServerRef,
        val d1: Long,
        val content: String,
        /** 2.7: anti-DPI variant this probe won with (NONE = plain, the normal case). */
        val variant: FragmentTuner.Variant = FragmentTuner.Variant.NONE,
    )

    /** 2.7: a real connect always wins over a background pre-warm. */
    @Suppress("unused")
    private val preWarmStopped = try { PreWarm.cancel() } catch (_: Throwable) {}

    /** 2.7 adaptive budgets: learned per network inside [0.6x, 1.5x] of the constants; no data = the constants. */
    private val tcpMs: Int by lazy { maxOf(TCP_MS, Timeouts.tcpMs(AutoModeHistory.networkKey, TCP_MS)) }
    private val learnedProbeMs: Long by lazy { Timeouts.probeMs(AutoModeHistory.networkKey, PROBE_MS) }
    private val rescues = java.util.concurrent.atomic.AtomicInteger(0)

    private val allDelays = ConcurrentLinkedQueue<Long>()

    /** v3: every config passes the go-live gate before it may go live (flag pref_auto_v3_gate). */
    private val v3 = V3Tuning.gateEnabled()
    /** Gated configs that were alive but slow; one goes live when nothing better came by its [softReadyAt]. */
    private val soft = CopyOnWriteArrayList<Verified>()
    private val softReadyAt = java.util.concurrent.ConcurrentHashMap<String, Long>()
    @Volatile private var raceStart = System.currentTimeMillis()

    /**
     * The line is cut (national internet): few servers can work and nothing else uses the line, so test wide, and
     * accept what moves data at all ([NationalGate]).
     */
    @Volatile var cut = NationalEnv.freshState()?.cut == true // the last look, until this run has its own

    /** This run itself saw the cut; only then is the race widened, which cannot be undone. */
    @Volatile var cutSeen = false

    /** When a server went live, from here or from elsewhere. The line then belongs to the user's first page for [SETTLE_MS]. */
    @Volatile var liveAt = 0L
    fun settling() = liveAt.let { it != 0L && System.currentTimeMillis() - it < SETTLE_MS }

    /** Failures seen before any server answered may be the line's fault; they count only once one did. */
    private val suspects = ConcurrentLinkedQueue<Pair<ProfileItem, ZombieReason>>()
    @Volatile private var lineProven = false

    private fun mark(p: ProfileItem, reason: ZombieReason) {
        if (lineProven) ZombieGuard.markZombie(p, reason) else suspects.add(p to reason)
    }

    private fun lineProven() {
        if (lineProven || cut) return
        lineProven = true
        while (true) { val (p, r) = suspects.poll() ?: break; ZombieGuard.markZombie(p, r) }
    }

    private fun keepSoft(v: Verified, readyAt: Long) {
        softReadyAt[v.ref.guid] = readyAt
        soft.add(v)
    }

    private fun scoreOf(ref: AutoModeEngine.ServerRef, typical: Long, verifyScore: Double): Double {
        val ewma = AutoModeHistory.ewma(ref.guid).let { if (it <= 0) typical.toDouble() else it }
        val stability = AutoModeHistory.mean(ref.guid)
        return 0.5 * verifyScore + 0.3 * stability + 0.2 * (1.0 / (1.0 + ewma / 1500.0)) +
            ScoreWeights.DELAY_WEIGHT * (1.0 / (1.0 + typical / 800.0)) + 0.05 * SpeedStore.signal(ref.guid)
    }

    /** v3 go-live gate on one throwaway core. PASS gives a Verified; SOFT is kept aside; FAIL is marked. */
    private suspend fun gateVerify(p: Probe): Verified? {
        if (cut) {
            val o = NationalGate.run(context, p.ref.guid, needUpload = WhiteSni.isCdnFronted(p.ref.profile))
            LogUtil.i(SpeedTargets.TAG, "cut gate ${p.ref.guid.take(6)} ${o.verdict} ${o.downBytes} B ${o.ms} ms")
            val v = Verified(p.ref, p.d1, scoreOf(p.ref, p.d1, if (o.verdict == NVerdict.PASS) 1.0 else 0.5))
            if (o.verdict == NVerdict.SOFT) keepSoft(v, System.currentTimeMillis() + SOFT_WAIT_MS)
            return v.takeIf { o.verdict == NVerdict.PASS }
        }
        val net = AutoModeHistory.networkKey
        val usable = { keepSoft(Verified(p.ref, p.d1, scoreOf(p.ref, p.d1, 0.5)), System.currentTimeMillis()) }
        val o = GoLiveGate.run(context, p.ref.guid, iranMode, usable) { sample ->
            GateLogic.threshold(FastSettings.ratio(), FastSettings.floorKBps(), LineBaseline.cached(net), LineBaseline.ageMs(net), sample)
        }
        LogUtil.i(SpeedTargets.TAG, "gate ${p.ref.guid.take(6)} ${o.verdict} ${o.reason ?: ""} ${o.kbps.toInt()} KB/s ${o.bytes} B ${o.ms} ms")
        if (o.bytes > 0) SpeedStore.put(p.ref.guid, o.kbps)
        // v3 health: judge this connect against the config baseline BEFORE it moves (adds no probe: reuses the
        // gate RTT and throughput). BAD never goes live from the race; it is only a last resort at the hard stop.
        val health = if (o.verdict != GateVerdict.FAIL) HealthGuard.onConnect(p.ref.guid, p.ref.profile, p.d1, if (o.bytes > 0) o.kbps else 0.0) else null
        if (health?.verdict == Health.BAD) {
            LogUtil.i(SpeedTargets.TAG, "health BAD ${p.ref.guid.take(6)}: skipped, next candidate")
            keepSoft(Verified(p.ref, p.d1, scoreOf(p.ref, p.d1, 0.1)), raceStart + HARD_STOP_MS)
            return null
        }
        val healthX = if (health?.verdict == Health.DEGRADED) 0.85 else 1.0
        return when (o.verdict) {
            GateVerdict.PASS -> {
                com.v2ray.ang.automode.golden.GoldenBook.recordPass(p.ref.profile, o.kbps)
                Verified(p.ref, p.d1, scoreOf(p.ref, p.d1, 1.0) * healthX)
            }
            GateVerdict.SOFT -> {
                keepSoft(
                    Verified(p.ref, p.d1, scoreOf(p.ref, p.d1, 0.5) * healthX),
                    softReadyAt(raceStart, System.currentTimeMillis(), o.kbps, o.bytes.toLong()),
                )
                null
            }
            GateVerdict.FAIL -> {
                com.v2ray.ang.automode.golden.GoldenBook.recordFail(p.ref.profile)
                mark(p.ref.profile, when (o.reason) {
                    GateFail.DEAD_AFTER_CONNECT -> ZombieReason.DEAD_AFTER_CONNECT
                    else -> ZombieReason.TIMEOUT // the probe just passed: a flaky line, not a dead server
                })
                null
            }
        }
    }

    private suspend fun verifyAny(p: Probe): Verified? {
        if (p.variant == FragmentTuner.Variant.NONE) return if (v3) gateVerify(p) else verify(p)
        // 2.7: the probe only passed with an anti-DPI variant. The gate / real connect rebuild the config from the
        // profile, so announce the variant for them, and remember it for this network when the config is accepted.
        val pk = FragmentTuner.profileKey(p.ref.profile)
        val tk = FragmentTuner.trialKey(p.ref.profile)
        FragmentTuner.beginTrial(tk, p.variant)
        try {
            val v = if (v3) gateVerify(p) else verify(p)
            if (v != null || soft.any { it.ref.guid == p.ref.guid }) {
                FragmentTuner.remember(AutoModeHistory.networkKey, pk, p.variant)
                LogUtil.i(SpeedTargets.TAG, "variant ${p.variant} kept for ${p.ref.guid.take(6)}")
            }
            return v
        } finally {
            FragmentTuner.endTrial(tk)
        }
    }
    private val probes = java.util.concurrent.atomic.AtomicInteger(0)

    private fun floorFor(p: ProfileItem): Long {
        if (iranMode && IranMode.isIranianAddress(p.server)) return PingCensor.IRAN_FLOOR_MS
        return PingCensor.floorFor(allDelays)
    }

    private val knockLock = Any()
    private var nextKnock = 0L

    /**
     * Does the server's port answer? One try, long enough for the second SYN (sent after 1 s): on a bad hour one
     * first SYN in five is lost, and then a good server answers after 1.2 to 1.4 s.
     */
    private suspend fun knock(p: ProfileItem): Boolean {
        val port = p.serverPort?.toIntOrNull() ?: return false
        val host = p.server ?: return false
        val net = AutoModeHistory.networkKey
        delay(synchronized(knockLock) {
            val now = System.currentTimeMillis()
            nextKnock = maxOf(nextKnock + KNOCK_GAP_MS, now)
            nextKnock - now
        })
        while (settling() && !isStopped()) delay(200) // a server went live while this one waited its turn
        val t0 = System.currentTimeMillis()
        val tcp = withContext(Dispatchers.IO) { SpeedtestManager.socketConnectTime(host, port, tcpMs) }
        if (tcp <= -1L) {
            val fast = System.currentTimeMillis() - t0 < tcpMs - 300
            mark(p, if (fast) ZombieReason.CONN_REFUSED else ZombieReason.TIMEOUT)
            return false
        }
        Timeouts.recordTcp(net, tcp)
        LineLatency.record(net, tcp)
        return true
    }

    private suspend fun probeOne(r: AutoModeEngine.ServerRef, knocked: Boolean = false, counted: Boolean = true): Probe? {
        val p = r.profile
        if (counted) probes.incrementAndGet()
        val net = AutoModeHistory.networkKey
        val tcpOk = needsKnock(p)
        if (tcpOk && !knocked && !knock(p)) return null
        val cfg = CoreConfigManager.getV2rayConfig4Speedtest(context, r.guid)
        if (!cfg.status) { mark(p, ZombieReason.NOT_TLS); return null }
        // A filtered site at once: a server that only opens allowed sites is no use. Its real page, past the point where
        // the filter cuts a connection it lets start (about 16 KB), so a server that passes may go live right away.
        val page = !iranMode
        val u1 = if (iranMode) VerifyTargets.list(true)[0] else if (page) VerifyTargets.PAGE else VerifyTargets.OPEN_WEB[0]
        // Read after the TCP check: this race's own handshakes say how slow the line is.
        val slow = LineLatency.factor()
        val probeMs = when {
            cut -> CUT_PROBE_MS
            slow > 1.0 -> maxOf(learnedProbeMs, (PROBE_MS * slow).toLong())
            else -> learnedProbeMs
        }
        // No retry: the core itself redials a silent first flight (core-patch/hedge.go) inside this one probe.
        val d1 = NativeProbe.measure(cfg.content, u1, probeMs, if (page) PAGE_BYTES else 0)
        if (d1 <= 0) return failedProbe(r, cfg.content, u1, tcpOk, NativeProbe.takeReason(cfg.content) ?: ZombieReason.TIMEOUT)
        if (!cut && d1 > maxDelayMs()) return null
        if (!cut) Timeouts.recordProbe(net, d1)
        allDelays.add(d1)
        lineProven()
        if (page && liveAt == 0L) keepSoft(Verified(r, d1, scoreOf(r, d1, 0.5)), System.currentTimeMillis())
        return Probe(r, d1, cfg.content)
    }

    /**
     * The plain probe failed. When the server answered TCP but the TLS handshake died, try the same config with
     * up to [FragmentTuner.MAX_EXTRA] anti-DPI variants in parallel (short budget, own coroutine: other
     * candidates are not held back). Winner = lowest delay; otherwise the config is marked as before.
     */
    private suspend fun failedProbe(
        r: AutoModeEngine.ServerRef, content: String, url: String, tcpOk: Boolean, reason: ZombieReason,
    ): Probe? {
        val p = r.profile
        if (FragmentTuner.rescuable(reason.name) && !isStopped() &&
            FragmentTuner.mayRescue(Brain.fragmentOn(), tcpOk, rescues.get())
        ) {
            rescues.incrementAndGet()
            val net = AutoModeHistory.networkKey
            val pk = FragmentTuner.profileKey(p)
            if (FragmentTuner.winner(net, pk) != null) FragmentTuner.forget(net, pk) // cached variant no longer works
            val limit = minOf(learnedProbeMs, FragmentTuner.RESCUE_PROBE_MS)
            val won = try {
                coroutineScope {
                    FragmentTuner.EXTRA.take(FragmentTuner.MAX_EXTRA).map { v ->
                        async {
                            val c = FragmentTuner.applyVariant(content, v) ?: return@async null
                            val d = NativeProbe.measure(c, url, limit)
                            if (d in 1..maxDelayMs()) Triple(v, d, c) else null
                        }
                    }.awaitAll().filterNotNull().minByOrNull { it.second }
                }
            } catch (_: Throwable) { null }
            if (won != null) {
                LogUtil.i(SpeedTargets.TAG, "variant ${won.first} rescued ${r.guid.take(6)} ${won.second} ms")
                allDelays.add(won.second)
                return Probe(r, won.second, won.third, won.first)
            }
        }
        mark(p, reason)
        return null
    }

    /** 2 of 3 URLs, delays within 4x of each other, none implausibly fast or identical. */
    private suspend fun verify(p: Probe): Verified? {
        val urls = VerifyTargets.list(iranMode)
        val extra = coroutineScope {
            listOf(urls[1], urls[2]).map { u -> async { NativeProbe.measure(p.content, u, PROBE_MS) } }.awaitAll()
        }
        var ds = (listOf(p.d1) + extra).filter { it > 0 }
        var webOk = iranMode || extra[1] > 0
        if (ds.size < 2 || !webOk) {
            val again = coroutineScope {
                listOf(urls[1], urls[2]).map { u -> async { NativeProbe.measure(p.content, u, PROBE_MS) } }.awaitAll()
            }
            if (ds.size < 2) ds = (listOf(p.d1) + again).filter { it > 0 }
            webOk = webOk || again[1] > 0
        }
        // Check URLs answer but YouTube does not: one more real site before calling it whitelist-only.
        if (ds.size >= 2 && !webOk) webOk = NativeProbe.measure(p.content, VerifyTargets.OPEN_WEB[1], PROBE_MS) > 0
        if (ds.size < 2 || !webOk) {
            mark(p.ref.profile, if (ds.size >= 2) ZombieReason.WHITELIST else ZombieReason.HTTP_FAIL)
            return null
        }
        val floor = floorFor(p.ref.profile)
        if (ds.any { PingCensor.belowFloor(it, floor) }) return null
        if (ds.size == 3 && ds.max() - ds.min() <= 3) return null
        if (ds.max() > 4 * ds.min()) return null
        val typical = ds.sorted()[ds.size / 2]
        val verifyScore = ds.size / 3.0
        val ewma = AutoModeHistory.ewma(p.ref.guid).let { if (it <= 0) typical.toDouble() else it }
        val stability = AutoModeHistory.mean(p.ref.guid)
        val score = 0.5 * verifyScore + 0.3 * stability + 0.2 * (1.0 / (1.0 + ewma / 1500.0)) +
            ScoreWeights.DELAY_WEIGHT * (1.0 / (1.0 + typical / 800.0)) + 0.05 * SpeedStore.signal(p.ref.guid)
        return Verified(p.ref, typical, score)
    }

    /** Phase A. First verified reserve config wins; null when none does. */
    suspend fun reserveRace(
        reserve: List<AutoModeEngine.ServerRef>,
        manual: Set<String> = emptySet(),
        limitMs: Long = RESERVE_MS,
    ): Verified? {
        if (reserve.isEmpty()) return null
        val byGuid = reserve.associateBy { it.guid }
        // The user's own configs go first (stable), then the history order.
        val own = reserve.filter { it.guid in manual }
        val last = MmkvManager.getSelectServer()
        val ordered = RunPolicy.savedFirst(
            own.filter { !ZombieGuard.isBad(it.profile) } + own.filter { ZombieGuard.isBad(it.profile) },
            AutoModeHistory.order(reserve.map { it.guid }).mapNotNull { byGuid[it] },
            last, RESERVE_TOP,
        ) { it.guid }.take(RESERVE_ALL)
        val winner = CompletableDeferred<Verified?>()
        val v = coroutineScope {
            val sem = Semaphore(RESERVE_INFLIGHT)
            val jobs = ordered.mapIndexed { i, r ->
                launch {
                    delay(i * RESERVE_GAP_MS)
                    // The knock is cheap and outside the slots: a list of dead servers must not hold back the live one.
                    if (winner.isCompleted || isStopped()) return@launch
                    val knocked = needsKnock(r.profile)
                    if (knocked && !knock(r.profile)) { AutoModeHistory.record(r.guid, false, 0, false); return@launch }
                    sem.withPermit {
                        if (winner.isCompleted || isStopped()) return@launch
                        val pr = probeOne(r, knocked, counted = false)
                        // His own server or the last one used: a real page through it is enough. Speed is judged after the connect.
                        val ver = if (pr != null && !iranMode && (r.guid in manual || r.guid == last)) Verified(r, pr.d1, scoreOf(r, pr.d1, 1.0))
                            else pr?.let { verifyAny(it) }
                        AutoModeHistory.record(r.guid, ver != null, pr?.d1 ?: 0, ver != null)
                        if (pr != null) MmkvManager.encodeServerTestDelayMillis(r.guid, pr.d1)
                        if (ver != null) winner.complete(ver)
                    }
                }
            }
            launch { jobs.joinAll(); winner.complete(null) }
            launch {
                while (!isStopped()) {
                    soft.firstOrNull { v -> ordered.any { it.guid == v.ref.guid } && System.currentTimeMillis() >= (softReadyAt[v.ref.guid] ?: 0L) }
                        ?.let { winner.complete(it) }
                    delay(100)
                }
                winner.complete(null)
            }
            val res = withTimeoutOrNull(limitMs) { winner.await() }
            this.coroutineContext.job.cancelChildren()
            res
        }
        AutoModeHistory.flushNow()
        return v
    }

    /**
     * Phases B-E. [onFirst] runs once, on the first verified config. [order] returns a
     * priority (higher first); [sourceOf] and [outcome] feed pool diversity and learning.
     */
    suspend fun race(
        candidates: List<AutoModeEngine.ServerRef>,
        priority: (AutoModeEngine.ServerRef) -> Double,
        sourceOf: (AutoModeEngine.ServerRef) -> String,
        outcome: (AutoModeEngine.ServerRef, Boolean) -> Unit,
        onFirst: (Verified) -> Unit,
        feed: CandidateFeed<AutoModeEngine.ServerRef>? = null,
        speedGate: (suspend (Verified) -> Boolean)? = null,
        fallback: List<AutoModeEngine.ServerRef> = emptyList(),
        strict: (suspend (Verified) -> Boolean)? = null,
    ): RaceResult {
        val poolTarget = FastSettings.poolTarget
        val queue = ConcurrentLinkedQueue(ZombieGuard.prefilter(candidates.sortedByDrawDescending(priority)) { it.profile })
        val gateLock = kotlinx.coroutines.sync.Mutex()
        val gateSlots = Semaphore(V3Tuning.GATE_PARALLEL + CUT_GATES, CUT_GATES)
        val vq = VerifyQueue<Probe>()
        // Servers whose port answered, in the order they answered. Most of a list is dead on a filtered line, so the
        // knocks run wide and cheap, and a test worker never waits on a dead address.
        val ready = ConcurrentLinkedQueue<AutoModeEngine.ServerRef>()
        val knocking = java.util.concurrent.atomic.AtomicInteger(0)
        val readyFirst = ConcurrentLinkedQueue<AutoModeEngine.ServerRef>()
        fun nextRef(): AutoModeEngine.ServerRef? = readyFirst.poll() ?: ready.poll()
        fun unknocked(): Boolean = !queue.isEmpty() || (feed != null && (feed.isOpen || !feed.isEmpty()))
        fun moreComing(): Boolean = unknocked() || knocking.get() > 0 || !ready.isEmpty() || !readyFirst.isEmpty()
        val verified = CopyOnWriteArrayList<Verified>()
        val working = CopyOnWriteArrayList<AutoModeEngine.ServerRef>()
        val delays = java.util.concurrent.ConcurrentHashMap<String, Long>()
        val stop = AtomicBoolean(false)
        val firstAt = AtomicLong(0)
        val start = System.currentTimeMillis()
        raceStart = start
        val workers = CopyOnWriteArrayList<Job>()
        val perSource = HashMap<String, Int>()
        val perNet = HashMap<String, Int>()

        fun accept(v: Verified): Boolean = synchronized(perSource) {
            if (verified.any { it.ref.guid == v.ref.guid }) return false // already live from its first good site
            val s = sourceOf(v.ref)
            val n = net24(v.ref.profile.server)
            if ((perSource[s] ?: 0) >= POOL_PER_SOURCE || (perNet[n] ?: 0) >= POOL_PER_NET) return false
            perSource[s] = (perSource[s] ?: 0) + 1
            perNet[n] = (perNet[n] ?: 0) + 1
            verified.add(v)
            true
        }

        coroutineScope {
            suspend fun workerLoop(id: Int) {
                while (!stop.get() && !isStopped() && isActive) {
                    if (id >= WORKERS_LIVE && firstAt.get() != 0L) break
                    if (settling()) { delay(200); continue }
                    // v3: take the best probed config (delay ascending, slow ones last) when a gate slot is free.
                    var gated: Probe? = null
                    // While a server that opened a page waits to go live, a second look at it would only slow that down.
                    val landing = firstAt.get() == 0L && !iranMode && !cut && soft.isNotEmpty()
                    if (v3 && !landing && gateSlots.tryAcquire()) {
                        gated = vq.poll(allowLate = System.currentTimeMillis() - start >= V3Tuning.LATE_VERIFY_AFTER_MS || !moreComing())
                        if (gated == null) gateSlots.release()
                    }
                    val pr: Probe?
                    val r: AutoModeEngine.ServerRef
                    if (gated != null) {
                        pr = gated
                        r = gated.ref
                    } else {
                        val nr = nextRef()
                        if (nr == null) {
                            if (v3 && !vq.isEmpty()) { delay(FEED_POLL_MS); continue }
                            if (moreComing()) { delay(FEED_POLL_MS); continue }
                            break
                        }
                        r = nr
                        pr = try { probeOne(r, knocked = true) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Throwable) { null }
                        if (pr == null) { outcome(r, false); AutoModeHistory.record(r.guid, false, 0, false); continue }
                        delays[r.guid] = pr.d1
                        MmkvManager.encodeServerTestDelayMillis(r.guid, pr.d1)
                        if (v3) { vq.add(pr, (pr.d1 / LineLatency.factor()).toLong()); continue }
                    }
                    val ver = try { verifyAny(pr) } finally { if (gated != null) gateSlots.release() }
                    outcome(r, ver != null)
                    AutoModeHistory.record(r.guid, ver != null, pr.d1, ver != null)
                    if (ver == null) { working.add(r); continue }
                    if (!accept(ver)) continue
                    val isFirst = firstAt.compareAndSet(0, System.currentTimeMillis())
                    if (isFirst) {
                        report("First verified server found, connecting.")
                        onFirst(ver)
                    }
                    // Pool entries must also be fast enough for this line. The first one is
                    // already live, so it stays whatever the gate says.
                    if (!v3 && speedGate != null) {
                        val good = gateLock.withLock { speedGate(ver) }
                        if (!good && !isFirst) verified.remove(ver)
                    }
                }
            }

            suspend fun knockLoop(id: Int) {
                while (!stop.get() && !isStopped() && isActive) {
                    if (id >= WORKERS_LIVE && firstAt.get() != 0L) break
                    if (settling()) { delay(200); continue }
                    if (feed?.hasUrgent() != true && ready.size >= (if (cut) CUT_READY_MAX else READY_MAX)) { delay(FEED_POLL_MS); continue }
                    knocking.incrementAndGet()
                    try {
                        val first = feed?.pollUrgent()
                        val r = first ?: queue.poll() ?: feed?.poll()
                        if (r != null) {
                            if (!needsKnock(r.profile) || knock(r.profile)) (if (first != null) readyFirst else ready).add(r)
                            else { outcome(r, false); AutoModeHistory.record(r.guid, false, 0, false) }
                            continue
                        }
                    } finally { knocking.decrementAndGet() }
                    if (!unknocked()) break
                    delay(FEED_POLL_MS)
                }
            }

            // Hard-stop fallback: only a fresh LastGoodPool config that verifies again (and
            // pulls >=256 KB through [strict]) may go live. Nothing unverified ever does.
            suspend fun poolFallback() {
                for (r in fallback) {
                    if (stop.get() || isStopped() || firstAt.get() != 0L) return
                    val pr = try { probeOne(r) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Throwable) { null } ?: continue
                    val ver = verifyAny(pr) ?: continue
                    if (!v3 && strict != null && !strict(ver)) continue
                    if (!accept(ver)) continue
                    if (firstAt.compareAndSet(0, System.currentTimeMillis())) {
                        report("Connecting on a re-verified server from the last good list.")
                        onFirst(ver)
                    }
                    return
                }
            }

            val wide = launch {
                while (!cutSeen) delay(FEED_POLL_MS)
                val likely = { r: AutoModeEngine.ServerRef -> WhiteSni.cutRank(r.profile) < 2 }
                feed?.offer(queue.filter { likely(it) && queue.remove(it) }.sortedBy { WhiteSni.cutRank(it.profile) }, first = true)
                feed?.promote(likely)
                repeat(CUT_GATES) { gateSlots.release() }
                repeat(CUT_KNOCKERS) { i -> launch { knockLoop(KNOCKERS + i) } }
                repeat(CUT_WORKERS) { i -> workers.add(launch { workerLoop(WORKERS + WIDEN_EXTRA + i) }) }
            }
            val knockers = List(KNOCKERS) { i -> launch { knockLoop(i) } }
            repeat(WORKERS) { i -> workers.add(launch { workerLoop(i) }) }
            val widen = launch {
                delay(WIDEN_MS)
                if (verified.isEmpty()) {
                    report("Widening the search.")
                    repeat(WIDEN_EXTRA) { i -> workers.add(launch { workerLoop(WORKERS + i) }) }
                }
            }
            var poolTried = false
            var searchShown = false
            val watchdog = launch {
                while (isActive) {
                    delay(100)
                    val now = System.currentTimeMillis()
                    val f = firstAt.get()
                    val exhausted = workers.all { it.isCompleted } && !moreComing()
                    val best = if (v3 && f == 0L) soft.filter { exhausted || now >= (softReadyAt[it.ref.guid] ?: 0L) }.maxByOrNull { it.score } else null
                    if (best != null) {
                        if (accept(best) && firstAt.compareAndSet(0, System.currentTimeMillis())) {
                            report("Connecting on the best available server (slow).")
                            onFirst(best)
                        }
                    }
                    if (verified.size >= poolTarget) break
                    if (probes.get() >= MAX_PROBES) { LogUtil.i(SpeedTargets.TAG, "fill cap: $MAX_PROBES probes"); break }
                    when (HardStop.decide(if (exhausted) HARD_STOP_MS else now - start, HARD_STOP_MS, f != 0L, fallback.size, poolTried)) {
                        HardStopAction.USE_POOL -> {
                            poolTried = true
                            report("Re-checking the last good servers.")
                            workers.add(launch { poolFallback() })
                        }
                        HardStopAction.SEARCH -> if (!searchShown) {
                            searchShown = true
                            report("Searching for a verified server...")
                        }
                        HardStopAction.WAIT -> {}
                    }
                    if (f != 0L && now - f >= POOL_BUDGET_MS) { LogUtil.i(SpeedTargets.TAG, "fill cap: ${POOL_BUDGET_MS / 1000}s, kept ${verified.size}"); break }
                    if (workers.all { it.isCompleted } && !moreComing()) break
                }
                stop.set(true)
                widen.cancel()
                workers.forEach { it.cancel() }
            }
            workers.forEach { it.join() }
            widen.join()
            wide.cancel()
            knockers.forEach { it.cancel() }
            watchdog.cancel()
        }
        AutoModeHistory.flushNow()
        // 2.7: a race that found nothing (and was not cut short) tells the next one on this network to use the base timeouts.
        if (!isStopped() && probes.get() > 0) Timeouts.recordRace(AutoModeHistory.networkKey, verified.size)

        val ordered = verified.sortedByDescending { it.score }
        val all = ordered.map { it.ref } + working.filter { w -> ordered.none { it.ref.guid == w.guid } }
        LogUtil.i(AppConfig.TAG, "FastConnect: ${verified.size} verified, ${working.size} unverified, ${System.currentTimeMillis() - start} ms")
        return RaceResult(ordered, all, HashMap(delays))
    }

    companion object {
        fun needsKnock(p: ProfileItem) = !isUdpTransport(p) && !p.configType.isComplexType()

        const val RESERVE_TOP = 16
        const val RESERVE_ALL = 80
        const val RESERVE_GAP_MS = 60L
        const val RESERVE_INFLIGHT = 8
        const val STAGGER_MS = 250L
        const val RESERVE_MS = 12_000L
        // Measured on a pocket 4G modem: 32 knocks + 12 tests at once made the modem itself drop 30-50% of ALL new
        // connections, so good servers failed too. Few at a time is both kinder and faster.
        const val WORKERS = 5
        /** Once connected, filling the spare pool must not slow the user down. */
        const val WORKERS_LIVE = 2
        /**
         * A home modem under test passed 20 new connections a second and dropped everything, its own page included,
         * from 30 on. Knocks and server tests together stay below that.
         */
        const val KNOCK_GAP_MS = 160L
        const val DIALS_PER_SECOND = 8
        const val DIALS_WHEN_LIVE = 5
        const val SETTLE_MS = 10_000L
        const val FEED_POLL_MS = 40L
        const val WIDEN_EXTRA = 2
        const val WIDEN_MS = 12_000L
        const val HARD_STOP_MS = 19_000L
        /** A slow server that really moved data waits this long for a faster one; the search goes on after it is live. */
        const val SOFT_WAIT_MS = 3_000L
        const val SOFT_SOLID_KBPS = 100.0
        const val SOFT_SOLID_BYTES = 100_000L
        /** From here on any slow server that works beats an empty screen. */
        const val SOFT_ANY_MS = 12_000L

        fun softReadyAt(start: Long, now: Long, kbps: Double, bytes: Long): Long {
            val any = maxOf(now, start + SOFT_ANY_MS)
            return if (kbps >= SOFT_SOLID_KBPS && bytes >= SOFT_SOLID_BYTES) minOf(now + SOFT_WAIT_MS, any) else any
        }
        const val POOL_PER_SOURCE = 3
        const val POOL_PER_NET = 2
        const val POOL_BUDGET_MS = 90_000L
        /** The slowest reachable server measured from Iran answered in 0.5 s; [Timeouts] stretches this on a slow line. */
        const val TCP_MS = 1_700
        const val KNOCKERS = 11
        const val READY_MAX = 10
        /** On a cut line, on top of the numbers above. */
        const val CUT_KNOCKERS = 16
        const val CUT_WORKERS = 10
        const val CUT_GATES = 2
        const val CUT_READY_MAX = 60
        const val PROBE_MS = 5_000L
        /** Working servers needed up to 8.5 s on the cut of 2 Jan 2027; 5 s threw them away. */
        const val CUT_PROBE_MS = 12_000L
        const val PAGE_BYTES = 20_000L
        const val MAX_PROBES = 200

        fun isUdpTransport(p: ProfileItem): Boolean =
            p.configType == EConfigType.HYSTERIA2 || p.configType == EConfigType.HYSTERIA ||
                p.configType == EConfigType.WIREGUARD || p.alpn?.startsWith("h3") == true ||
                p.network?.lowercase() in setOf("quic", "kcp", "mkcp")

        fun net24(host: String?): String {
            val h = host.orEmpty()
            val m = Regex("^(\\d{1,3}\\.\\d{1,3}\\.\\d{1,3})\\.\\d{1,3}$").find(h)
            return m?.groupValues?.get(1) ?: h
        }

        fun random(): Double = ThreadLocalRandom.current().nextDouble()
    }
}
