package com.v2ray.ang.automode.national

import com.v2ray.ang.automode.store.MmkvBook
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.util.JsonUtil

/**
 * Everything national mode persists, as ONE JSON blob in a locked multi-process MMKV file (via [MmkvBook]):
 * the archive entries, the config of each entry (the archive logic itself stores no configs), clean Cloudflare
 * IPs that worked per network, and the best resolvers per network.
 */
data class NationalBookData(
    var entries: List<ArchiveEntry> = emptyList(),
    var profiles: Map<String, ProfileItem> = emptyMap(),
    var cfIps: Map<String, List<String>> = emptyMap(),
    var resolvers: String = "",
    /** Raw imported DNS-tunnel endpoints (dnstt:// links or JSON profiles); parsed with [DnsTunnel.parse]. */
    var tunnels: List<String> = emptyList(),
)

/** Pure transforms over [NationalBookData]; [NationalStore] applies them under the inter-process lock. */
object NationalBook {
    const val MAX_CF_IPS_PER_NET = 8
    const val MAX_NETS = 10

    fun parse(s: String): NationalBookData =
        if (s.isBlank()) NationalBookData() else JsonUtil.fromJsonSafe(s, NationalBookData::class.java) ?: NationalBookData()

    fun encode(d: NationalBookData): String = JsonUtil.toJson(d)

    /** A config passed the national gate while the network was TIERED / NATIONAL_ONLY / TOTAL. */
    fun record(
        d: NationalBookData, key: String, fingerprint: String, p: ProfileItem,
        networkId: String, state: NetworkState, carrier: String, now: Long,
    ): NationalBookData {
        val fresh = ArchiveEntry(key, fingerprint, networkId, state, NationalLadder.traitsOf(p), now, now, carrier = carrier)
        val entries = NationalArchive.record(d.entries, fresh, now)
        val keep = entries.map { it.key }.toSet()
        return d.copy(entries = entries, profiles = (d.profiles + (key to p)).filterKeys { it in keep })
    }

    /** Result of a cheap retest. A dropped entry also loses its stored config. */
    fun retest(d: NationalBookData, key: String, ok: Boolean, now: Long): NationalBookData {
        val e = d.entries.firstOrNull { it.key == key } ?: return d
        val next = NationalArchive.applyRetest(e, ok, now)
        val entries = d.entries.filter { it.key != key } + listOfNotNull(next)
        return d.copy(entries = entries, profiles = if (next == null) d.profiles - key else d.profiles)
    }

    fun cfIps(d: NationalBookData, network: String): List<String> = d.cfIps[network].orEmpty()

    /** A clean Cloudflare IP that carried a passing white-SNI variant on [network]; newest first. */
    fun learnCfIp(d: NationalBookData, network: String, ip: String): NationalBookData {
        val list = (listOf(ip) + cfIps(d, network).filter { it != ip }).take(MAX_CF_IPS_PER_NET)
        val m = LinkedHashMap(d.cfIps)
        m.remove(network)
        m[network] = list
        while (m.size > MAX_NETS) m.remove(m.keys.first())
        return d.copy(cfIps = m)
    }

    fun resolverBook(d: NationalBookData): Map<String, List<String>> = ResolverRanking.decodeBook(d.resolvers)

    fun withResolvers(d: NationalBookData, network: String, results: List<ResolverResult>): NationalBookData =
        d.copy(resolvers = ResolverRanking.encodeBook(ResolverRanking.remember(resolverBook(d), network, results)))
}

/** Thin storage layer: every write is a locked read-merge-write on the shared file. */
object NationalTunnels {
    const val MAX = 6

    fun add(d: NationalBookData, raw: String): NationalBookData {
        val t = raw.trim()
        if (DnsTunnel.parse(t) == null) return d
        return d.copy(tunnels = (listOf(t) + d.tunnels.filter { it != t }).take(MAX))
    }

    fun endpoints(d: NationalBookData): List<DnsTunnelEndpoint> = d.tunnels.mapNotNull { DnsTunnel.parse(it) }
}

class NationalStore(private val book: MmkvBook) {
    fun data(): NationalBookData = NationalBook.parse(book.read())

    fun mutate(f: (NationalBookData) -> NationalBookData) {
        book.update { raw -> NationalBook.encode(f(NationalBook.parse(raw))) }
    }
}
