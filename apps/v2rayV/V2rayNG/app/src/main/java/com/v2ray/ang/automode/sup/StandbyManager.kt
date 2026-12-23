package com.v2ray.ang.automode.sup

import android.content.Context
import android.net.ConnectivityManager
import android.os.BatteryManager
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.AutoModeHistory
import com.v2ray.ang.automode.AutoModeReserve
import com.v2ray.ang.automode.AutoModeSourceManager
import com.v2ray.ang.automode.FastSettings
import com.v2ray.ang.automode.LastGoodPool
import com.v2ray.ang.automode.LineBaseline
import com.v2ray.ang.automode.LiveGuard
import com.v2ray.ang.automode.SpeedStore
import com.v2ray.ang.automode.V3Tuning
import com.v2ray.ang.automode.ZombieGuard
import com.v2ray.ang.automode.ZombieReason
import com.v2ray.ang.automode.gate.GateFail
import com.v2ray.ang.automode.gate.GateLogic
import com.v2ray.ang.automode.gate.GateVerdict
import com.v2ray.ang.automode.gate.GoLiveGate
import com.v2ray.ang.automode.golden.GoldenBook
import com.v2ray.ang.automode.health.HealthGuard
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * P4 hot standby, run in the core process (:RunSoLibV2RayDaemon). While the live config is connected
 * and healthy it keeps ONE pre-verified next candidate (golden, then reserve/last-good, then the
 * user's own configs), verified through the same go-live gate the connect race uses. The Supervisor
 * takes it on a switch (no race, target < 3 s) and falls back to the normal race when it is stale.
 * The same loop is the background scout (no second scanner): first run 2 min after a stable connect,
 * then at most one gate run per 3 min, only on unmetered networks or while the battery is not low.
 */
object StandbyManager {
    private const val TAG = "Standby"
    private const val TICK_MS = 15_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var job: Job? = null
    @Volatile private var standby: Standby? = null
    @Volatile private var connectedAt = 0L
    private var lastAttemptAt = 0L
    private val failed = ConcurrentHashMap<String, Long>()
    private val spent = ArrayDeque<Pair<Long, Long>>()

    fun enabled(): Boolean = try {
        MmkvManager.decodeSettingsBool(AppConfig.PREF_AUTO_V3_STANDBY, true)
    } catch (_: Throwable) { true }

    /** Called when the core (re)started on [guid]. The verdict of a standby that is still valid survives. */
    fun onLive(ctx: Context) {
        stop()
        connectedAt = System.currentTimeMillis()
        if (!enabled()) return
        val app = ctx.applicationContext
        job = scope.launch { try { loop(app) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Throwable) { LogUtil.e(AppConfig.TAG, "$TAG failed", e) } }
    }

    fun stop() { job?.cancel(); job = null }

    fun current(): Standby? = standby

    /** The valid standby for a switch away from [live], consumed; null when stale or none. */
    fun take(live: String?): String? {
        val s = standby ?: return null
        val liveFp = live?.let { fpOf(it) }
        if (!StandbyLogic.isValid(s, System.currentTimeMillis(), live, liveFp)) return null
        val p = MmkvManager.decodeServerConfig(s.guid) ?: return null
        if (ZombieGuard.isBlocked(p)) return null
        standby = null
        return s.guid
    }

    /** The config became live (any path): it is no longer a standby. */
    fun consume(guid: String) { if (standby?.guid == guid) standby = null }

    private fun fpOf(guid: String): String? = MmkvManager.decodeServerConfig(guid)?.let { runCatching { ZombieGuard.fingerprint(it) }.getOrNull() }

    private fun now() = System.currentTimeMillis()

    private suspend fun loop(ctx: Context) {
        while (true) {
            delay(TICK_MS)
            val t = now()
            val live = MmkvManager.getSelectServer() ?: continue
            val liveFp = fpOf(live)
            if (!LiveGuard.healthy()) continue
            if (!StandbyLogic.due(standby, t, lastAttemptAt, connectedAt, live, liveFp)) continue
            val metered = isMetered(ctx)
            if (!StandbyLogic.canRun(metered, batteryLow(ctx))) continue
            if (!StandbyLogic.withinBudget(metered, bytesLastHour(t))) continue
            lastAttemptAt = t
            failed.entries.removeIf { t - it.value > StandbyLogic.FAIL_SKIP_MS }
            val cand = StandbyLogic.pick(candidates(), live, liveFp, liveSubnet(live), failed.keys) ?: continue
            val r = verify(ctx, cand.guid)
            if (r.ok) {
                standby = Standby(cand.guid, cand.fp, now(), r.kbps)
                LogUtil.i(AppConfig.TAG, "$TAG: ${cand.guid.take(6)} ready (${r.kbps.toInt()} KB/s)")
            } else {
                failed[cand.guid] = now()
                if (standby?.guid == cand.guid) standby = null
            }
            spent.addLast(now() to r.bytes)
        }
    }

    private fun bytesLastHour(t: Long): Long {
        while (spent.isNotEmpty() && t - spent.first().first > 3_600_000L) spent.removeFirst()
        return spent.sumOf { it.second }
    }

    private fun isMetered(ctx: Context): Boolean = try {
        (ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager).isActiveNetworkMetered
    } catch (_: Throwable) { false }

    private fun batteryLow(ctx: Context): Boolean = try {
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        (pct in 1..20) && !bm.isCharging
    } catch (_: Throwable) { false }

    private fun liveSubnet(live: String): String? = StandbyLogic.subnet24(MmkvManager.decodeServerConfig(live)?.server)

    /** Everything that may become live next, tiered (see [StandbyCand]). Cheap: MMKV reads only. */
    fun candidates(): List<StandbyCand> {
        val out = LinkedHashMap<String, StandbyCand>()
        fun add(guid: String, tier: Int, score: Double) {
            if (out.containsKey(guid)) return
            val p = MmkvManager.decodeServerConfig(guid) ?: return
            out[guid] = StandbyCand(
                guid = guid,
                fp = runCatching { ZombieGuard.fingerprint(p) }.getOrDefault(guid),
                tier = tier,
                score = score,
                subnet = StandbyLogic.subnet24(p.server),
                demoted = runCatching { ZombieGuard.isDemoted(p) || HealthGuard.isDemotedLite(p) }.getOrDefault(false),
                blocked = runCatching { ZombieGuard.isBlocked(p) }.getOrDefault(false),
            )
        }
        val golden = runCatching { GoldenBook.refs() }.getOrDefault(emptyList())
        golden.forEachIndexed { i, r -> add(r.guid, 0, (golden.size - i).toDouble()) }
        runCatching { AutoModeReserve.servers() }.getOrDefault(emptyList()).forEach { add(it, 1, SpeedStore.get(it)) }
        runCatching { LastGoodPool.refs() }.getOrDefault(emptyList()).forEach { add(it.guid, 1, SpeedStore.get(it.guid)) }
        runCatching { MmkvManager.decodeServerList(AppConfig.DEFAULT_SUBSCRIPTION_ID) }.getOrDefault(emptyList()).forEach { add(it, 2, SpeedStore.get(it)) }
        return out.values.toList()
    }

    fun manualGuids(): Set<String> = runCatching { MmkvManager.decodeServerList(AppConfig.DEFAULT_SUBSCRIPTION_ID).toSet() }.getOrDefault(emptySet())

    data class Gate(val ok: Boolean, val kbps: Double, val bytes: Long)

    /** One go-live gate run on a throwaway core (same thresholds as the connect race). */
    suspend fun verify(ctx: Context, guid: String): Gate {
        val p = MmkvManager.decodeServerConfig(guid) ?: return Gate(false, 0.0, 0)
        val iran = runCatching { AutoModeSourceManager.getStore().iranMode }.getOrDefault(false)
        val net = AutoModeHistory.networkKey
        val o = try {
            GoLiveGate.run(ctx, guid, iran) { sample ->
                GateLogic.threshold(FastSettings.ratio(), FastSettings.floorKBps(), LineBaseline.cached(net), LineBaseline.ageMs(net), sample)
            }
        } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Throwable) { return Gate(false, 0.0, 0) }
        LogUtil.i(AppConfig.TAG, "$TAG gate ${guid.take(6)} ${o.verdict} ${o.reason ?: ""} ${o.kbps.toInt()} KB/s")
        if (o.bytes > 0) SpeedStore.put(guid, o.kbps)
        when (o.verdict) {
            GateVerdict.PASS -> GoldenBook.recordPass(p, o.kbps)
            GateVerdict.FAIL -> {
                GoldenBook.recordFail(p)
                if (guid !in manualGuids()) runCatching {
                    ZombieGuard.markZombie(p, when (o.reason) {
                        GateFail.DEAD_AFTER_CONNECT -> ZombieReason.DEAD_AFTER_CONNECT
                        GateFail.WHITELIST -> ZombieReason.WHITELIST
                        else -> ZombieReason.TIMEOUT // the probe just passed: a flaky line, not a dead server
                    })
                }
            }
            GateVerdict.SOFT -> {}
        }
        return Gate(o.verdict == GateVerdict.PASS, o.kbps, o.bytes + 20_000)
    }
}
