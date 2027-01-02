package com.v2ray.ang.automode

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.core.CoreNativeManager
import com.v2ray.ang.automode.national.NationalEnv
import com.v2ray.ang.automode.national.NationalFeed
import com.v2ray.ang.automode.national.NationalLadder
import com.v2ray.ang.automode.national.NationalMode
import com.v2ray.ang.automode.national.NationalRunner
import com.v2ray.ang.automode.national.NetworkState
import com.v2ray.ang.automode.national.NetworkStateProbe
import com.v2ray.ang.automode.national.WhiteSni
import com.v2ray.ang.dto.RealPingEvent
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.dto.entities.SubscriptionItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.handler.AngConfigManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.service.RealPingWorkerService
import com.v2ray.ang.util.LogUtil
import com.v2ray.ang.util.Utils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.math.max
import kotlin.math.min

/**
 * One button press: fetch a few subscription sources, find the servers that actually
 * work, and leave the best ones in a dedicated group.
 *
 * The funnel is deliberately adaptive rather than fixed-width. Measured against a real
 * source list, only ~5% of TCP-reachable endpoints survive a real tunnel test, and that
 * rate swings with which sources happen to be healthy this week — so the real-ping stage
 * keeps pulling batches until it has enough survivors or spends its budget, instead of
 * testing a guessed number of candidates.
 *
 * Two findings from the same measurement are baked in:
 *  - TCP reachability is used only to drop dead endpoints, never to rank. Ranking by
 *    lowest tcping performed *worse* than random (2.1% vs 7.5% pass), because the
 *    fastest-answering hosts are CDN edges fronting dead proxies.
 *  - Which sources a run spends itself on matters far more than which configs it picks,
 *    which is why source selection is a decayed Thompson sampler.
 *
 * The stage budgets below are smaller than the desktop client's. A desktop run can spend
 * five minutes and a hundred watts; a phone run competes with the screen timeout, the
 * battery and one radio that every concurrent test has to share.
 */
