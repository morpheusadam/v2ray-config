package com.v2ray.ang.automode.national

/** What kind of internet the phone currently sits on (Iran "national internet" taxonomy). */
enum class NetworkState {
    /** Foreign and domestic both fine. */
    OPEN,
    /** Foreign reachable at IP level but sites/DNS are blocked or poisoned: a proxy helps. */
    FILTERED,
    /** Only an allowlist of foreign services answers (white SIM / tiered internet). */
    TIERED,
    /** Domestic works, every foreign path is cut. */
    NATIONAL_ONLY,
    /** Nothing answers at all. */
    TOTAL;

    /** A cut: ordinary foreign sites are gone. */
    val cut: Boolean get() = this == NATIONAL_ONLY || this == TIERED || this == TOTAL
}

/**
 * Which kind of foreign endpoint: ALLOW = usually allowlisted (Google, GitHub), BLOCK = usually filtered (Telegram,
 * Instagram), PLAIN = ordinary sites nobody filters and nobody allowlists. When every PLAIN one is gone, it is a cut.
 */
enum class ForeignKind { ALLOW, BLOCK, PLAIN }

data class ForeignProbe(val host: String, val kind: ForeignKind, val ok: Boolean)
data class DomesticProbe(val host: String, val ok: Boolean)
data class TcpProbe(val ip: String, val port: Int, val ok: Boolean)

/** Raw probe results; every list may be empty (then that signal is ignored). */
data class ProbeResults(
    val foreign: List<ForeignProbe> = emptyList(),
    val domestic: List<DomesticProbe> = emptyList(),
    /** Foreign name resolved by the system DNS to a plausible public address. null = not tested. */
    val systemDnsOk: Boolean? = null,
    /** Same name answered by a known public resolver over UDP/53. null = not tested. */
    val publicDnsUdpOk: Boolean? = null,
    val tcp: List<TcpProbe> = emptyList(),
)

data class NetworkVerdict(
    val state: NetworkState,
    /** System DNS fails/lies while a public resolver answers: DNS poisoning, a resolver switch may already help. */
    val dnsPoisoned: Boolean,
    /** UDP/53 reaches a public resolver: a DNS tunnel (dnstt) is possible even if everything else is cut. */
    val dnsTunnelViable: Boolean,
)
