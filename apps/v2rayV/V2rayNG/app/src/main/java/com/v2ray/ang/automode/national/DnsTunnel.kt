package com.v2ray.ang.automode.national

import com.v2ray.ang.dto.entities.ProfileItem

/**
 * DNS-tunnel stage (pure parts). The last resort when only UDP/53 still gets out.
 *  - XDNS: native in the bundled Xray core (finalmask "xdns" on a UDP/kcp outbound). Fully wired.
 *  - DNSTT: PRIMARY. Bundled standalone dnstt-client (libdnstt.so, CC0) run as a child process by
 *    DnsttProcessBackend behind a local port; flag `pref_national_dnstt` (default ON). XDNS is the fallback.
 * The endpoint (tunnel domain + inner outbound) always comes from an imported entry; nothing is hardcoded.
 */
enum class TunnelKind { XDNS, DNSTT }

/**
 * [domain] is the delegated tunnel zone; [pubKey] is only used by dnstt; [innerLink] is the share link of the
 * outbound that rides the tunnel (for XDNS typically vless over kcp); [resolvers] are optional pinned resolvers.
 */
data class DnsTunnelEndpoint(
    val kind: TunnelKind,
    val domain: String,
    val pubKey: String = "",
    val innerLink: String = "",
    val resolvers: List<String> = emptyList(),
    val name: String = "",
)

object DnsTunnel {
    private val DOMAIN_RE = Regex("^(?=.{3,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,63}$")
    private val RESOLVER_RE = Regex("^[0-9a-fA-F.:\\[\\]]{3,45}(:\\d{1,5})?$")

    fun validDomain(d: String) = DOMAIN_RE.matches(d.trim().lowercase())

    private fun cleanResolvers(l: List<String>) = l.map { it.trim() }.filter { RESOLVER_RE.matches(it) }

    /**
     * Accepts `dnstt://PUBKEY@domain?inner=<urlencoded share link>&resolvers=ip,ip#name` and the JSON profile
     * `{"type":"xdns"|"dnstt","domain":"..","pubkey":"..","inner":"vless://..","resolvers":["1.1.1.1"],"name":".."}`.
     * Returns null when invalid (bad domain, missing pubkey for dnstt, unknown type).
     */
    fun parse(text: String): DnsTunnelEndpoint? {
        val t = text.trim()
        return if (t.startsWith("{")) parseJson(t) else if (t.startsWith("dnstt://")) parseLink(t) else null
    }

    private fun parseLink(t: String): DnsTunnelEndpoint? {
        val rest = t.removePrefix("dnstt://")
        val name = rest.substringAfter('#', "").let { java.net.URLDecoder.decode(it, "UTF-8") }
        val main = rest.substringBefore('#')
        val auth = main.substringBefore('?').substringBefore('/')
        val query = main.substringAfter('?', "")
        val pub = auth.substringBefore('@', "")
        val domain = auth.substringAfter('@').trim().lowercase()
        if (pub.isEmpty() || !validDomain(domain)) return null
        val q = query.split('&').filter { it.contains('=') }
            .associate { it.substringBefore('=') to java.net.URLDecoder.decode(it.substringAfter('='), "UTF-8") }
        val kind = if (q["kind"]?.lowercase() == "xdns") TunnelKind.XDNS else TunnelKind.DNSTT
        return DnsTunnelEndpoint(
            kind, domain, pub, q["inner"].orEmpty(),
            cleanResolvers(q["resolvers"].orEmpty().split(',')), name,
        )
    }

    private fun parseJson(t: String): DnsTunnelEndpoint? = try {
        val o = com.v2ray.ang.util.JsonUtil.parseString(t) ?: return null
        fun s(k: String) = if (o.has(k) && !o.get(k).isJsonNull) o.get(k).asString else ""
        val kind = when (s("type").lowercase()) { "xdns" -> TunnelKind.XDNS; "dnstt" -> TunnelKind.DNSTT; else -> return null }
        val domain = s("domain").trim().lowercase()
        val pub = s("pubkey")
        if (!validDomain(domain) || (kind == TunnelKind.DNSTT && pub.isEmpty())) null
        else {
            val rs = if (o.has("resolvers") && o.get("resolvers").isJsonArray)
                o.getAsJsonArray("resolvers").map { it.asString } else emptyList()
            DnsTunnelEndpoint(kind, domain, pub, s("inner"), cleanResolvers(rs), s("name"))
        }
    } catch (_: Throwable) { null }

    /** Resolver "ip" / "ip:port" / "[v6]:port" to "host:port" (port 53 when missing). */
    fun withPort(addr: String): String {
        val a = addr.trim().removePrefix("udp://")
        return if (a.startsWith("[")) (if (a.contains("]:")) a else "$a:53")
        else if (a.count { it == ':' } == 1) a else if (a.contains(':')) "[$a]:53" else "$a:53"
    }

