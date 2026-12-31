package com.v2ray.ang.automode.national

/** Traits used to rank and to seed archive entries. */
data class ConfigTraits(
    val starlinkIp: Boolean = false,
    val cdnFront: Boolean = false,
    val transport: String = "",
    val port: Int = 0,
    val dnstt: Boolean = false,
)

/** One config that survived a NATIONAL_ONLY / TIERED period. Beta(alpha, beta) tracks later survival. */
data class ArchiveEntry(
    val key: String,
    val fingerprint: String,
    val networkId: String,
    val state: NetworkState,
    val traits: ConfigTraits,
    val firstSeen: Long,
    val lastSeen: Long,
    val lastTested: Long = 0,
    val alpha: Double = 2.0,
    val beta: Double = 1.0,
    val failStreak: Int = 0,
    /** MCC+MNC of the SIM when the entry passed (a survivor on one carrier may be dead on another). */
    val carrier: String = "",
)

/** GOLDEN: hook for the GoldenBook branch (empty until it lands). WHITE_SNI: clean-IP / whitelisted-SNI variants of CDN-fronted configs. */
enum class Stage { ARCHIVE, GOLDEN, STARLINK, FEED, WHITE_SNI, NORMAL, DNSTT }

/** Pure policy for the national archive; storage (MMKV multi-process) is a thin layer on top. */
object NationalArchive {
    const val TTL_MS = 60L * 24 * 3600 * 1000
    const val MAX_ENTRIES = 200
    const val RETEST_EVERY_MS = 2L * 24 * 3600 * 1000
    const val DROP_AFTER_FAILS = 3
    const val RETEST_BUDGET_BYTES = 1_000_000

    fun shouldRecord(state: NetworkState, liveCheckPassed: Boolean) =
        liveCheckPassed && (state == NetworkState.NATIONAL_ONLY || state == NetworkState.TIERED)

    fun posteriorMean(e: ArchiveEntry) = e.alpha / (e.alpha + e.beta)

    /** Higher = keep/try first. Posterior mean plus small trait priors, minus age decay. */
    fun score(e: ArchiveEntry, now: Long): Double {
        val trait = (if (e.traits.starlinkIp) 0.10 else 0.0) + (if (e.traits.cdnFront) 0.05 else 0.0) +
            (if (e.traits.dnstt) 0.05 else 0.0)
        val ageDays = ((now - e.lastSeen).coerceAtLeast(0)) / 86_400_000.0
        return posteriorMean(e) + trait - 0.2 * (ageDays / 60.0)
    }

    /** Insert/update [fresh] (a passing config), drop expired, cap at [MAX_ENTRIES] evicting lowest score. */
    fun record(list: List<ArchiveEntry>, fresh: ArchiveEntry, now: Long): List<ArchiveEntry> {
        val old = list.firstOrNull { it.key == fresh.key }
        val merged = if (old == null) fresh else old.copy(
            fingerprint = fresh.fingerprint, networkId = fresh.networkId, state = fresh.state,
            traits = fresh.traits, lastSeen = now, alpha = old.alpha + 1, failStreak = 0,
            carrier = fresh.carrier.ifEmpty { old.carrier },
        )
        val all = list.filter { it.key != fresh.key } + merged
        return prune(all, now)
    }

    fun prune(list: List<ArchiveEntry>, now: Long): List<ArchiveEntry> {
        val live = list.filter { now - it.lastSeen <= TTL_MS }
        return if (live.size <= MAX_ENTRIES) live
        else live.sortedByDescending { score(it, now) }.take(MAX_ENTRIES)
    }

    fun dueForRetest(list: List<ArchiveEntry>, now: Long): List<ArchiveEntry> =
        list.filter { now - it.lastTested >= RETEST_EVERY_MS }.sortedBy { it.lastTested }

    /** Result of one cheap retest; null = dropped (unreachable 3 runs in a row). A pass also refreshes lastSeen (TTL). */
    fun applyRetest(e: ArchiveEntry, ok: Boolean, now: Long): ArchiveEntry? =
        if (ok) e.copy(alpha = e.alpha + 1, failStreak = 0, lastTested = now, lastSeen = now)
        else if (e.failStreak + 1 >= DROP_AFTER_FAILS) null
        else e.copy(beta = e.beta + 1, failStreak = e.failStreak + 1, lastTested = now)

    const val CARRIER_BONUS = 0.08
    const val NETWORK_BONUS = 0.04

    /** Best first. A survivor seen on the same carrier / same network ranks above an equal one elsewhere. */
    fun ranked(list: List<ArchiveEntry>, now: Long, carrier: String = "", networkId: String = ""): List<ArchiveEntry> =
        list.sortedByDescending {
            score(it, now) +
                (if (carrier.isNotEmpty() && it.carrier == carrier) CARRIER_BONUS else 0.0) +
                (if (networkId.isNotEmpty() && it.networkId == networkId) NETWORK_BONUS else 0.0)
        }

    /** The archive key is the app-wide canonical config key (same as dedupe and golden). */
    fun keyFor(p: com.v2ray.ang.dto.entities.ProfileItem): String = com.v2ray.ang.automode.store.ConfigKey.of(p)

    /** Seed prior for a config we never saw survive: only traits of past survivors count. */
    fun seedWorthy(t: ConfigTraits) = t.starlinkIp || t.dnstt || t.cdnFront

    fun seedEntry(key: String, fingerprint: String, traits: ConfigTraits, now: Long): ArchiveEntry? =
        if (!seedWorthy(traits)) null
        else ArchiveEntry(key, fingerprint, "seed", NetworkState.NATIONAL_ONLY, traits, now, now, alpha = 1.0, beta = 1.0)

    /** Order in which national mode tries sources. dnstt is always last. */
    fun stageOrder(state: NetworkState): List<Stage> = when (state) {
        NetworkState.NATIONAL_ONLY, NetworkState.TIERED ->
            listOf(Stage.ARCHIVE, Stage.GOLDEN, Stage.STARLINK, Stage.FEED, Stage.WHITE_SNI, Stage.NORMAL, Stage.DNSTT)
        NetworkState.TOTAL -> emptyList()
        else -> listOf(Stage.NORMAL)
    }
}
