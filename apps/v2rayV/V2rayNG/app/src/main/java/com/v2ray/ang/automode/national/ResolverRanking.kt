package com.v2ray.ang.automode.national

enum class ResolverKind { CARRIER, SYSTEM, DOMESTIC, PUBLIC }

/** Result of one tiny TXT probe through a resolver towards the tunnel domain. */
data class ResolverResult(
    val addr: String,
    val kind: ResolverKind,
    val ok: Boolean,
    val rttMs: Long,
    val txtBytes: Int = 0,
)

/** Pure resolver policy for the DNS-tunnel stage: who to probe, how to rank, what to keep per network. */
object ResolverRanking {
    /** Resolvers kept per network. */
    const val KEEP = 3
    private const val MAX_NETWORKS = 10

    val PUBLIC = listOf("8.8.8.8", "1.1.1.1", "9.9.9.9", "149.112.112.112")

    /** Iranian domestic resolvers: TCI, Shecan, Electro, Radar. They often stay up when foreign ones are cut. */
    val DOMESTIC = listOf(
        "217.218.127.127", "217.218.155.155", "178.22.122.100", "185.51.200.2",
        "78.157.42.100", "78.157.42.101", "10.202.10.10", "10.202.10.11",
    )

    private fun priority(k: ResolverKind) = when (k) {
        ResolverKind.CARRIER -> 0
        ResolverKind.SYSTEM -> 1
        ResolverKind.DOMESTIC -> 2
        ResolverKind.PUBLIC -> 3
    }

    /** Working resolvers first; then carrier > system > domestic > public; then faster. */
    fun rank(results: List<ResolverResult>): List<ResolverResult> =
        results.sortedWith(compareBy<ResolverResult>({ !it.ok }, { priority(it.kind) }, { it.rttMs }))

    fun top(results: List<ResolverResult>, n: Int = KEEP): List<ResolverResult> =
        rank(results).filter { it.ok }.distinctBy { it.addr }.take(n)

    /** What to scan: the network's own DNS first, then (domestic list on Iranian carriers) then public. Deduped. */
    fun candidates(
        carrierDns: List<String>,
        systemDns: List<String>,
        includeDomestic: Boolean,
    ): List<Pair<String, ResolverKind>> {
        val out = LinkedHashMap<String, ResolverKind>()
        carrierDns.forEach { out.putIfAbsent(it, ResolverKind.CARRIER) }
        systemDns.forEach { out.putIfAbsent(it, ResolverKind.SYSTEM) }
        if (includeDomestic) DOMESTIC.forEach { out.putIfAbsent(it, ResolverKind.DOMESTIC) }
        PUBLIC.forEach { out.putIfAbsent(it, ResolverKind.PUBLIC) }
        return out.map { it.key to it.value }
    }

    /** Book: one line per network, "net<TAB>addr,addr,addr". */
    fun encodeBook(book: Map<String, List<String>>): String =
        book.entries.joinToString("\n") { (k, v) -> "${k.replace('\t', ' ').replace('\n', ' ')}\t${v.joinToString(",")}" }

    fun decodeBook(s: String): Map<String, List<String>> {
        val out = LinkedHashMap<String, List<String>>()
        for (line in s.lines()) {
            val i = line.indexOf('\t')
            if (i <= 0) continue
            val addrs = line.substring(i + 1).split(',').map { it.trim() }.filter { it.isNotEmpty() }
            if (addrs.isNotEmpty()) out[line.substring(0, i)] = addrs
        }
        return out
    }

    /** Remember the best [KEEP] working resolvers for [network]; oldest networks fall off past [MAX_NETWORKS]. */
    fun remember(book: Map<String, List<String>>, network: String, results: List<ResolverResult>): Map<String, List<String>> {
        val best = top(results).map { it.addr }
        if (best.isEmpty()) return book
        val out = LinkedHashMap(book)
        out.remove(network)
        out[network] = best
        while (out.size > MAX_NETWORKS) out.remove(out.keys.first())
        return out
    }
}