    /**
     * Xray `finalmask` JSON for the bundled core (xray-core 1.260327.1: finalmask/xdns, no alphabet field).
     * Shape (verified against Xray 26.12.22; XDNS resolvers are objects with `addrs`, a bare "ip:port" means UDP).
     */
    fun xdnsFinalMask(domain: String, resolvers: List<String>): String {
        require(validDomain(domain)) { "bad tunnel domain" }
        val addrs = resolvers.map { withPort(it) }.joinToString(",") { "\"" + it.replace("\"", "") + "\"" }
        return "{\"udp\":[{\"type\":\"xdns\",\"settings\":{\"domains\":[{\"names\":[\"${domain.trim().lowercase()}\"]}]," +
            "\"resolvers\":[{\"addrs\":[$addrs]}]}}]}"
    }

    /** The inner outbound with the XDNS mask applied; it is then gated and published like any config. */
    fun xdnsProfile(inner: ProfileItem, ep: DnsTunnelEndpoint, resolvers: List<String>): ProfileItem? {
        if (resolvers.isEmpty()) return null
        return inner.copy(finalMask = xdnsFinalMask(ep.domain, resolvers), remarks = "${inner.remarks} [xdns]")
    }

    // ---- dnstt: bundled standalone Go client (libdnstt.so), driven by DnsttProcessBackend ----

    const val DNSTT_PREFERRED_PORT = 17053
    const val DNSTT_RESOLVERS = 3
    private val PUBKEY_RE = Regex("^[0-9a-fA-F]{64}$")

    /** dnstt needs a 32-byte Noise public key as 64 hex digits. */
    fun validPubKey(k: String) = PUBKEY_RE.matches(k.trim())

    /**
     * Resolver flag for the dnstt CLI: `https://..` is DoH, `tls://host[:853]` / `dot://host[:853]` is DoT,
     * anything else (`ip`, `ip:port`, `udp://ip`) is plain UDP (port 53 when missing).
     */
    fun resolverArgs(resolver: String): List<String> {
        val a = resolver.trim()
        val l = a.lowercase()
        return when {
            l.startsWith("https://") -> listOf("-doh", a)
            l.startsWith("tls://") || l.startsWith("dot://") -> {
                val hp = a.substringAfter("://")
                listOf("-dot", if (hp.startsWith("[")) (if (hp.contains("]:")) hp else "$hp:853")
                    else if (hp.contains(':')) hp else "$hp:853")
            }
            else -> listOf("-udp", withPort(a))
        }
    }

    /** What a dnstt child process needs. argv follows the upstream dnstt-client CLI. */
    data class DnsttPlan(val domain: String, val pubKey: String, val resolver: String, val localPort: Int) {
        fun argv(binary: String): List<String> =
            listOf(binary) + resolverArgs(resolver) + listOf("-pubkey", pubKey, domain, "127.0.0.1:$localPort")
    }

    /**
     * Endpoint order for the DNS-tunnel stage: dnstt first (fast), XDNS as the fallback. dnstt endpoints are
     * dropped when dnstt is off or its binary is missing; the order inside each kind is kept.
     */
    fun orderEndpoints(eps: List<DnsTunnelEndpoint>, dnsttUsable: Boolean): List<DnsTunnelEndpoint> {
        val d = if (dnsttUsable) eps.filter { it.kind == TunnelKind.DNSTT } else emptyList()
        return d + eps.filter { it.kind == TunnelKind.XDNS }
    }

    /**
     * Local port for the dnstt listener: [preferred] when free, else random high ports, else -1.
     * [isFree] and [random] are injectable for tests.
     */
    fun pickPort(
        preferred: Int = DNSTT_PREFERRED_PORT,
        isFree: (Int) -> Boolean = ::loopbackFree,
        random: () -> Int = { 20000 + java.util.concurrent.ThreadLocalRandom.current().nextInt(30000) },
        tries: Int = 8,
    ): Int {
        if (isFree(preferred)) return preferred
        repeat(tries) { val p = random(); if (p != preferred && isFree(p)) return p }
        return -1
    }

    private fun loopbackFree(port: Int): Boolean = try {
        java.net.ServerSocket(port, 1, java.net.InetAddress.getByName("127.0.0.1")).use { true }
    } catch (_: Throwable) { false }

    /** The inner outbound re-pointed at the local dnstt listener (the tunnel server forwards to the real inbound). */
    fun dnsttProfile(inner: ProfileItem, plan: DnsttPlan): ProfileItem =
        inner.copy(server = "127.0.0.1", serverPort = plan.localPort.toString(), remarks = "${inner.remarks} [dnstt]")

    /**
     * Xray socks outbound to the dnstt listener, for entries whose tunnel server forwards to a SOCKS5 proxy.
     * [creds] ("user:pass", optional) is the proxy's own login.
     */
    fun dnsttSocksProfile(plan: DnsttPlan, name: String = "", creds: Pair<String, String>? = null): ProfileItem =
        ProfileItem.create(com.v2ray.ang.enums.EConfigType.SOCKS).also {
            it.remarks = "${name.ifBlank { plan.domain }} [dnstt-socks]"
            it.server = "127.0.0.1"
            it.serverPort = plan.localPort.toString()
            it.username = creds?.first
            it.password = creds?.second
        }

    /** Process side of dnstt. [NoDnsttBackend] is used when the binary is missing. */
    interface DnsttBackend {
        val available: Boolean
        fun start(plan: DnsttPlan): Boolean
        fun stop()
    }

    object NoDnsttBackend : DnsttBackend {
        override val available = false
        override fun start(plan: DnsttPlan) = false
        override fun stop() {}
    }
}