class AutoModeEngine(
    private val context: Context,
    private val onProgress: (String) -> Unit = {},
    private val onEstimate: (Long) -> Unit = {},
    /** The user waits for a connection: keep trying until there is one. */
    private val keepTrying: Boolean = false,
    /** Which stage the run has reached, for the timeline on the dashboard. */
    private val onStage: (AutoModeStage) -> Unit = {},
    /**
     * Fired the moment a server is measured at or above the acceptance threshold, before
     * the run has finished. The caller connects on this rather than waiting for the full
     * ranking: a user who pressed a button wants a working tunnel, not the best possible
     * one, and the difference between the two is several minutes.
     */
    private val onFirstAcceptable: (String) -> Unit = {},
    /**
     * Fired the moment *any* server is proved to carry a real request through its tunnel,
     * long before anything has been measured.
     *
     * This exists because of what the first run costs. Everything else here is built to
     * connect the user to a server worth having, and doing that honestly means measuring
     * their line, fetching lists, importing, probing and then timing real downloads one at a
     * time — about eighty seconds on a cold install. That is the right amount of work and it
     * produces the right answer. It is also most of a minute during which somebody who just
     * pressed a button has no internet, on the exact networks where they most need some, and
     * a minute of nothing is how an install becomes an uninstall.
     *
     * So the order is inverted: connect on the first thing that demonstrably works, then keep
     * running and upgrade silently when a measured server clears the bar. Seconds to *an*
     * internet, the full eighty to a good one, and the user waits for neither.
     *
     * The provisional server is itself in the speed test, so the common case where it turns
     * out to be fine re-selects the same guid and nothing moves at all. A switch only happens
     * when the first thing that worked was genuinely not good enough — which is precisely
     * when a switch is worth its cost.
     */
    private val onFirstUsable: (String) -> Unit = {},
    /**
     * Live throughput while a measurement is in flight, in MB/s, with a flag saying whether
     * it is the user's own line or a server being tested. The dashboard shows the needle
     * moving instead of a card that sits at zero for the length of the run.
     */
    private val onSpeedSample: (Double, Boolean) -> Unit = { _, _ -> },
    /** Power-button runs: test the last server again first, and stop there when it still passes. */
    private val recheckFirst: Boolean = false,
) {

    companion object {
        /**
         * Whether a run is in flight anywhere in this process.
         *
         * 🔴 `AutoModeRunService` knows this too — it holds the engine — but it knows it in
         * a private field, and the reserve pulse does not go through that service. The
         * pulse's WorkManager job binds straight into this process, so without a flag both
         * can be live at once, and both mutate the same cached `AutoModeStore`: the run
         * holds a reference to it for minutes while a pulse writes and saves. Whichever
         * saves last wins, and a run's Beta evidence and reserve timestamp are the loser.
         *
         * They also both start throwaway cores. A pulse's pings are kilobytes, but they
         * share the radio with a speed test that the whole acceptance ratio depends on
         * having measured cleanly — see 07-decisions.md, "exactly one speed test at a
         * time".
         *
         * A run never waits for a pulse: the pulse is seconds and nobody is waiting for it,
         * so it is the one that defers.
         */
        private val runInFlight = AtomicBoolean(false)
        @Volatile private var owner: Any? = null

        /** Whether a run is happening right now, for anything that must not overlap one. */
        fun isRunInFlight(): Boolean = runInFlight.get()

        /**
         * Whether a pulse is measuring the reserve right now.
         *
         * Held by the same flag as a run, so the two are mutually exclusive rather than
         * merely polite about each other. A pulse checking `isRunInFlight` and then working
         * for several seconds is a check-then-act: a run starting a moment later would
         * reach its speed test with the pulse's cores still open, and that stage divides
         * against a single-stream baseline, so extra traffic on the radio depresses the
         * measurement and biases acceptance toward rejecting good servers.
         *
         * A run does not call this. It is the thing being protected, it is what the user is
         * waiting for, and it sets the flag unconditionally — a pulse that is already
         * running finishes in seconds and writes only liveness, which the run is about to
         * overwrite anyway.
         */
        fun tryClaimForPulse(): Boolean = runInFlight.compareAndSet(false, true)

        /** Releases what [tryClaimForPulse] took. */
        fun releasePulseClaim() {
            runInFlight.set(false)
        }

        /** Group holding the surviving best servers. Fixed id so runs find it again. */
        const val TOP_GROUP_ID = "automode-top"

        const val TOP_GROUP_REMARKS = "⚡ Auto Mode"

        /**
         * Prefix for a run's scratch groups. One group per source, so a server's
         * subscriptionId says exactly which link produced it — attribution with no
         * guesswork. All of them are deleted once the run picks its winners.
         */
        private const val POOL_GROUP_PREFIX = "automode-pool-"

        /** Configs imported per run. Kept modest so the profile store stays small. */
        private const val MAX_POOL_SIZE = 900

        /** Cap on the cheap liveness stage. */
        private const val MAX_TCPING = 800

        /** Real-ping batch size. */
        private const val REAL_PING_BATCH = 100

        /** Upper bound on real-ping tests when survivors are scarce. */
        private const val MAX_REAL_PING = 400

        /**
         * Rounds of real-ping per run. Bounded so a run with poor sources still finishes
         * in a predictable time rather than grinding through the whole live pool.
         */
        private const val MAX_REAL_PING_ROUNDS = 4

        /**
         * New servers taken into the speed-test stage, on top of the champions. Each one
         * costs a core start plus a real download, so this is the most expensive stage
         * per server by a wide margin.
         */
        private const val MAX_SPEED_TEST = 10

        /** Existing top-list servers re-tested each run so they can defend a slot. */
        private const val MAX_CHAMPIONS_RETESTED = 8

        /** Beyond this a server is unusable however fast it downloads. */
        private const val USE_FAST_RACE = true
        private const val MAX_ACCEPTABLE_DELAY = 2500L

        /**
         * The liveness ceiling for this run.
         *
         * Iran mode probes a host inside Iran rather than Google, over a route into the
         * country rather than out of it, and both of those are slower and more variable
         * than the path this constant was chosen for. Applying 2500 ms there rejected
         * ordinary Iranian servers before they were ever speed tested, which is how a mode
         * with working servers available reported that it had found none.
         */
        private fun maxDelay(iranMode: Boolean): Long =
            LineLatency.scale(if (iranMode) IranMode.MAX_DELAY_MILLIS else MAX_ACCEPTABLE_DELAY)

        /** Rough seconds one speed test costs, for the countdown. */
        private const val SPEED_TEST_SECONDS = 8.0

        /** The last server's chance to prove itself; the full race, with every other known server, starts the moment it fails. */
        private const val RECHECK_MS = 7_000L
        private const val SOURCES_WAIT_MS = 6_000L

        private const val FETCH_CONCURRENCY = 6
        private const val FETCH_TIMEOUT_MS = 4_000L
        /** The two bundles every run adds itself; more than these means the catalog was merged before. */
        private const val BUILT_IN_SOURCES = 2
        private const val BLOCKLIST_TIMEOUT_MS = 6_000L
        /** Servers taken from a list that is not fresh: enough to find one, few enough not to hold back the new list. */
        private const val OLD_LEAD_MAX = 24
        private const val SOURCES_AFTER_MS = 5_000L
        private const val LINE_CHECK_AFTER_MS = 1_000L
        /** From the tap: a cut with no way out is said by then. */
        private const val VERDICT_MS = 9_000L
        private const val CUT_SAVED_MAX = 60
        private const val RETRY_FIRST_MS = 5_000L
        private const val RETRY_MAX_MS = 60_000L
        private const val LINE_ASK_MS = 3_000L
        /** Own servers get the line to themselves for this long before the published list joins. */
        private const val OWN_FIRST_MS = 2_500L
        /** A stage that takes longer ends the attempt, as long as nothing is connected. */
        private const val STAGE_MS = 90_000L
        private const val ROUTE_MS = 25_000L
        private const val OWN_AGAIN_S = 4
        private const val RETRY_FOR_MS = 3 * 3_600_000L
        const val NO_INTERNET = "This phone has no internet right now: not even Iranian sites answer. Waiting for it; leave this on."
        const val NO_ANSWER = "No server answered in time. Tap to try again."
        const val NO_WAY_OUT = "No way out right now: this line reaches nothing outside Iran. Still trying; leave this on."
        /** The hunt for a public proxy floods a weak line, so the race gets this long to make it unnecessary. */
        private const val HUNT_WAIT_MS = 10_000L
    }

    private val stopped = AtomicBoolean(false)

    /** One import at a time: they all write the profile store. */
    private val importLock = kotlinx.coroutines.sync.Mutex()

    /**
     * Wall clock spent in each stage, in the order they ran.
     *
     * Every latency judgement about this pipeline has so far come from [estimateSeconds],
     * which exists to drive a countdown and was never evidence. This is a clock, and it is
     * reported at the end of a run so a screenshot from a censored network says *where* the
     * time went instead of only that it was slow.
     */
    private val stageMillis = linkedMapOf<AutoModeStage, Long>()
    private var currentStage: AutoModeStage? = null
    private var currentStageNanos = 0L

    /** Starts [stage], booking the wall clock the previous one spent. */
    private fun beginStage(stage: AutoModeStage) {
        closeStage()
        currentStage = stage
        currentStageNanos = System.nanoTime()
        stageSince = currentStageNanos
        if (!quiet) showStage(stage)
    }

    private fun showStage(stage: AutoModeStage) { if (!isStopped()) onStage(stage) }

    private fun closeStage() {
        val stage = currentStage ?: return
        val millis = (System.nanoTime() - currentStageNanos) / 1_000_000
        stageMillis[stage] = (stageMillis[stage] ?: 0L) + millis
        currentStage = null
    }

    /** One line naming where the run's wall clock actually went. */
    fun timingLine(): String = stageMillis.entries.joinToString(" · ") { (stage, millis) ->
        "${stage.label} ${String.format(java.util.Locale.US, "%.1f", millis / 1000.0)}s"
    }

    /**
     * Pool guid to the guid it was published under, so the final ranking rewrites the
     * early winner's entry instead of replacing it with a copy and deleting the original
     * out from under a live tunnel.
     */
    private val publishedGuids = mutableMapOf<String, String>()

    /**
     * Whether this run has already handed out an unmeasured server to connect on. Once per
     * run: the point is to end the wait, and after that every further change of server should
     * have a measurement behind it.
     */
    @Volatile private var provisionalPublished = false

    fun stop() {
        stopped.set(true)
    }

    private fun isStopped(): Boolean = stopped.get()

    /**
     * Entry point. The race starts at once; [watchLine] looks at the line next to it and, on a cut, widens the race
     * and feeds it the servers kept for one. While the cut leaves no way out the run stays up and tries again.
     */
    suspend fun run(): AutoModeRunResult {
        runCatching { AutoModeHistory.refreshNetworkKey(context) }
        NationalFeed.refreshAsync(context)
        val giveUp = System.currentTimeMillis() + RETRY_FOR_MS
        var wait = RETRY_FIRST_MS
        val network = { RunPolicy.networkKey(context) }
        while (true) {
            var result = AutoModeRunResult(success = false, message = NO_INTERNET)
            if (network() == null) {
                lineCut = true
                noInternet = true
            } else {
                stageSince = System.nanoTime()
                val (end, value) = RunPolicy.attempt(::isLive, ::isStopped, network, ::stageOverdue) { runOnce() }
                LogUtil.i(AppConfig.TAG, "AutoMode: attempt ended: $end, connected=${isLive()}")
                if (end != RunPolicy.End.DONE) release()
                result = value ?: AutoModeRunResult(success = wentLive, topCount = if (wentLive) 1 else 0, message = if (wentLive) "Connected." else NO_ANSWER)
                if (result.success || wentLive || isStopped()) return result
                if (end == RunPolicy.End.NETWORK) { nextAttempt(); wait = RETRY_FIRST_MS; continue }
            }
            // A run nobody waits for (the schedule) tries once.
            if (!keepTrying || isStopped() || System.currentTimeMillis() > giveUp) return result
            val offline = noInternet
            report(if (offline) NO_INTERNET else if (lineCut) NO_WAY_OUT else NO_ANSWER)
            onEstimate(0)
            showStage(if (offline) AutoModeStage.NO_INTERNET else if (lineCut) AutoModeStage.NO_ROUTE else AutoModeStage.NO_ANSWER)
            // Without any internet no server can answer: only the line is asked, and no server until it is back.
            val own = ownServers()
            RunPolicy.waitForLine(
                // Also offline the servers get a try every minute: the look at the line may be wrong.
                if (offline) RETRY_MAX_MS else wait, LINE_ASK_MS, ::isStopped, network,
                changed = { ownServers() != own }, onSecond = { left -> if (!offline) onEstimate(left) },
            ) {
                withContext(Dispatchers.IO) {
                    if (offline) NetworkStateProbe.detect(context).state.also { NationalEnv.saveState(it) } != NetworkState.TOTAL
                    else lineCut && NetworkStateProbe.plainOpens(context)
                }
            }
            onEstimate(0)
            if (isStopped()) return result
            wait = if (offline) RETRY_FIRST_MS else (wait * 2).coerceAtMost(RETRY_MAX_MS)
            nextAttempt()
        }
    }

    /** The user's own servers as they are now: a new or edited one changes this. */
    private fun ownServers(): Map<String, ProfileItem> = manualConfigs().associate { it.guid to it.profile }

    @Volatile private var stageSince = System.nanoTime()
    private fun stageOverdue(): Boolean = (System.nanoTime() - stageSince) / 1_000_000 > STAGE_MS

    private fun nextAttempt() {
        lineCut = false
        noInternet = false
        quiet = false
        viaTunnel = null
        cutOff = kotlinx.coroutines.CompletableDeferred()
    }

    /** Set once a server went live in this run; nothing may restart the search after that. */
    @Volatile private var wentLive = false
    private fun isLive(): Boolean = wentLive

    /** Not even Iranian sites answer: the phone itself is offline (no data, blocked SIM). */
    @Volatile private var noInternet = false
    /** Marks the attempt that owns the shared state; one that was left behind must not clean up after its successor. */
    @Volatile private var ticket = Any()

    private fun release() {
        if (owner !== ticket) return
        owner = null
        runInFlight.set(false)
        CoreNativeManager.limitDials(0)
    }

    /** One run; a cut line that gave no server ends it early, instead of after every download has timed out. */
    private suspend fun runOnce(): AutoModeRunResult = kotlinx.coroutines.coroutineScope {
        val job = async { runNormal() }
        val cut = launch { cutOff.await(); job.cancel() }
        try {
            job.await()
        } catch (e: CancellationException) {
            if (!cutOff.isCompleted) throw e
            viaTunnel ?: AutoModeRunResult(success = false, message = if (noInternet) NO_INTERNET else NO_WAY_OUT)
        } finally {
            cut.cancel()
        }
    }

    /** Set by [watchLine]: ordinary foreign sites are gone. */
    @Volatile private var lineCut = false
    /** The verdict is on the screen: progress lines of a search that goes nowhere must not replace it. */
    @Volatile private var quiet = false
    @Volatile private var viaTunnel: AutoModeRunResult? = null
    private var cutOff = kotlinx.coroutines.CompletableDeferred<Unit>()

    /**
     * Is this a cut (national internet)? Asked only when the race has nothing after [LINE_CHECK_AFTER_MS], or at once
     * when the last look said so, and believed only when two looks agree: a bad minute looks the same.
     */
    private suspend fun watchLine(
        fc: FastConnect, store: AutoModeStore, plan: FastPlan, feed: CandidateFeed<ServerRef>,
        race: Deferred<*>, connected: AtomicBoolean, offered: kotlinx.coroutines.CompletableDeferred<Unit>,
    ) {
        val start = System.currentTimeMillis()
        fun done() = connected.get() || isStopped()
        suspend fun waitUntil(at: Long) { while (!done() && System.currentTimeMillis() < at) kotlinx.coroutines.delay(50) }
        fun look() = NetworkStateProbe.detect(context).state.also { NationalEnv.saveState(it) }

        val before = NationalEnv.freshState()
        if (before?.cut != true && !NationalMode.isEnabled(context)) waitUntil(start + LINE_CHECK_AFTER_MS)
        if (isStopped()) return
        if (NetworkStateProbe.plainOpens(context)) {
            fc.cut = false
            if (before?.cut == true) NationalEnv.saveState(NetworkState.FILTERED)
            return
        }
        if (isStopped()) return
        val state = look()
        if (!state.cut) { fc.cut = false; return } // the saved state was old: judge servers by the ordinary rules
        if (isStopped()) return
        lineCut = true
        LogUtil.i(AppConfig.TAG, "AutoMode: line is cut: $state")
        if (connected.get()) { endOnLive(fc); return }
        if (state == NetworkState.TOTAL) {
            noInternet = true
            report(NO_INTERNET)
            showStage(AutoModeStage.NO_INTERNET)
            quiet = true
            cutOff.complete(Unit)
            return
        }
        fc.cut = true
        fc.cutSeen = true
        report("Nothing outside Iran answers. Trying the servers kept for this.")
        coroutineScope {
            val offers = launch(Dispatchers.IO) {
                try { offerKept(store, plan, feed) } finally { offered.complete(Unit) }
                feed.close()
            }
            val verdict = launch {
                waitUntil(start + VERDICT_MS)
                if (!done()) { report(NO_WAY_OUT); showStage(AutoModeStage.NO_ROUTE); quiet = true }
            }
            val tunnel = launch(Dispatchers.IO) {
                val win = try { NationalRunner.tunnel(context, state, ::report) } catch (e: CancellationException) { throw e } catch (e: Exception) {
                    LogUtil.i(AppConfig.TAG, "AutoMode: national tunnel stage failed: ${e.message}")
                    null
                } ?: return@launch
                if (connected.compareAndSet(false, true)) { quiet = false; wentLive = true } else return@launch
                viaTunnel = publishNational(win)
                if (viaTunnel?.success == true) fc.liveAt = System.currentTimeMillis() // ends the race like any other win
            }
            val ender = launch { endOnLive(fc) }
            offers.join()
            race.join()
            tunnel.join()
            verdict.cancel()
            if (fc.liveAt == 0L) ender.cancel()
        }
        if (!connected.get() || viaTunnel != null) cutOff.complete(Unit)
    }

    /** Connected on a cut line: the thin line belongs to the user now, so the rest of the race and every download stop. */
    private suspend fun endOnLive(fc: FastConnect) {
        while (!isStopped() && (fc.liveAt == 0L || fc.settling())) kotlinx.coroutines.delay(50)
        if (isStopped()) viaTunnel = AutoModeRunResult(success = false, message = "Auto Mode stopped.")
        else if (viaTunnel == null) viaTunnel = AutoModeRunResult(success = true, topCount = 1, message = "Connected. The line is cut, so the search stops here.")
        LogUtil.i(AppConfig.TAG, "AutoMode: connected on a cut line, ending the run")
        cutOff.complete(Unit)
    }

    /** What may still work on a cut line, best first: servers that passed in an earlier cut, the national list, every saved one, and clean-address variants. */
    private suspend fun offerKept(store: AutoModeStore, plan: FastPlan, feed: CandidateFeed<ServerRef>) {
        val now = System.currentTimeMillis()
        val net = NationalEnv.networkId(context)
        val data = NationalEnv.store.data()
        val poolId = "${POOL_GROUP_PREFIX}cut"
        ensureGroup(poolId, "pool cut")
        fun offer(profiles: List<ProfileItem>) {
            val refs = profiles.map { p ->
                val g = Utils.getUuid()
                MmkvManager.encodeServerConfig(g, p.copy(subscriptionId = poolId))
                ServerRef(g, p)
            }
            plan.addSource("cut", refs)
            feed.offer(refs, first = true)
        }
        offer(NationalLadder.archiveCandidates(data.entries, data.profiles, now, NationalEnv.carrier(context), net).map { it.profile })
        // The user's own and last-good servers were tried before the cut was known, with limits too short for it.
        val own = runCatching { manualConfigs() + LastGoodPool.refs() }.getOrDefault(emptyList()).distinctBy { it.guid }
        feed.offer(own, first = true)
        val offered = own.mapTo(HashSet()) { it.guid }
        val saved = NationalRunner.loadPool()
        leadFeed(NationalFeed.load(context), "national", store, plan, feed, urgent = true)
        feed.offer(saved.filter { it.first !in offered }.sortedBy { WhiteSni.cutRank(it.second) }.take(CUT_SAVED_MAX).map { ServerRef(it.first, it.second) }, first = true)
        offer(NationalRunner.whiteSni(NationalFeed.split(NationalFeed.load(context)).second + saved.map { it.second }, net, now, data).map { it.profile })
    }

    private fun publishNational(win: NationalRunner.Win): AutoModeRunResult {
        val seconds = max(1L, win.outcome.ms) / 1000.0
        val mbps = win.outcome.downBytes / 1_000_000.0 / seconds
        val guid = publishWinners(
            listOf(
                AutoModeMeasurement(
                    guid = Utils.getUuid(),
                    profile = win.profile,
                    speedMbps = mbps,
                    delayMillis = win.outcome.ms,
                    carriedRequest = true,
                ),
            ),
            replaceGroup = false,
        ).firstOrNull()
        val result = AutoModeRunResult()
        if (guid == null) {
            result.message = "National mode: a working config was found but could not be published."
            report(result.message)
            return result
        }
        result.success = true
        result.topCount = 1
        result.candidates = 1
        result.acceptedMbps = mbps
        result.message = "National mode: connected via ${win.stage.name.lowercase()} (${win.label.take(40)})."
        report(result.message)
        onFirstUsable(guid)
        return result
    }

    private suspend fun runNormal(): AutoModeRunResult = withContext(Dispatchers.IO) {
        val result = AutoModeRunResult()

        /**
         * The line measurement, when it could not be answered from cache. Held rather than
         * awaited so it can run under the liveness stage; cancelled in the finally, because
         * a run that bailed out early has nothing left to compare against and the probe
         * would otherwise hold a socket for six more seconds.
         */
        var pendingBaseline: Deferred<Double>? = null
        var producer: Deferred<Unit>? = null
        var leadJob: kotlinx.coroutines.Job? = null
        var raceJob: Deferred<Result<FastConnect.RaceResult>>? = null
        var lineJob: kotlinx.coroutines.Job? = null
        var newOwnJob: kotlinx.coroutines.Job? = null
        var reserveJob: Deferred<FastConnect.Verified?>? = null
        var recheckJob: Deferred<FastConnect.Verified?>? = null
        var catalog: Deferred<String?>? = null
        var sources: List<AutoModeSource> = emptyList()
        var fetched: Map<String, FetchResult> = emptyMap()
        var poolBySource: Map<String, List<ServerRef>> = emptyMap()
        val realPingTested = mutableSetOf<String>()
        var workingIds: Set<String> = emptySet()
        var winnerIds: Set<String> = emptySet()
        var bestSpeedBySource: Map<String, Double> = emptyMap()
        var proxy: AutoModeProxy? = null
        var baselineMbps = AutoModeBaseline.UNKNOWN
        var acceptThreshold = 0.0

        /**
         * Whether one byte of list data came off the network this run. Read at the end to
         * tell "these sources are dead" from "this connection reached nothing", which look
         * identical from a single source's point of view and mean opposite things.
         */
        var reachedNetwork = false

        val mine = Any()
        ticket = mine
        owner = mine
        runInFlight.set(true)
        try {
            CoreNativeManager.limitDials(FastConnect.DIALS_PER_SECOND)
            val store = AutoModeSourceManager.latest()
            // Ahead of the run bookkeeping: a recheck refreshes no source, so it must not make the reserve look current.
            if (recheckFirst) {
                // First in the dial queue, with the full race right behind it: the last server may have died since.
                recheckJob = async(Dispatchers.IO) { recheck(store.iranMode) }
                if (isStopped()) return@withContext cancelled(result)
            }
            store.runCount++
            store.lastRunMillis = System.currentTimeMillis()

            // ---- what is this connection capable of --------------------------------
            // Everything after this is a ratio against this number, including the point at
            // which the run stops looking and connects — but nothing needs it until the
            // speed test, which is the last stage of all.
            //
            // So a cached baseline is taken here and a stale one is deferred rather than
            // waited on. Where it gets taken matters: the probe is a full-throttle download
            // and must not share the radio with the source fetches, which would measure the
            // line as slower than it is and quietly lower the bar every server is judged
            // against. The liveness stage is the safe window — thousands of short
            // connections that move almost no bytes — so that is where it goes.
            beginStage(AutoModeStage.MEASURING)
            val cachedBaseline = AutoModeBaseline.cached(context)
            if (cachedBaseline != null) {
                baselineMbps = cachedBaseline
                report("Your connection: ${AutoModeBaseline.format(baselineMbps)}.")
            } else {
                report("Measuring your connection alongside the first tests…")
            }

            if (isStopped()) return@withContext cancelled(result)

            val pinned = try { LastGoodPool.refs() } catch (_: Throwable) { emptyList() }
            // The user's own configs (no subscription): first verify wave, next to LastGoodPool.
            val manualRefs = try { manualConfigs() } catch (_: Throwable) { emptyList() }
            val fc = FastConnect(context, store.iranMode, { maxDelay(store.iranMode) }, ::report, ::isStopped)
            val connected = AtomicBoolean(false)
            fun goLive(ref: ServerRef, delays: Map<String, Long>) {
                if (!isStopped() && connected.compareAndSet(false, true)) {
                    quiet = false
                    wentLive = true
                    fc.liveAt = System.currentTimeMillis()
                    CoreNativeManager.limitDials(FastConnect.DIALS_WHEN_LIVE)
                    RemoteFeed.noteOk(RemoteFeed.keyOf(ref.profile))
                    publishProvisional(listOf(ref), delays, store.iranMode)
                }
            }
            recheckJob?.let { j -> launch { j.await()?.let { goLive(it.ref, mapOf(it.ref.guid to it.delayMs)) } } }
            var lineKBps = 0L
            var lineSummary = ""
            val gateMutex = kotlinx.coroutines.sync.Mutex()
            val speedGate: suspend (FastConnect.Verified) -> Boolean = gate@{ v -> gateMutex.withLock {
                if (lineKBps <= 0L) {
                    lineKBps = withContext(Dispatchers.IO) { LineBaseline.get(AutoModeHistory.networkKey) }
                }
                val need = FastSettings.thresholdKBps(lineKBps)
                val kbps = withContext(Dispatchers.IO) { measureConfigKBps(v.ref) }
                if (kbps > 0) SpeedStore.put(v.ref.guid, kbps)
                lineSummary = LineBaseline.summary(lineKBps, kbps.toLong())
                val good = kbps >= need
                report("$lineSummary, need $need KB/s: ${if (good) "kept" else "too slow"}.")
                good
            } }
            // Phase A: configs that worked before race from the first second, before any route check or download.
            // Golden basket first (best history), still through the go-live gate.
            val goldenRefs = runCatching { com.v2ray.ang.automode.golden.GoldenBook.stageCandidates() }.getOrDefault(emptyList())
            val reserveRefs = FirstWave.order(
                manualRefs + goldenRefs, pinned,
                AutoModeReserve.servers().mapNotNull { g -> MmkvManager.decodeServerConfig(g)?.let { ServerRef(g, it) } },
            ) { it.guid }
            val manualGuids = manualRefs.map { it.guid }.toSet()
            reserveJob = async(Dispatchers.IO) {
                try {
                    fc.reserveRace(reserveRefs, manualGuids)?.also { goLive(it.ref, mapOf(it.ref.guid to it.delayMs)) }
                } catch (e: CancellationException) { throw e } catch (_: Throwable) { null }
            }

            // A server the user adds or edits while this runs joins at once.
            newOwnJob = launch(Dispatchers.IO) {
                var known = manualRefs.associate { it.guid to it.profile }
                var again: kotlinx.coroutines.Job? = reserveJob
                var sinceAgain = 0
                var wait = OWN_AGAIN_S
                while (!connected.get() && !isStopped()) {
                    kotlinx.coroutines.delay(1_000)
                    val now = ownServers()
                    val fresh = now.filter { (g, p) -> known[g] != p }.map { ServerRef(it.key, it.value) }
                    known = now
                    // His own servers get another chance while the search goes on: one may have come back.
                    if (again?.isActive != true && ++sinceAgain >= wait && now.isNotEmpty()) {
                        sinceAgain = 0
                        wait = minOf(wait * 2, 16)
                        again = launch {
                            fc.reserveRace(now.map { ServerRef(it.key, it.value) }, now.keys)?.let { goLive(it.ref, mapOf(it.ref.guid to it.delayMs)) }
                        }
                    }
                    if (fresh.isNotEmpty()) launch {
                        fc.reserveRace(fresh, fresh.map { it.guid }.toSet())?.let { goLive(it.ref, mapOf(it.ref.guid to it.delayMs)) }
                    }
                }
            }

            // Phase B, also from the first second: the published list needs no route check and no catalog, so the
            // race starts on it now and the sources below join the same feed when they arrive.
            val feed = CandidateFeed<ServerRef>()
            raceFeed = feed
            leadSpent = false
            val fastPlan = FastPlan(emptyMap(), store.sources.toList())
            val feedLed = AtomicBoolean(false)
            // The feed may close only after [watchLine] had its say: on a cut line its servers are the only ones.
            val offered = kotlinx.coroutines.CompletableDeferred<Unit>()
            if (!USE_FAST_RACE) offered.complete(Unit)
            if (USE_FAST_RACE) {
                fastPlan.pin(pinned)
                fastPlan.pin(manualRefs)
                // Detached like the producer: a blocked socket read must not hold the run open.
                leadJob = kotlinx.coroutines.CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).launch {
                    // The user's own servers and the last good ones first: the list joins when they had their start.
                    if (reserveRefs.isNotEmpty()) kotlinx.coroutines.withTimeoutOrNull(OWN_FIRST_MS) {
                        while (!connected.get() && !isStopped() && reserveJob?.isCompleted != true) kotlinx.coroutines.delay(50)
                    }
                    try { leadWithPublished(store, fastPlan, feed, feedLed) { while (fc.settling() && !isStopped()) kotlinx.coroutines.delay(200) } } finally { leadSpent = true }
                }
                // A Result: a failure belongs to the await below, not to the whole scope.
                raceJob = async(Dispatchers.IO) {
                    runCatching { fc.race(
                        emptyList(), fastPlan::priority, fastPlan::sourceOf,
                        { r, ok -> fastPlan.learn(r, ok) },
                        { v -> goLive(v.ref, mapOf(v.ref.guid to v.delayMs)) },
                        feed = feed,
                        speedGate = speedGate,
                        // Never an unverified go-live: only a fresh last-good config that proves
                        // itself again (>=256 KB through a throwaway core) may connect at the hard stop.
                        fallback = pinned,
                        strict = { v -> withContext(Dispatchers.IO) { measureConfigKBps(v.ref) } > 0.0 },
                    ) }
                }
                lineJob = launch(Dispatchers.IO) {
                    try { watchLine(fc, store, fastPlan, feed, raceJob!!, connected, offered) } finally { offered.complete(Unit) }
                }
            }

            // The published list gets the line to itself first: the other sources are megabytes of variety.
            kotlinx.coroutines.withTimeoutOrNull(SOURCES_AFTER_MS) { while (!connected.get() && !isStopped()) kotlinx.coroutines.delay(50) }
            while (fc.settling() && !isStopped()) kotlinx.coroutines.delay(200)

            // ---- find a way out, if the direct one is blocked ----------------------
            beginStage(AutoModeStage.ROUTING)
            proxy = resolveRoute(store) { connected.get() }

            // ---- top up the source list from the catalog ---------------------------
            beginStage(AutoModeStage.FETCHING)
            refreshHints(proxy)
            if (store.sources.size > BUILT_IN_SOURCES) {
                // This phone already knows sources: refresh the catalog after the race (it is 400 KB), merge it afterwards.
                val via = proxy
                catalog = kotlinx.coroutines.CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).async {
                    awaitConnected()
                    fetchCatalog(store, via)
                }
            } else {
                reachedNetwork = mergeCatalog(store, fetchCatalog(store, proxy))
            }

            // Asked before the list is checked for anything enabled, because "nothing is
            // enabled" is a state the selector knows how to come back from and an early
            // return here would have made its recovery path unreachable.
            sources = AutoModeSourceManager.selectSources()
            if (sources.isEmpty()) {
                leadJob?.join()
                offered.await()
                feed.close()
                raceJob?.await()
                if (reserveJob?.await() != null || connected.get()) {
                    result.success = true
                    result.topCount = 1
                    result.message = "Connected on a server that worked before."
                    return@withContext result
                }
                result.message = "No usable subscription sources could be reached."
                report(result.message)
                return@withContext result
            }
            result.sourcesUsed = sources.size
            report("Auto Mode: run #${store.runCount}, trying ${sources.size} of ${store.sources.size} sources.")

            // ---- fetch -------------------------------------------------------------
            var candidates: List<ServerRef> = emptyList()
            val fetchedLive = java.util.concurrent.ConcurrentHashMap<String, FetchResult>()
            val poolLive = java.util.concurrent.ConcurrentHashMap<String, List<ServerRef>>()
            if (USE_FAST_RACE) {
                // Streaming: every source is fetched at once (4 s each) and its configs are
                // scored and handed to the probe workers the moment it answers.
                beginStage(AutoModeStage.IMPORTING)
                val srcSnapshot = sources
                val proxySnapshot = proxy
                // Detached from the run: a fetch blocked in a socket read cannot be cancelled
                // at once, and a child would hold the run open until it returned (minutes on
                // a filtered line), leaving the screen spinning after the result was final.
                producer = kotlinx.coroutines.CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).async {
                    try {
                        streamSources(srcSnapshot, proxySnapshot, store, fastPlan, feed, feedLed, fetchedLive, poolLive)
                        leadJob?.join()
                        offered.await()
                    } finally {
                        feed.close()
                    }
                }
            } else {
                // ---- fetch -------------------------------------------------------------
                fetched = fetchSources(sources, proxy)
                result.fetched = fetched.count { !it.value.failed }
                if (result.fetched > 0) {
                    reachedNetwork = true
                }
                if (result.fetched == 0 && pinned.isEmpty()) {
                    result.message = "No source could be downloaded. Check the connection."
                    report(result.message)
                    return@withContext result
                }
                report("Downloaded ${result.fetched} of ${sources.size} sources.")

                if (isStopped()) return@withContext cancelled(result)

                // ---- import candidates -------------------------------------------------
                beginStage(AutoModeStage.IMPORTING)
                poolBySource = importCandidates(sources, fetched)

                // The downloaded bodies are megabytes each and nothing after this point reads
                // them — only the hash and the failure flag.
                fetched = fetched.mapValues { it.value.copy(text = "") }

                candidates = poolBySource.values.flatten()
                val beforeFilter = candidates.size
                candidates = applyFilters(candidates, store)
                if (pinned.isNotEmpty()) {
                    val pg = pinned.map { it.guid }.toSet()
                    candidates = pinned + candidates.filter { it.guid !in pg }
                }
                result.candidates = candidates.size

                report(
                    if (candidates.size == beforeFilter) "Imported ${candidates.size} candidate servers."
                    else "Imported $beforeFilter candidates, ${candidates.size} match the filter."
                )
                if (candidates.isEmpty()) {
                    result.message =
                        if (store.iranMode) "No server in these sources is both Iranian and safe enough to use."
                        else "Sources downloaded but contained no usable server."
                    report(result.message)
                    return@withContext result
                }

                if (isStopped()) return@withContext cancelled(result)

            }

            // ---- liveness (drop dead endpoints; never used for ranking) -------------
            // First projection, from the work now known to be ahead. The later stages
            // replace it with figures measured from this device and this network.
            estimateSeconds(
                (min(candidates.size, MAX_TCPING) / 40.0)
                    + (REAL_PING_BATCH * MAX_REAL_PING_ROUNDS / 12.0)
                    + (MAX_SPEED_TEST * SPEED_TEST_SECONDS)
            )

            beginStage(AutoModeStage.PROBING)
            // Launched here rather than awaited here: the liveness stage is the one window
            // in the run where a download does not distort anything. See the note above.
            if (cachedBaseline == null) {
                pendingBaseline = async(Dispatchers.IO) {
                    awaitConnected()
                    AutoModeBaseline.measure(
                        context,
                        onProgress = ::report,
                        onSample = { mbps -> onSpeedSample(mbps, true) },
                    )
                }
            }

            val target = max(store.topCount * 2, 12)
            val working: List<ServerRef>
            if (USE_FAST_RACE) {
                beginStage(AutoModeStage.TUNNELING)
                val rr = raceJob!!.await().getOrThrow()
                reserveJob?.cancel()
                recheckJob?.cancel()
                producer?.cancel()
                fastPlan.finish()
                if (rr.working.isNotEmpty()) com.v2ray.ang.automode.golden.GoldenBook.piggyback(context, store.iranMode)
                fetched = fetchedLive.toMap()
                poolBySource = poolLive.toMap()
                // Sources the race ended before they answered are neither good nor bad evidence.
                sources = sources.filter { fetched.containsKey(it.url) }
                result.fetched = fetched.count { !it.value.failed }
                if (result.fetched > 0) reachedNetwork = true
                result.candidates = poolBySource.values.sumOf { it.size }
                result.tcpAlive = rr.working.size
                working = rr.working
                if (working.isEmpty()) {
                    // A saved server went live beside the race: nothing else answered, but the user is connected.
                    if (connected.get()) {
                        result.success = true
                        result.topCount = 1
                        result.message = "Connected."
                        return@withContext result
                    }
                    result.message = if (result.fetched == 0 && pinned.isEmpty()) {
                        "No source could be downloaded. Check the connection."
                    } else "No endpoint answered."
                    report(result.message)
                    return@withContext result
                }
            } else {
                val live = tcpingStage(candidates, store.iranMode)
                result.tcpAlive = live.size
                report("${live.size} of ${min(candidates.size, MAX_TCPING)} endpoints answered.")
                if (live.isEmpty()) {
                    result.message = "No endpoint answered."
                    report(result.message)
                    return@withContext result
                }

                if (isStopped()) return@withContext cancelled(result)

                // ---- real ping: the stage that actually proves a proxy works ------------
                beginStage(AutoModeStage.TUNNELING)
                val w0 = realPingStage(live, target, realPingTested, store.iranMode)
                working = w0
            }
            workingIds = working.map { it.guid }.toSet()
            result.realPingOk = working.size
            report("${working.size} servers completed a real request through the tunnel.")

            // Champions from the previous run are re-tested rather than grandfathered,
            // so a server that has since died loses its slot on its own.
            val champions = loadGroup(TOP_GROUP_ID)
            val speedInput = mergeForSpeedTest(working, champions, store.iranMode)

            if (speedInput.isEmpty()) {
                result.message =
                    "Nothing survived the tunnel test this run. Try again — different sources are sampled each time."
                report(result.message)
                return@withContext result
            }

            if (isStopped()) return@withContext cancelled(result)

            // ---- speed test --------------------------------------------------------
            // The last possible moment the baseline can be needed, and by now it has had
            // the whole liveness and tunnel stages to finish in.
            beginStage(AutoModeStage.MEASURING_SERVERS)
            pendingBaseline?.let { baselineMbps = it.await() }
            result.baselineMbps = baselineMbps
            acceptThreshold = AutoModeBaseline.acceptThreshold(baselineMbps, store)

            val measurements = speedTestStage(speedInput, acceptThreshold, store.iranMode)
            result.speedTested = measurements.size
            result.acceptedMbps =
                measurements.firstOrNull { isAcceptable(it, acceptThreshold, store.iranMode) }?.speedMbps ?: 0.0

            // ---- keep the best -----------------------------------------------------
            val winners = selectWinners(measurements, store)
            winnerIds = winners.map { it.guid }.toSet()
            result.topCount = winners.size

            bestSpeedBySource = bestSpeedPerSource(poolBySource, measurements)

            publishWinners(winners)
            AutoModeSourceManager.adaptSourceCount(store, working.size, target)

            result.success = winners.isNotEmpty()
            result.message = when {
                // Said before anything else, because when the clock is out this is not one
                // problem among several, it is the whole explanation. VMess and VLESS
                // authenticate with a timestamp and every server refuses a handshake outside
                // its window, so the run reports hundreds of dead servers and the user has no
                // way to see that none of them were dead.
                winners.isEmpty() && ClockSkew.isSkewed() ->
                    "Nothing connected, and your phone's clock is off by " +
                        "${skewDescription()}. Servers refuse connections when the time is " +
                        "wrong. Turn on automatic date and time, then run this again."

                // Says which of the two things went wrong, because they need opposite
                // fixes: nothing Iranian in the lists means adding a source that carries
                // Iranian servers, and no working Iranian server means trying again later.
                winners.isEmpty() && store.iranMode ->
                    "Iran mode kept nothing: none of the servers tested came out inside Iran. " +
                        "Public lists rarely carry Iranian exits — add a subscription that does, " +
                        "or an Iranian server of your own, under Edit links."

                winners.isEmpty() -> "Auto Mode found no server fast enough to keep."

                store.iranMode ->
                    "${winners.size} Iranian ${if (winners.size == 1) "server" else "servers"} ready — " +
                        "best ${formatSpeed(winners.first().speedMbps)}. Iranian sites now go through the tunnel."

                // Naming the line speed the servers were measured against is the
                // difference between "5.7 MB/s, is that good?" and an answer.
                baselineMbps > AutoModeBaseline.UNKNOWN ->
                    "${winners.size} servers ready — best ${formatSpeed(winners.first().speedMbps)} " +
                        "of your ${AutoModeBaseline.format(baselineMbps)}."

                else -> "Auto Mode done: ${winners.size} servers kept in \"$TOP_GROUP_REMARKS\"."
            }
            report(result.message)
            return@withContext result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LogUtil.e(AppConfig.TAG, "AutoMode: run failed", e)
            result.message = "Auto Mode failed: ${e.message ?: e.javaClass.simpleName}"
            report(result.message)
            return@withContext result
        } finally {
            // Cleared first, and outside every other cleanup, because everything below can
            // throw and a flag left set would silence the reserve pulse for the lifetime of
            // the process.
            val current = owner === mine
            if (current) { owner = null; runInFlight.set(false) }

            // A run that bailed out early leaves the baseline probe with nothing left to
            // be measured for, and it holds a socket for six seconds if left alone.
            if (current) CoreNativeManager.limitDials(0)
            pendingBaseline?.cancel()
            producer?.cancel()
            leadJob?.cancel()
            raceJob?.cancel()
            lineJob?.cancel()
            newOwnJob?.cancel()
            reserveJob?.cancel()
            recheckJob?.cancel()
            catalog?.cancel()
            // Carries whatever was known — the cached figure, or nothing — into a result
            // that bailed out before the stage that would otherwise have set it.
            result.baselineMbps = baselineMbps

            closeStage()
            result.timings = timingLine()
            LogUtil.i(AppConfig.TAG, "AutoMode: timings — ${result.timings}")
            report("Timing: ${result.timings}")

            // Runs even when a stage bailed out, so the scratch groups never survive a
            // run and the source health always reflects what actually happened.
            try {
                finishSources(
                    sources, fetched, poolBySource, realPingTested,
                    workingIds, winnerIds, bestSpeedBySource, reachedNetwork,
                )
                catalog?.takeIf { it.isCompleted && !it.isCancelled }?.let { mergeCatalog(store = AutoModeSourceManager.getStore(), live = it.await()) }
                AutoModeSourceManager.save()
                if (current) cleanupPools()
            } catch (e: Exception) {
                LogUtil.e(AppConfig.TAG, "AutoMode: cleanup failed", e)
            }
        }
    }

    /**
     * The last server alone, through the go-live gate (real sites, DNS, speed against this line).
     * The server when it works. Golden, last-good and reserve servers race in the full run right after.
     */
    private suspend fun recheck(iranMode: Boolean): FastConnect.Verified? {
        val selected = MmkvManager.getSelectServer().orEmpty()
        val refs = listOf(selected).toRefs().filter { !iranMode || IranMode.isIranianAddress(it.profile.server) }
        if (refs.isEmpty()) return null
        beginStage(AutoModeStage.RECHECKING)

        return FastConnect(context, iranMode, { maxDelay(iranMode) }, ::report, ::isStopped)
            .reserveRace(refs, setOf(selected), limitMs = RECHECK_MS)
            ?.takeIf { !isStopped() }
    }

    private fun List<String>.toRefs(): List<ServerRef> =
        mapNotNull { g -> MmkvManager.decodeServerConfig(g)?.let { ServerRef(g, it) } }

    private fun cancelled(result: AutoModeRunResult): AutoModeRunResult {
        result.message = "Auto Mode stopped."
        return result
    }

    //region stages

    private data class FetchResult(val text: String, val hash: String?, val failed: Boolean)

    /** A profile plus the guid it was stored under, which is what every stage keys on. */
    data class ServerRef(val guid: String, val profile: ProfileItem)

    /**
     * Decides how this run will reach the internet: directly if that works, and otherwise
     * through a public proxy found for the purpose.
     *
     * This is the fix for the failure an Iranian tester hit — the run reported "sources
     * downloaded but contained no usable server" because the fetches had returned a block
     * page rather than a list. Checking reachability up front turns a silent wrong answer
     * into a route change, and costs one round trip when the network is open.
     */
    private suspend fun resolveRoute(store: AutoModeStore, connected: () -> Boolean): AutoModeProxy? {
        val probeUrl = store.subsUrl.ifBlank { AutoModeNetwork.DEFAULT_SUBS_URL }

        if (withContext(Dispatchers.IO) { AutoModeNetwork.reachableDirectly(probeUrl) }) {
            return null
        }

        kotlinx.coroutines.withTimeoutOrNull(HUNT_WAIT_MS) { while (!connected() && !isStopped()) kotlinx.coroutines.delay(100) }
        if (connected() || isStopped()) return null

        report("Subscription host unreachable — looking for a proxy to fetch through.")
        // On its own scope: a stuck socket in there must not outlast the limit.
        val hunt = kotlinx.coroutines.CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).async {
            AutoModeProxyFinder.ensureProxy(context, probeUrl, ::report)
        }
        val found = try { kotlinx.coroutines.withTimeoutOrNull(ROUTE_MS) { hunt.await() } } catch (e: CancellationException) { throw e } catch (_: Exception) { null } finally { hunt.cancel() }
        if (found == null) {
            // Not fatal: the bundled list and any source on a reachable host still work.
            report("No proxy found. Falling back to whatever can be reached directly.")
        }
        return found
    }

    /**
     * Pulls the catalog of subscription links and folds it into the source list, so a
     * fresh install has something to run on without the user pasting anything.
     *
     * The catalog is a list of links rather than a list of servers, which is the whole
     * reason it is handled here instead of being added as an ordinary source: the import
     * stage deliberately strips bare subscription URLs out of any body it is given, so a
     * catalog fed through that path yields nothing at all.
     *
     * It is still checked for servers, because "point this at a URL" is the obvious thing
     * to do with the setting and the file on the other end could be either.
     *
     * @return whether the catalog came off the network, as opposed to off the cache, out of
     *         the APK, or not at all. It is the run's first and cheapest answer to "can this
     *         connection reach anything", which is what decides later whether a failed
     *         source fetch says anything about the source.
     */
    private suspend fun refreshHints(proxy: AutoModeProxy?): Unit =
        withContext(Dispatchers.IO) {
            // The bundle first, and unconditionally: it is one fetch to a host with a mirror
            // ladder, carrying a selection this device could not compute for itself. The
            // catalog below is then variety rather than the whole plan.
            if (AutoModeSourceManager.ensureSource(AutoModeNetwork.DEFAULT_SOURCE_URL)) {
                report("Added the curated source list.")
            }
            // Added after the bundle so it sits ahead of it; selectSources then pins it first.
            // Configs that passed a real-site check in the last few hours lead the candidates.
            AutoModeSourceManager.ensureSource(AutoModeNetwork.VERIFIED_SOURCE_URL)

            // Smart feed: [leadWithPublished] already raced and asked for it directly; this is the try through the proxy.
            val background = kotlinx.coroutines.CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob())
            if (proxy != null) background.launch { try { RemoteFeed.refresh(context, proxy) } catch (_: Exception) { } }

            // Best-effort, small timeout: servers the Actions check saw refusing real sites.
            background.launch { try {
                kotlinx.coroutines.withTimeoutOrNull(BLOCKLIST_TIMEOUT_MS) {
                    AutoModeNetwork.fetchText(AutoModeNetwork.BLOCKLIST_URL, proxy)
                }?.let { body ->
                    val parsed = RemoteBlocklist.parse(body, System.currentTimeMillis())
                    ZombieGuard.applyRemoteBlocklist(parsed)
                    LogUtil.i(AppConfig.TAG, "AutoMode: remote blocklist ${parsed.hosts.size} hosts, ${parsed.nets.size} nets")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LogUtil.w(AppConfig.TAG, "AutoMode: remote blocklist skipped: ${e.message}")
            } }
        }

    @Volatile private var raceFeed: CandidateFeed<ServerRef>? = null
    @Volatile private var leadSpent = false

    /** Big downloads wait here, so they never take the line away from the race; once it has nothing left to try they start. */
    private suspend fun awaitConnected() {
        kotlinx.coroutines.withTimeoutOrNull(SOURCES_WAIT_MS) {
            while (!provisionalPublished && !(leadSpent && raceFeed?.isEmpty() == true)) kotlinx.coroutines.delay(100)
        }
        if (provisionalPublished) kotlinx.coroutines.delay(FastConnect.SETTLE_MS)
    }

    /** The published catalog, kept on the phone too; null when no route to it works. */
    private suspend fun fetchCatalog(store: AutoModeStore, proxy: AutoModeProxy?): String? =
        AutoModeNetwork.fetchText(store.subsUrl.ifBlank { AutoModeNetwork.DEFAULT_SUBS_URL }, proxy)
            ?.also { AutoModeNetwork.cacheSubs(context, it) }

    /** Folds [live], or the last copy when null, into the source list. True when it came off the network. */
    private suspend fun mergeCatalog(store: AutoModeStore, live: String?): Boolean =
        withContext(Dispatchers.IO) {
            val url = store.subsUrl.ifBlank { AutoModeNetwork.DEFAULT_SUBS_URL }

            val body = live
                ?: AutoModeNetwork.bundledSubs(context)?.also {
                    report("Catalog unreachable — using the last copy this phone fetched.")
                }

            if (body.isNullOrBlank()) {
                report("Could not reach the subscription catalog.")
                return@withContext false
            }

            val links = AutoModeSourceManager.parseUrls(body)
            if (links.isEmpty()) {
                // Not a catalog after all. Treat it as a source in its own right so a URL
                // pointing straight at a server list is not silently ignored.
                if (AutoModeSourceManager.ensureSource(url)) {
                    report("Catalog holds servers rather than links — added as a source.")
                }
                return@withContext live != null
            }

            val added = AutoModeSourceManager.mergeCatalog(links)
            report(
                if (added > 0) "Catalog: $added new links, ${store.sources.size} sources known."
                else "Catalog: ${store.sources.size} sources known."
            )
            return@withContext live != null
        }

    /** Downloads one source; null text means failure. A hung host is cut off after [FETCH_TIMEOUT_MS]. */
    private suspend fun fetchOne(source: AutoModeSource, proxy: AutoModeProxy?): FetchResult = try {
        val text = kotlinx.coroutines.withTimeoutOrNull(FETCH_TIMEOUT_MS) { AutoModeNetwork.fetchSampled(source.url, proxy) }
        if (text.isNullOrBlank()) FetchResult("", null, true) else FetchResult(text, md5(text), false)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        LogUtil.e(AppConfig.TAG, "AutoMode: fetch failed for ${source.url}", e)
        FetchResult("", null, true)
    }

    /**
     * Fetch every source at once and push each one's scored configs into [feed] as soon as
     * it arrives, so probing starts with the first answer instead of the last. A source that
     * fails is skipped: its old scratch group is never read back, and once its last good
     * download is older than [SubFreshness.MAX_AGE_MS] the leftovers are cleared too.
     */
    private suspend fun streamSources(
        sources: List<AutoModeSource>,
        proxy: AutoModeProxy?,
        store: AutoModeStore,
        plan: FastPlan,
        feed: CandidateFeed<ServerRef>,
        feedLed: AtomicBoolean,
        fetchedOut: MutableMap<String, FetchResult>,
        poolOut: MutableMap<String, List<ServerRef>>,
    ) {
        // The published list is already racing: the big lists are only its backup. They wait for the connection, then
        // come one at a time, so they never take the line away from the first tests or the user's first page.
        if (feedLed.get()) awaitConnected()
        val gate = Semaphore(if (feedLed.get()) 1 else FETCH_CONCURRENCY)
        val quota = max(40, MAX_POOL_SIZE / max(1, sources.size))
        val removed = java.util.concurrent.atomic.AtomicInteger(0)
        val stale = java.util.concurrent.atomic.AtomicInteger(0)
        val seen = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
        coroutineScope {
                sources.mapIndexed { index, source ->
                    launch {
                        val fetch = gate.withPermit { fetchOne(source, proxy) }
                        val nowMs = System.currentTimeMillis()
                        fetchedOut[source.url] = fetch.copy(text = "")
                        val poolId = "$POOL_GROUP_PREFIX$index"
                        if (fetch.failed) {
                            stale.incrementAndGet()
                            if (!SubFreshness.isFresh(source.lastFetchOkMillis, nowMs)) {
                                importLock.withLock { removed.addAndGet(clearGroup(poolId)) }
                            }
                            return@launch
                        }
                        source.lastFetchOkMillis = nowMs
                        if (coroutineContext[kotlinx.coroutines.Job]?.isActive == false) return@launch
                        val refs = importLock.withLock { importOne(source, fetch.text, poolId, index, quota, removed) }
                        poolOut[source.url] = refs
                        val fresh = applyFilters(refs, store).filter { r ->
                            val p = r.profile
                            seen.add("${p.configType}|${p.server}|${p.serverPort}|${p.password}")
                        }
                        plan.addSource(source.url, fresh)
                        feed.offer(plan.top(fresh))
                    }
                }.joinAll()
        }
        // Late arrival: the copy fetched through the proxy, when the direct try never got one.
        leadFeed(RemoteFeed.current, "feed", store, plan, feed, feedLed)
        purgeHistory(stale.get(), removed.get())
    }

    /**
     * The first wave: whatever published list is on the phone races at once, then the current one as soon as it
     * arrives. The national list (it ships in the APK) covers a first run on a line where nothing downloads.
     */
    private suspend fun leadWithPublished(
        store: AutoModeStore, plan: FastPlan, feed: CandidateFeed<ServerRef>, led: AtomicBoolean,
        quiet: suspend () -> Unit,
    ) {
        val fresh = RemoteFeed.useCached(context)
        if (fresh) leadFeed(RemoteFeed.current, "feed", store, plan, feed, led)
        else leadFeed(RemoteFeed.current, "oldfeed", store, plan, feed, max = OLD_LEAD_MAX)
        coroutineScope {
            val download = launch {
                RemoteFeed.refresh(context, null)
                quiet()
                leadFeed(RemoteFeed.current, "feed", store, plan, feed, led)
            }
            kotlinx.coroutines.withTimeoutOrNull(FETCH_TIMEOUT_MS) { download.join() }
            quiet()
            // Its relays answer from Iranian addresses but leave abroad, which is not what Iran mode looks for.
            if (!store.iranMode) leadFeed(NationalFeed.load(context), "national", store, plan, feed)
        }
    }

    /**
     * Imports a published list into its own scratch group and offers it in its own order. With [led] only a fresh
     * list counts, and only once a run: importing again would replace servers that are being tested.
     */
    private suspend fun leadFeed(
        f: RemoteFeed.Parsed?, name: String, store: AutoModeStore, plan: FastPlan, feed: CandidateFeed<ServerRef>,
        led: AtomicBoolean? = null, max: Int = Int.MAX_VALUE, urgent: Boolean = false,
    ) = importLock.withLock {
        try {
            if (f == null || f.top.isEmpty()) return@withLock
            if (led != null && (f.isStale(System.currentTimeMillis()) || !led.compareAndSet(false, true))) return@withLock
            val top = f.top.take(max)
            val poolId = "$POOL_GROUP_PREFIX$name"
            ensureGroup(poolId, "pool $name")
            val payload = stripSubscriptionUrls(extractUris(top.joinToString("\n") { it.uri }).joinToString("\n"))
            if (payload.isBlank()) return@withLock
            AngConfigManager.importBatchConfig(payload, poolId, false, inUse)
            val order = top.withIndex().associate { it.value.key to it.index }
            val refs = applyFilters(loadGroup(poolId), store).sortedBy { order[RemoteFeed.keyOf(it.profile)] ?: Int.MAX_VALUE }
            if (refs.isEmpty()) return@withLock
            plan.addSource(name, refs)
            plan.lead(refs)
            val lead = plan.top(refs, keepAll = true)
            feed.offer(if (urgent) lead.sortedBy { WhiteSni.cutRank(it.profile) } else lead, urgent)
            LogUtil.i(AppConfig.TAG, "AutoMode: $name leads with ${refs.size} configs")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LogUtil.w(AppConfig.TAG, "AutoMode: $name lead skipped: ${e.message}")
        }
    }

    /** Configs the user added by hand (default group, no subscription), minus trashed ones. */
    private fun manualConfigs(): List<ServerRef> =
        MmkvManager.decodeServerList(AppConfig.DEFAULT_SUBSCRIPTION_ID).mapNotNull { g ->
            MmkvManager.decodeServerConfig(g)?.let { ServerRef(g, it) }
        }.sortedBy { ZombieGuard.isBad(it.profile) } // never left out: the user put them there, and a bad mark may be a bad hour

    /** One watermarked download through a throwaway core: KB/s, 0 when it could not be measured. */
    private fun measureConfigKBps(ref: ServerRef): Double {
        val warm = AutoModeSpeedTester.start(context, ref.guid) ?: return 0.0
        return try {
            if (!warm.usable) 0.0 else SpeedProbe.foreign(warm.proxy)?.kbps ?: 0.0
        } finally {
            warm.stop()
        }
    }

    private suspend fun fetchSources(
        sources: List<AutoModeSource>,
        proxy: AutoModeProxy?,
    ): Map<String, FetchResult> = coroutineScope {
        val gate = Semaphore(FETCH_CONCURRENCY)
        sources.map { source ->
            async {
                gate.withPermit {
                    val fetch = try {
                        // Sampled rather than downloaded: a list of tens of millions of
                        // entries is read as a few random byte windows, so the cost of a
                        // run does not grow with the size of the source.
                        val text = AutoModeNetwork.fetchSampled(source.url, proxy)

                        if (text.isNullOrBlank()) {
                            FetchResult("", null, true)
                        } else {
                            FetchResult(text, md5(text), false)
                        }
                    } catch (e: Exception) {
                        LogUtil.e(AppConfig.TAG, "AutoMode: fetch failed for ${source.url}", e)
                        FetchResult("", null, true)
                    }
                    source.url to fetch
                }
            }
        }.awaitAll().toMap()
    }

    /**
     * Turn the downloaded bodies into profiles, one scratch group per source. Each source
     * gets an equal quota so one huge list cannot crowd out the rest, and the quota is
     * filled by random sampling — the "try a few of them each time" behaviour, and also
     * the only selection shown to beat ranking by latency.
     */
    private fun importCandidates(
        sources: List<AutoModeSource>,
        fetched: Map<String, FetchResult>,
    ): Map<String, List<ServerRef>> {
        val result = linkedMapOf<String, List<ServerRef>>()
        val usable = sources.filter { fetched[it.url]?.failed == false && fetched[it.url]?.text.isNullOrBlank() == false }
        if (usable.isEmpty()) {
            LogUtil.i("V2rayV-Purge", "stale subs skipped=${sources.size}, old configs replaced=0, history evicted=0")
            return result
        }

        val quota = max(40, MAX_POOL_SIZE / usable.size)
        var removed = 0
        val staleSubs = sources.size - usable.size

        usable.forEachIndexed { index, source ->
            val poolId = "$POOL_GROUP_PREFIX$index"
            val removedBox = java.util.concurrent.atomic.AtomicInteger(0)
            result[source.url] = importOne(source, fetched[source.url]?.text.orEmpty(), poolId, index, quota, removedBox)
            removed += removedBox.get()
        }

        purgeHistory(staleSubs, removed)

        return result
    }

    /** Servers this run is testing right now: an import must not delete their profiles. */
    private val inUse: Set<String> by lazy {
        (LastGoodPool.refs().map { it.guid } + MmkvManager.getSelectServer().orEmpty()).toSet()
    }

    private fun clearGroup(poolId: String): Int {
        val guids = MmkvManager.decodeServerList(poolId).toList()
        if (guids.isNotEmpty()) MmkvManager.removeServers(guids, poolId)
        return guids.size
    }

    private fun importOne(
        source: AutoModeSource,
        raw: String,
        poolId: String,
        index: Int,
        quota: Int,
        removed: java.util.concurrent.atomic.AtomicInteger,
    ): List<ServerRef> {
        ensureGroup(poolId, "pool ${index + 1}")
        val body = Utils.decode(raw).takeIf { it.isNotBlank() } ?: raw
        val uris = extractUris(body)

        // Not a URI list: Clash YAML, SIP008 JSON and friends. Hand the whole body
        // to the existing parser rather than trying to sample it.
        // The verified list is already ranked best first, so it keeps its order and a larger quota.
        val payload = if (uris.isEmpty()) stripSubscriptionUrls(raw)
        else if (source.url == AutoModeNetwork.VERIFIED_SOURCE_URL) uris.take(max(quota, 500)).joinToString("\n")
        else uris.shuffled().take(quota).joinToString("\n")
        if (payload.isBlank()) return emptyList()

        // append = false clears whatever the previous run left in this group.
        removed.addAndGet(loadGroup(poolId).size)
        val (_, subsImported) = AngConfigManager.importBatchConfig(payload, poolId, false, inUse)
        if (subsImported > 0) {
            LogUtil.w(AppConfig.TAG, "AutoMode: ${source.url} added $subsImported subscriptions unexpectedly")
        }
        return loadGroup(poolId)
    }

    private fun purgeHistory(staleSubs: Int, removed: Int) {
        val evicted = try {
            AutoModeHistory.purgeStale() + com.v2ray.ang.automode.ai.StabilityLearner.global.prune()
        } catch (_: Throwable) { 0 }
        if (evicted > 0 || removed > 0) {
            // reclaim file space after the purge (MMKV never shrinks on its own)
            try {
                AutoModeHistory.compact()
                com.v2ray.ang.automode.ai.StabilityLearner.compact()
                if (removed > 0) {
                    for (id in arrayOf("SERVER_RAW", "PROFILE_FULL_CONFIG")) {
                        com.tencent.mmkv.MMKV.mmkvWithID(id, com.tencent.mmkv.MMKV.MULTI_PROCESS_MODE).trim()
                    }
                }
            } catch (_: Throwable) {}
        }
        LogUtil.i("V2rayV-Purge", "stale subs skipped=$staleSubs, old configs replaced=$removed, history evicted=$evicted")

    }

    /**
     * Narrow the candidate pool to what the user asked for.
     *
     * Protocol is exact — it comes from the parsed config. Country is not: at this point
     * the only evidence is the remark the provider wrote, which is a claim rather than a
     * measurement. So a country filter is applied here only to decide what is worth
     * spending tests on, and is checked again against the measured exit country when the
     * winners are chosen. Candidates whose remark says nothing about a country are kept
     * rather than dropped — an unlabelled server in the right country is still a good
     * server, and the measurement will settle it.
     *
     * Iran mode is stricter in both directions, for reasons set out in [IranMode]: an
     * unsafe config is refused outright rather than ranked low, and a server whose remark
     * names some other country is dropped instead of kept as filler, because no amount of
     * throughput makes a German address answer an Iranian bank. Unlabelled candidates
     * still go through — most Iranian entries in a public list carry no flag at all.
     */
    private fun applyFilters(candidates: List<ServerRef>, store: AutoModeStore): List<ServerRef> {
        var filtered = candidates

        if (store.protocolFilter.isNotEmpty()) {
            val wanted = store.protocolFilter.map { it.uppercase() }.toSet()
            filtered = filtered.filter { wanted.contains(it.profile.configType.name.uppercase()) }
        }

        if (store.iranMode) {
            return filtered.filter { IranMode.isSecure(it.profile) && !IranMode.labelledElsewhere(it.profile) }
        }

        if (store.countryFilter.isNotEmpty()) {
            val wanted = store.countryFilter.map { it.uppercase() }.toSet()
            val labelled = filtered.map { it to CountryHint.fromRemark(it.profile.remarks) }

            // Prefer the ones that claim the right country, then top up with unlabelled
            // ones so a filter never starves the run of anything to test.
            val matching = labelled.filter { it.second != null && wanted.contains(it.second) }.map { it.first }
            val unlabelled = labelled.filter { it.second == null }.map { it.first }
            filtered = matching + unlabelled
        }

        return filtered
    }

    private val uriSchemes: List<String> by lazy {
        EConfigType.entries.map { it.protocolScheme }.filter { it.isNotBlank() }.distinct()
    }

    /**
     * Drop lines that are bare subscription links.
     *
     * `AngConfigManager.importBatchConfig` treats any line that looks like a subscription
     * URL as one to *add*, and then updates every subscription the user has. Plenty of
     * free sources are exactly that — a list of other people's links — so without this a
     * run would quietly fill the user's subscription list with whatever it happened to
     * fetch, and trigger a full refresh of everything while it was at it.
     *
     * Structured bodies are unharmed: a URL inside YAML or JSON is preceded by a key or a
     * quote, so it is never a bare URL on a line of its own.
     */
    fun stripSubscriptionUrls(body: String): String =
        body.lineSequence()
            .filterNot { Utils.isValidSubUrl(it.trim()) }
            .joinToString("\n")

    private fun extractUris(body: String): List<String> {
        return body.lineSequence()
            .map { it.trim() }
            .filter { line -> line.length > 12 && uriSchemes.any { line.startsWith(it, ignoreCase = true) } }
            .toList()
    }

    /**
     * Drop endpoints that answer nothing. The resulting delays are deliberately *not*
     * used to order the next stage: measured pass rate for the lowest-tcping candidates
     * was 2.1% against 7.5% for a random draw from the same pool.
     */
    private suspend fun tcpingStage(candidates: List<ServerRef>, iranMode: Boolean): List<ServerRef> {
        // Which candidates get a slot is decided by protocol and country — prior evidence
        // read off the config, not a measurement — and randomised within each tier. The
        // *results* are still used only to drop the dead, never to order what follows.
        val subset = if (candidates.size > MAX_TCPING) {
            AutoModeRanker.prioritise(candidates, iranMode) { it.profile }.take(MAX_TCPING)
        } else {
            candidates
        }
        val delays = runPingBatch(subset.map { it.guid }, onlyTcp = true)
        return subset.filter { (delays[it.guid] ?: -1L) > 0 }
    }

    /**
     * Keep testing batches until enough servers have proven they tunnel, or the budget
     * runs out. Batches are drawn in random order for the reason above.
     *
     * The target is now checked on every result rather than at the end of each batch. That
     * matters more than it sounds: a batch is a hundred tests and the target is twenty, so
     * a healthy pool used to spend four fifths of this stage proving servers it had already
     * decided it did not need.
     */
    private suspend fun realPingStage(
        live: List<ServerRef>,
        target: Int,
        testedIds: MutableSet<String>,
        iranMode: Boolean,
    ): List<ServerRef> {
        // Same prior, applied again: the batches that go first are the ones most likely to
        // contain something that tunnels, so the stage reaches its target in fewer rounds.
        var queue = AutoModeRanker.prioritise(live, iranMode) { it.profile }
        val working = mutableListOf<ServerRef>()
        var tested = 0
        var round = 0

        while (queue.isNotEmpty() && tested < MAX_REAL_PING && working.size < target
            && round < MAX_REAL_PING_ROUNDS && !isStopped()
        ) {
            round++
            val batch = queue.take(REAL_PING_BATCH)
            queue = queue.drop(batch.size)

            val batchStarted = System.currentTimeMillis()
            // Counted rather than read off the map, because this is called from the
            // worker's threads and the map it would otherwise size is still being filled.
            val survivors = java.util.concurrent.atomic.AtomicInteger(working.size)
            val delays = runPingBatch(batch.map { it.guid }, onlyTcp = false) { _, delayMillis ->
                val enough = delayMillis in 1..maxDelay(iranMode)
                    && survivors.incrementAndGet() >= target
                !enough && !isStopped()
            }
            val batchSeconds = (System.currentTimeMillis() - batchStarted) / 1000.0

            // Only what actually got a result counts as tested: a batch cut short must not
            // charge its sources for servers that were never tried.
            tested += delays.size
            delays.keys.forEach { testedIds.add(it) }

            working.addAll(batch.filter { (delays[it.guid] ?: -1L) in 1..maxDelay(iranMode) })

            report("  tunnel test $tested/${min(live.size, MAX_REAL_PING)} — ${working.size} working so far.")

            // The first thing that works goes live now rather than in a minute's time. See
            // [onFirstUsable]; the rest of the run carries on and upgrades it if it has to.
            publishProvisional(working, delays, iranMode)

            // Now that a batch has been timed, project from that instead of the prior:
            // how many rounds are still likely, plus the speed test that follows them.
            val roundsLeft = if (working.size >= target) 0 else max(0, MAX_REAL_PING_ROUNDS - round)
            estimateSeconds(
                (roundsLeft * batchSeconds) + (min(working.size + target, MAX_SPEED_TEST) * SPEED_TEST_SECONDS)
            )
        }

        return working
    }

    /**
     * The current champions plus this run's survivors, deduplicated by endpoint so a
     * server that reappears in a fresh fetch cannot occupy two slots.
     *
     * Champions go in first and are never squeezed out by the newcomer cap: a slot is
     * only lost by being beaten in the same speed test, not by arriving earlier. Without
     * that, a run turning up plenty of mediocre servers would silently evict a fast one
     * that was still working.
     */
    fun mergeForSpeedTest(
        working: List<ServerRef>,
        champions: List<ServerRef>,
        iranMode: Boolean = false,
    ): List<ServerRef> {
        val merged = mutableListOf<ServerRef>()
        val seen = mutableSetOf<String>()

        fun add(items: List<ServerRef>, limit: Int) {
            var added = 0
            for (item in items) {
                if (added >= limit) return
                if (item.profile.configType == EConfigType.CUSTOM) continue
                if ((item.profile.serverPort?.toIntOrNull() ?: 0) <= 0) continue
                if (seen.add(endpointKey(item.profile))) {
                    merged.add(item)
                    added++
                }
            }
        }

        // Champions carried over from a run made in the other mode cannot win this one, so
        // they are dropped here rather than after paying for a speed test each.
        val eligibleChampions =
            if (iranMode) champions.filter { IranMode.isSecure(it.profile) && !IranMode.labelledElsewhere(it.profile) }
            else champions

        add(eligibleChampions, MAX_CHAMPIONS_RETESTED)
        // The speed test is the most expensive stage by a wide margin — a core start plus
        // a real download each — so the newcomers that get a slot are the best-scoring
        // ones rather than whichever happened to survive first.
        add(AutoModeRanker.prioritise(working, iranMode) { it.profile }, MAX_SPEED_TEST)
        return merged
    }

    private fun endpointKey(item: ProfileItem): String = com.v2ray.ang.automode.store.ConfigKey.of(item)

    /**
     * Serial by design: two downloads racing over one radio measure the radio, not the
     * servers.
     *
     * The first server to reach [acceptThreshold] is published and handed to the caller
     * immediately, and the stage then keeps going to fill the reserve. This is the
     * difference between a button that takes four minutes and one that takes twenty
     * seconds: the remaining tests only improve a list the user is not waiting on, so
     * making them wait for those is a cost with nothing bought.
     *
     * With no baseline the threshold is zero, and the first server that carries any
     * traffic at all is accepted — worse than a measured bar, still better than making a
     * user with an unmeasurable connection wait for the whole run.
     */
    private suspend fun speedTestStage(
        input: List<ServerRef>,
        acceptThreshold: Double,
        iranMode: Boolean,
    ): List<AutoModeMeasurement> = coroutineScope {
        val measurements = mutableListOf<AutoModeMeasurement>()
        var accepted = false

        // Cores that have been brought up but not yet measured through. Tracked so a run
        // that is stopped mid-stage cannot leave one running.
        val warmed = java.util.Collections.synchronizedList(mutableListOf<AutoModeSpeedTester.WarmCore>())

        // Starting the next server's core while the current one downloads. This is
        // pipelining, not parallelism: bringing a core up binds a loopback socket and
        // initialises an outbound, and sends nothing over the air, so the rule that only
        // one *download* may be in flight — the rule the whole ratio depends on — is
        // untouched. NonCancellable because a half-started core still has to be stopped,
        // and it is bounded by the core's own three-second start timeout anyway.
        fun prewarm(next: ServerRef?): Deferred<AutoModeSpeedTester.WarmCore?>? = next?.let { ref ->
            async(Dispatchers.IO + NonCancellable) {
                AutoModeSpeedTester.start(context, ref.guid)?.also { warmed.add(it) }
            }
        }

        var warming = prewarm(input.firstOrNull())

        try {
            input.forEachIndexed { index, ref ->
                if (isStopped() || !currentCoroutineContext().isActive) {
                    return@forEachIndexed
                }
                report("Speed testing ${index + 1}/${input.size}: ${ref.profile.remarks.take(40)}")
                estimateSeconds((input.size - index) * SPEED_TEST_SECONDS)

                val warm = warming?.await()
                warming = prewarm(input.getOrNull(index + 1))
                if (warm == null) {
                    return@forEachIndexed
                }

                // The delay stages already proved this one tunnels; carry that number
                // forward rather than paying for it twice. Read before the download so the
                // acceptance test below has it the moment throughput is known.
                val knownDelay = MmkvManager.decodeServerAffiliationInfo(ref.guid)?.testDelayMillis ?: -1

                val measurement = AutoModeSpeedTester.measure(
                    warm = warm,
                    onSample = { mbps -> onSpeedSample(mbps, false) },
                    onThroughput = { throughput ->
                        // Fired before the exit-country lookup, so the user is connected
                        // while that round trip happens rather than after it. Iran mode
                        // cannot use that shortcut: where the traffic came out is the whole
                        // question there, and it is not known yet — so it waits the one
                        // extra round trip and decides below.
                        throughput.delayMillis = knownDelay
                        if (!iranMode && !accepted && isAcceptable(throughput, acceptThreshold, false)) {
                            accepted = true
                            publishEarlyWinner(throughput)
                            report(
                                "Good enough at ${formatSpeed(throughput.speedMbps)} — connecting now, "
                                    + "still filling the reserve."
                            )
                        }
                    },
                )
                warmed.remove(warm)
                measurement.delayMillis = knownDelay
                measurements.add(measurement)

                // Same early connect, one lookup later: by here the exit country is known,
                // so an Iranian server can be handed over as soon as it proves itself
                // rather than at the end of the run.
                if (iranMode && !accepted && isAcceptable(measurement, acceptThreshold, true)) {
                    accepted = true
                    publishEarlyWinner(measurement)
                    report(
                        "Iranian exit found at ${formatSpeed(measurement.speedMbps)} — connecting now, "
                            + "still filling the reserve."
                    )
                }
            }
        } finally {
            withContext(NonCancellable) {
                warming?.await()
                synchronized(warmed) { warmed.toList() }.forEach { it.stop() }
                warmed.clear()
            }
        }

        measurements
    }

    fun isAcceptable(
        measurement: AutoModeMeasurement,
        acceptThreshold: Double,
        iranMode: Boolean = false,
    ): Boolean {
        if (measurement.delayMillis !in 1..maxDelay(iranMode)) {
            return false
        }

        if (iranMode) {
            // 🔴 Throughput is a ranking signal here, not a gate.
            //
            // ThroughputProbe downloads from speed.cloudflare.com. Through a server that
            // comes out inside Iran that download leaves the country, and on a link that is
            // throttled or filtered it can legitimately measure zero for a server that is
            // working perfectly well for what the user actually wants — reaching an Iranian
            // bank, which never leaves Iran at all. Requiring a nonzero figure meant the
            // state of Iran's international transit decided whether an Iranian server was
            // allowed to carry Iranian traffic, which is not a question it has any business
            // answering.
            //
            // But something still has to prove the server is alive. Dropping the throughput
            // gate without replacing it left acceptance resting on delayMillis — which for
            // a champion is whatever MMKV kept from a previous run — and on an address
            // block, which a server that died overnight still sits in. carriedRequest is
            // the replacement: bytes moved, or a request came back through this proxy just
            // now. See AutoModeMeasurement.carriedRequest.
            if (!measurement.carriedRequest || !IranMode.isIranianExit(measurement)) {
                return false
            }
            // A figure, when there is one, still has to clear the bar — which in this mode
            // IranMode.ACCEPT_FRACTION has already lowered to a tenth of the line, because
            // Iran's international link is the limit rather than the server. Dropping the
            // test outright rather than dropping the *requirement for a figure* would have
            // made that constant, and the baseline measurement feeding it, dead code that
            // two files still described as live.
            return measurement.speedMbps <= 0.0 || measurement.speedMbps >= acceptThreshold
        }

        return measurement.speedMbps > 0 && measurement.speedMbps >= acceptThreshold
    }

    /**
     * Puts one server into the top group so it can be connected to right away.
     *
     * Written through the same path the final ranking uses, so the guid it lands on is the
     * guid it keeps when the run finishes and rewrites the group. Without that the user
     * would be connected to a profile the end of the run then deleted.
     */
    private fun publishEarlyWinner(winner: AutoModeMeasurement) {
        val guids = publishWinners(listOf(winner), replaceGroup = false)
        guids.firstOrNull()?.let(onFirstAcceptable)
    }

    /**
     * Puts the first server that tunnelled into the group and hands it to the caller, once
     * per run. See [onFirstUsable] for why a run connects to something unmeasured at all.
     *
     * Published through the same path as every other winner, so the guid it lands on is the
     * guid it keeps when the run finishes and rewrites the group — otherwise the end of the
     * run would delete the profile the tunnel is currently sitting on.
     *
     * Its throughput is recorded as zero rather than guessed. Zero is what is actually known
     * here, it reads as "not measured" everywhere it is displayed, and the speed test that
     * follows overwrites it with a real figure a moment later.
     *
     * Iran mode passes only servers whose address is already known to be Iranian. The whole
     * trade here — connect to something unmeasured now, upgrade it later — depends on the
     * unmeasured thing being usable, and in that mode a server that comes out in Germany is
     * not a slow start, it is the failure the user would then have to notice for themselves.
     */
    private fun publishProvisional(working: List<ServerRef>, delays: Map<String, Long>, iranMode: Boolean) {
        if (provisionalPublished) return
        val eligible = if (iranMode) working.filter { IranMode.isIranianAddress(it.profile.server) } else working
        val first = eligible.firstOrNull() ?: return
        val delay = delays[first.guid] ?: MmkvManager.decodeServerAffiliationInfo(first.guid)?.testDelayMillis ?: -1
        provisionalPublished = true

        val guid = publishWinners(
            listOf(AutoModeMeasurement(guid = first.guid, profile = first.profile, delayMillis = delay)),
            replaceGroup = false,
        ).firstOrNull() ?: return

        LogUtil.i(AppConfig.TAG, "AutoMode: provisional connect on ${first.profile.remarks.take(40)}")
        report("Connected on the first server that works — still looking for a faster one.")
        onFirstUsable(guid)
    }

    fun selectWinners(measured: List<AutoModeMeasurement>, store: AutoModeStore): List<AutoModeMeasurement> {
        val scored = measured
            // Iran mode keeps a server that carried a request but measured no throughput;
            // see isAcceptable for why zero there is a statement about Iran's international
            // link and not about the server. It still has to have carried one.
            .filter {
                (if (store.iranMode) it.carriedRequest else it.speedMbps > 0)
                    && it.delayMillis in 1..maxDelay(store.iranMode)
            }
            // Throughput still decides, but in half-megabyte buckets, so that servers which
            // measured within noise of each other are separated by country and protocol
            // rather than by which one happened to catch a better second.
            .sortedWith { a, b -> AutoModeRanker.compareWinners(a, b, store.iranMode) }

        // No topping up from elsewhere. Handing back a foreign server because too few
        // Iranian ones were found would look like success and fail at the bank, which is
        // the one outcome this mode exists to rule out — an empty list is the honest answer
        // and the run reports it as one.
        if (store.iranMode) {
            return scored.filter { IranMode.isIranianExit(it) }.take(store.topCount)
        }

        if (store.countryFilter.isEmpty()) {
            return scored.take(store.topCount)
        }

        val wanted = store.countryFilter.map { it.uppercase() }.toSet()
        // Where the traffic actually came out, measured through the tunnel. Falls back to
        // the provider's label only when no measurement exists.
        val inCountry = scored.filter {
            val country = it.exitCountry ?: CountryHint.fromRemark(it.profile.remarks)
            country != null && wanted.contains(country)
        }

        // Filling the remaining slots from outside the wanted countries beats handing back
        // a half-empty list; the ones that do match are still ranked first.
        val winners = inCountry.take(store.topCount).toMutableList()
        if (winners.size < store.topCount) {
            winners.addAll(scored.filter { m -> inCountry.none { it.guid == m.guid } }.take(store.topCount - winners.size))
        }

        return winners
    }

    /**
     * Move the winners into the top group and label them with their measured numbers.
     *
     * @param replaceGroup true for the run's final ranking, which also drops the entries
     *        that lost their slot. False for the early winner published mid-run, which is
     *        added to the group without disturbing what is already in it — the run is not
     *        finished and has no standing to evict anything yet.
     * @return the guids the winners were published under, in order.
     */
    private fun publishWinners(
        winners: List<AutoModeMeasurement>,
        replaceGroup: Boolean = true,
    ): List<String> {
        if (winners.isEmpty()) {
            return emptyList()
        }

        ensureGroup(TOP_GROUP_ID, TOP_GROUP_REMARKS)

        val existing = MmkvManager.decodeServerList(TOP_GROUP_ID)
        val previous = existing.toSet()
        val store = AutoModeSourceManager.getStore()
        val speeds = store.speedByGuid
        val countries = store.countryByGuid

        val keptGuids = mutableListOf<String>()
        winners.forEachIndexed { index, winner ->
            // The measured exit country when there is one, and the provider's claim only as a
            // fallback — a country shown to the user should mean where the traffic came out,
            // not where a remark said it would.
            val country = winner.exitCountry ?: CountryHint.fromRemark(winner.profile.remarks)
            val profile = winner.profile.copy(
                subscriptionId = TOP_GROUP_ID,
                remarks = label(index, winner, country),
            )

            // Three ways a guid can be settled, in order of precedence:
            //
            //  - It was already published earlier in this run, as the early winner. That
            //    entry is very likely the one the tunnel is now running on, so the final
            //    ranking must land on the same guid rather than mint a second copy and
            //    delete the live one.
            //  - It is a champion from a previous run, which keeps its guid for the same
            //    reason across runs.
            //  - It is new, and still lives in a scratch group about to be deleted
            //    wholesale, so it is copied out under a guid of its own.
            val guid = publishedGuids[winner.guid]
                ?: winner.guid.takeIf { previous.contains(it) }
                ?: Utils.getUuid()
            publishedGuids[winner.guid] = guid

            MmkvManager.encodeServerConfig(guid, profile)
            MmkvManager.encodeServerTestDelayMillis(guid, winner.delayMillis)
            speeds[guid] = winner.speedMbps
            country?.let { countries[guid] = it }
            keptGuids.add(guid)
        }

        if (replaceGroup) {
            // Stamped here rather than at the top of the run: this is the moment the reserve
            // becomes new, and it is what the background schedule times its next refresh off.
            store.reserveBuiltMillis = System.currentTimeMillis()
            // Written in one go so the group is never observed half-replaced, then the
            // entries that lost their slot are dropped.
            MmkvManager.encodeServerList(keptGuids.toMutableList(), TOP_GROUP_ID)
            previous.filterNot { keptGuids.contains(it) }.forEach { MmkvManager.removeServer(it) }
            // The speeds of evicted servers would otherwise accumulate forever, and would
            // be read back for a guid that no longer names anything.
            speeds.keys.retainAll(keptGuids.toSet())
            countries.keys.retainAll(keptGuids.toSet())
            // Liveness is pruned with the rest, and for a sharper reason than the other
            // two: a stale entry here is not merely wasted space, it is a dead server
            // counted as alive by the very test that decides whether a refresh is needed.
            store.aliveByGuid.keys.retainAll(keptGuids.toSet())
            // A reserve that has just been rebuilt has not been pulsed. Saying otherwise
            // would let the servers this run happened to keep inherit the last pulse's
            // verdict, which was about the servers it replaced.
            store.reserveCheckedMillis = 0
        } else {
            val merged = (keptGuids + existing).distinct().toMutableList()
            MmkvManager.encodeServerList(merged, TOP_GROUP_ID)
        }

        AutoModeSourceManager.save()
        return keptGuids
    }

    /** The skew in units a person can act on, rather than a signed number of seconds. */
    private fun skewDescription(): String {
        val seconds = ClockSkew.skewSeconds() ?: return "more than a minute"
        val magnitude = kotlin.math.abs(seconds)
        val amount = when {
            magnitude >= 172800 -> "${magnitude / 86400} days"
            magnitude >= 7200 -> "${magnitude / 3600} hours"
            else -> "${magnitude / 60} minutes"
        }
        return if (seconds > 0) "$amount too fast" else "$amount too slow"
    }

    private fun formatSpeed(mbPerSecond: Double): String =
        if (mbPerSecond <= 0) "?" else String.format(java.util.Locale.US, "%.1fMB/s", mbPerSecond)

    /**
     * What a winning server is called once it reaches the reserve.
     *
     * The provider's own remark used to be carried through to here, and it is the one part of
     * a public subscription written for the publisher rather than the user: overwhelmingly an
     * advert — a channel to join, a site to visit — often in a script and language the rest of
     * the app does not use. It was never load-bearing. Everything worth knowing about one of
     * these servers is measured rather than claimed, and all of it is already in this line.
     *
     * The country segment is dropped rather than filled with a placeholder when nothing could
     * be measured: "#3 2.1MB/s · 180ms" is a complete description of a server whose exit is
     * unknown, whereas a dash pretending to be a country is not.
     */
    fun label(index: Int, winner: AutoModeMeasurement, country: String?): String = buildString {
        append("#${index + 1} ")
        append(formatSpeed(winner.speedMbps))
        append(" · ${winner.delayMillis}ms")
        if (!country.isNullOrBlank()) {
            append(" · $country")
        }
    }

    //endregion stages

    //region helpers

    /**
     * Runs one batch of delay tests, handing each result to [onResult] as it lands and
     * stopping the whole batch the moment [onResult] answers false.
     *
     * [RealPingWorkerService] has always emitted a [RealPingEvent.Result] per server — it is
     * callback-shaped because upstream drives it from a notification. The old bridge here
     * collected those into a map and resumed only on [RealPingEvent.Finish], which threw the
     * streaming away: a stage that wanted twenty survivors still sat through all hundred
     * tests. Nothing about the tests themselves changed; the caller is simply now allowed to
     * say when it has enough.
     *
     * [onResult] is called from the worker's own threads, several at once, so it must be
     * safe to call concurrently.
     */
    private suspend fun runPingBatch(
        guids: List<String>,
        onlyTcp: Boolean,
        onResult: (guid: String, delayMillis: Long) -> Boolean = { _, _ -> true },
    ): Map<String, Long> {
        if (guids.isEmpty()) {
            return emptyMap()
        }

        return suspendCancellableCoroutine { cont ->
            val results = java.util.concurrent.ConcurrentHashMap<String, Long>()
            // The batch can now end two ways — enough survivors, or every test finished —
            // and both can be reached from several threads at once.
            val settled = AtomicBoolean(false)
            var worker: RealPingWorkerService? = null

            fun finish() {
                if (settled.compareAndSet(false, true) && cont.isActive) {
                    cont.resume(HashMap(results))
                }
            }

            worker = RealPingWorkerService(
                context = context,
                guids = guids,
                onlyTcp = onlyTcp,
                // The probe only moves for Iran mode, and only for this pipeline; the
                // user's own tests keep asking the question they always asked.
                delayTestUrl = if (AutoModeSourceManager.getStore().iranMode) IranMode.probeUrl() else null,
                onEvent = { event ->
                    when (event) {
                        is RealPingEvent.Result -> {
                            results[event.guid] = event.delayMillis
                            MmkvManager.encodeServerTestDelayMillis(event.guid, event.delayMillis)
                            if (!settled.get() && !onResult(event.guid, event.delayMillis)) {
                                worker?.cancel()
                                finish()
                            }
                        }

                        is RealPingEvent.Finish -> finish()

                        is RealPingEvent.Progress -> Unit
                    }
                }
            )
            cont.invokeOnCancellation { worker.cancel() }
            worker.start()
        }
    }

    private fun ensureGroup(id: String, remarks: String) {
        if (MmkvManager.decodeSubscription(id) != null) {
            return
        }
        MmkvManager.encodeSubscription(
            id,
            SubscriptionItem(
                remarks = remarks,
                url = "",
                // Never touched by a normal "update all subscriptions" run.
                enabled = false,
            )
        )
    }

    private fun loadGroup(subId: String): List<ServerRef> =
        MmkvManager.decodeServerList(subId).mapNotNull { guid ->
            val profile = MmkvManager.decodeServerConfig(guid) ?: return@mapNotNull null
            if (profile.configType == EConfigType.CUSTOM) return@mapNotNull null
            if ((profile.serverPort?.toIntOrNull() ?: 0) <= 0) return@mapNotNull null
            ServerRef(guid, profile)
        }

    private fun bestSpeedPerSource(
        poolBySource: Map<String, List<ServerRef>>,
        measurements: List<AutoModeMeasurement>,
    ): Map<String, Double> {
        val speedByGuid = measurements.associate { it.guid to it.speedMbps }
        return poolBySource.mapValues { (_, refs) ->
            refs.mapNotNull { speedByGuid[it.guid] }.maxOrNull() ?: 0.0
        }
    }

    /**
     * Attribute this run's outcomes back to the sources that produced them. Every
     * candidate still carries the scratch group it was imported into, so which link
     * produced which working server is exact rather than inferred.
     *
     * @param reachedNetwork whether anything at all was downloaded this run — the catalog
     *        or any source. When it is false the run has no evidence about any link and
     *        records the attempt without a verdict.
     */
    private fun finishSources(
        sources: List<AutoModeSource>,
        fetched: Map<String, FetchResult>,
        poolBySource: Map<String, List<ServerRef>>,
        realPingTestedIds: Set<String>,
        workingIds: Set<String>,
        winnerIds: Set<String>,
        bestSpeedBySource: Map<String, Double>,
        reachedNetwork: Boolean,
    ) {
        for (source in sources) {
            val fetch = fetched[source.url]
            if (fetch == null || fetch.failed) {
                // A failed fetch is only evidence against the link when the connection was
                // demonstrably able to reach something else. When nothing at all arrived this
                // run, the link is not what failed, and marking it down five runs running is
                // how a spell of filtering used to disable the entire source list for good.
                if (reachedNetwork) {
                    AutoModeSourceManager.applyResult(source, 0, 0, 0, true, null, 0, 0.0)
                } else {
                    AutoModeSourceManager.noteNetworkDown(source)
                }
                continue
            }

            val mine = poolBySource[source.url].orEmpty()
            val tested = mine.count { realPingTestedIds.contains(it.guid) }
            val ok = mine.count { workingIds.contains(it.guid) }
            val won = mine.count { winnerIds.contains(it.guid) }

            AutoModeSourceManager.applyResult(
                source, tested, ok, won, false, fetch.hash, mine.size, bestSpeedBySource[source.url] ?: 0.0
            )
        }
    }

    /**
     * Drop every scratch group and the several hundred servers in it. Winners have
     * already been copied out, so nothing worth keeping is lost.
     */
    private fun cleanupPools() {
        MmkvManager.decodeSubscriptions()
            .filter { it.guid.startsWith(POOL_GROUP_PREFIX) }
            .forEach { MmkvManager.removeSubscription(it.guid) }
    }

    private fun report(message: String) {
        LogUtil.i(AppConfig.TAG, "AutoMode: $message")
        if (quiet) return
        onProgress(message)
    }

    private fun estimateSeconds(seconds: Double) {
        onEstimate(max(0.0, seconds * 1000).toLong())
    }

    private fun md5(text: String): String =
        MessageDigest.getInstance("MD5").digest(text.toByteArray())
            .joinToString("") { "%02x".format(it) }

    //endregion helpers
}
