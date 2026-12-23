package com.v2ray.ang.automode.national

import com.v2ray.ang.dto.entities.ProfileItem

/**
 * DNS-tunnel stage (pure parts). The last resort when only UDP/53 still gets out.
 *  - XDNS: native in the bundled Xray core (finalmask "xdns" on a UDP/kcp outbound). Fully wired.
 *  - DNSTT: libdnstt.so child process behind a local port. Interface + schema only, behind
 *    `pref_national_dnstt` (default off). TODO: ship the binary and implement [DnsttBackend].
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

    // ---- dnstt (behind pref_national_dnstt, default off; TODO: bundle libdnstt.so) ----

    /** What a dnstt child process needs. argv follows the upstream dnstt-client CLI. */
    data class DnsttPlan(val domain: String, val pubKey: String, val resolver: String, val localPort: Int) {
        fun argv(binary: String): List<String> =
            listOf(binary, "-udp", withPort(resolver), "-pubkey", pubKey, domain, "127.0.0.1:$localPort")
    }

    /** The inner outbound re-pointed at the local dnstt listener (the tunnel server forwards to the real inbound). */
    fun dnsttProfile(inner: ProfileItem, plan: DnsttPlan): ProfileItem =
        inner.copy(server = "127.0.0.1", serverPort = plan.localPort.toString(), remarks = "${inner.remarks} [dnstt]")

    /** Process side of dnstt. The default is a no-op until the binary is bundled. */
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
