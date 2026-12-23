package com.v2ray.ang.automode.health

import com.tencent.mmkv.MMKV
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.AutoModeHistory
import com.v2ray.ang.automode.SpeedProbe
import com.v2ray.ang.automode.VerifyTargets
import com.v2ray.ang.automode.store.BookBackend
import com.v2ray.ang.automode.store.MmkvBook
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.LogUtil

/** What the dashboard shows for one config: the last verdict with the figures behind it. */
data class HealthStatus(
    val verdict: Health, val rttMs: Long, val kbps: Double,
    val baseRttMs: Long, val baseKbps: Double, val at: Long,
    /** True when this BAD verdict made the app switch away from the config. */
    val switched: Boolean = false,
) {
    fun encode() = listOf(verdict.name, rttMs, kbps, baseRttMs, baseKbps, at, switched).joinToString("|")

    companion object {
        fun decode(s: String?): HealthStatus? {
            val f = s?.split("|") ?: return null
            if (f.size < 7) return null
            return HealthStatus(
                runCatching { Health.valueOf(f[0]) }.getOrNull() ?: return null,
                f[1].toLongOrNull() ?: 0, f[2].toDoubleOrNull() ?: 0.0, f[3].toLongOrNull() ?: 0,
                f[4].toDoubleOrNull() ?: 0.0, f[5].toLongOrNull() ?: 0, f[6].toBoolean(),
            )
        }
    }
}

/**
 * Connect-time health (flag pref_auto_v3_health): compares what a config does now with what it did
 * before, on the same network. Shared across processes through the same locked MmkvBook as ZombieGuard.
 */
object HealthGuard {
    private const val TAG = "V2rayV-Health"
    /** The live probe never takes longer than this. */
    const val CHECK_CAP_MS = 3_000L

    private val mm by lazy { MMKV.mmkvWithID("AUTO_MODE_HEALTH", MMKV.MULTI_PROCESS_MODE) }
    private val store by lazy {
        MmkvBook(object : BookBackend {
            override fun lock() = mm.lock()
            override fun unlock() = mm.unlock()
            override fun get(): String? = mm.decodeString("B")
            override fun put(s: String) { mm.encode("B", s) }
        })
    }

    fun enabled(): Boolean = runCatching { MmkvManager.decodeSettingsBool(AppConfig.PREF_AUTO_V3_HEALTH, true) }.getOrDefault(true)

    private fun net(): String = runCatching { AutoModeHistory.networkKey }.getOrDefault("unknown")

    private fun key(p: ProfileItem): String = com.v2ray.ang.automode.ZombieGuard.fingerprint(p)

    /**
     * The connect hook: [rttMs] = gate RTT of this connect, [kbps] = gate throughput (<= 0 when none).
     * Judges BEFORE the baseline moves, applies the policy, records posteriors and the dashboard status.
     */
    fun onConnect(guid: String, p: ProfileItem, rttMs: Long, kbps: Double): HealthBaseline.Outcome? {
        if (!enabled()) return null
        return runCatching { observe(guid, p, rttMs, kbps, probeOk = true, merge = true) }
            .onFailure { LogUtil.e(TAG, "onConnect failed", it as? Exception ?: Exception(it)) }.getOrNull()
    }

    private fun observe(guid: String, p: ProfileItem, rttMs: Long, kbps: Double, probeOk: Boolean, merge: Boolean): HealthBaseline.Outcome {
        val k = key(p)
        val n = net()
        var out: HealthBaseline.Outcome? = null
        store.update { raw ->
            val b = HealthBaseline().also { it.load(raw) }
            out = b.observe(k, n, rttMs, kbps, probeOk, merge)
            b.serialize()
        }
        val o = out!!
        when (o.verdict) {
            Health.DEGRADED -> AutoModeHistory.recordDegraded(guid)
            Health.BAD -> {
                AutoModeHistory.record(guid, false, 0, false)
                if (o.strikeHandoff) com.v2ray.ang.automode.ZombieGuard.markZombie(p, com.v2ray.ang.automode.ZombieReason.FLAKY)
            }
            else -> {}
        }
        val st = HealthStatus(
            o.verdict, rttMs, kbps, o.before?.rttMs?.toLong() ?: 0, o.before?.kbps ?: 0.0,
            System.currentTimeMillis(), switched = o.verdict == Health.BAD,
        )
        runCatching { mm.encode("S:$guid", st.encode()) }
        LogUtil.i(TAG, "${guid.take(6)} ${o.verdict} rtt=$rttMs kbps=${kbps.toInt()} base=${st.baseRttMs}/${st.baseKbps.toInt()} handoff=${o.strikeHandoff}")
        return o
    }

    /** Last status for the dashboard, or null. */
    fun status(guid: String?): HealthStatus? = guid?.let { runCatching { HealthStatus.decode(mm.decodeString("S:$it")) }.getOrNull() }

    /** Demoted-lite (a DEGRADED connect in the last 6 h on this network): rank after clean candidates. */
    fun isDemotedLite(p: ProfileItem): Boolean {
        if (!enabled()) return false
        return runCatching { HealthBaseline().also { it.load(store.read()) }.isDemotedLite(key(p), net()) }.getOrDefault(false)
    }

    /**
     * While connected (for the supervisor / LiveGuard): one capped probe through the tunnel judged against
     * the baseline. Never merges into the baseline (a tunnel fetch is not the same measure as the gate RTT);
     * only records the status. [kbps] is a speed sample the caller already has (<= 0 = none). The caller
     * switches on BAD (LiveGuard.fail).
     */
    fun checkNow(kbps: Double = 0.0): Health {
        if (!enabled()) return Health.UNKNOWN
        val guid = MmkvManager.getSelectServer() ?: return Health.UNKNOWN
        val p = MmkvManager.decodeServerConfig(guid) ?: return Health.UNKNOWN
        val r = SpeedProbe.download(VerifyTargets.GLOBAL[0], SpeedProbe.localProxy(), maxBytes = 1024, maxMs = CHECK_CAP_MS)
        val ok = r.httpCode in 200..399 && r.ttfbMs > 0
        return runCatching { observe(guid, p, if (ok) r.ttfbMs else 0, kbps, ok, merge = false).verdict }.getOrDefault(Health.UNKNOWN)
    }
}
