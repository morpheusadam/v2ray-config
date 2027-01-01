package com.v2ray.ang.automode.national

import com.v2ray.ang.dto.entities.ProfileItem

/** One thing to try: a ready-to-gate profile plus where it came from. */
data class NationalCandidate(
    val stage: Stage,
    val profile: ProfileItem,
    val label: String,
    /** Archive key when it came from the archive (so a failed retry can be scored). */
    val archiveKey: String? = null,
)

/** Pure candidate construction for the national connect ladder. */
object NationalLadder {
    const val ARCHIVE_MAX = 12
    const val WHITE_BASES = 4
    const val WHITE_PER_BASE = 4

    fun traitsOf(p: ProfileItem): ConfigTraits = ConfigTraits(
        starlinkIp = isStarlinkProfile(p),
        cdnFront = WhiteSni.isCdnFronted(p),
        transport = p.network.orEmpty().lowercase(),
        port = p.serverPort?.toIntOrNull() ?: 0,
        dnstt = false,
    )

    fun isStarlinkProfile(p: ProfileItem): Boolean = p.server?.let { StarlinkRanges.isStarlink(it.trim()) } == true

    fun archiveCandidates(
        entries: List<ArchiveEntry>,
        profiles: Map<String, ProfileItem>,
        now: Long,
        carrier: String,
        networkId: String,
        max: Int = ARCHIVE_MAX,
    ): List<NationalCandidate> =
        NationalArchive.ranked(entries, now, carrier, networkId)
            .mapNotNull { e -> profiles[e.key]?.let { NationalCandidate(Stage.ARCHIVE, it, "archive:${e.key.take(8)}", e.key) } }
            .take(max)

    fun whiteSniCandidates(
        pool: List<ProfileItem>,
        learnedIps: List<String>,
        seed: Int,
        keyOf: (ProfileItem) -> String,
        bases: Int = WHITE_BASES,
        perBase: Int = WHITE_PER_BASE,
    ): List<NationalCandidate> {
        val picked = pool.filter { WhiteSni.isCdnFronted(it) }.distinctBy { keyOf(it) }.take(bases)
        val perBaseLists = picked.map { b -> WhiteSni.variants(b, learnedIps, seed, perBase).map {
            NationalCandidate(Stage.WHITE_SNI, it.profile, "white:${it.label}")
        } }
        // Round-robin so one base config does not eat the whole stage budget.
        val out = ArrayList<NationalCandidate>()
        var i = 0
        while (perBaseLists.any { i < it.size }) {
            perBaseLists.forEach { l -> if (i < l.size) out += l[i] }
            i++
        }
        return out
    }
}
