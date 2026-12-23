package com.v2ray.ang.automode.national

import com.v2ray.ang.automode.StaticDeny
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType

/**
 * White-SNI stage (pure). Under tiered/national filtering a CDN-fronted config can still work when its dial
 * address is a clean Cloudflare IP (the DPI keys on SNI/IP, not on the host header) or when the TLS SNI is a
 * domain the filter whitelists. Two variant families:
 *  - CLEAN_IP: address = clean CF IP, SNI and Host header kept (cert still matches).
 *  - SNI_SWAP: address = clean CF IP, SNI = whitelisted domain, Host header kept (cert will not match: insecure).
 */
object WhiteSni {
    enum class Kind { CLEAN_IP, SNI_SWAP }

    data class Variant(val kind: Kind, val profile: ProfileItem, val label: String)

    private val CDN_TRANSPORTS = setOf("ws", "xhttp", "splithttp", "grpc", "httpupgrade")
    private val CF_HTTPS_PORTS = setOf(443, 2053, 2083, 2087, 2096, 8443)

    /** Small built-in sample of Cloudflare anycast IPs (all inside CF ranges; asserted by a unit test). */
    val CF_SAMPLE: List<String> = listOf(
        "104.16.132.229", "104.17.64.1", "104.18.2.161", "104.19.229.21", "104.21.0.1",
        "172.64.80.1", "172.65.32.248", "172.66.40.1", "172.67.0.1",
        "162.159.140.1", "162.158.0.1", "188.114.96.1", "188.114.97.1", "188.114.98.1", "188.114.99.1",
        "141.101.120.1", "108.162.193.1", "198.41.200.1", "173.245.58.1", "190.93.245.1",
    )

    /** Domains that are usually reachable under whitelisting and sit on Cloudflare. */
    val WHITE_SNIS: List<String> = listOf(
        "hcaptcha.com", "challenges.cloudflare.com", "cdnjs.cloudflare.com", "www.cloudflare.com", "www.hcaptcha.com",
    )

    private fun clean(s: String?) = s?.trim().orEmpty()

    /** The domain the CDN routes on: Host header, else SNI, else the server when it is a domain. */
    fun frontDomain(p: ProfileItem): String? =
        listOf(p.host, p.sni, p.server).map { clean(it) }
            .firstOrNull { it.isNotEmpty() && !it.contains(',') && StaticDeny.ipv4(it) == null }

    fun isCdnFronted(p: ProfileItem): Boolean {
        if (p.configType != EConfigType.VLESS && p.configType != EConfigType.VMESS && p.configType != EConfigType.TROJAN) return false
        if (p.security?.lowercase() != "tls") return false
        val port = p.serverPort?.toIntOrNull() ?: return false
        val server = clean(p.server)
        if (server.isEmpty() || frontDomain(p) == null) return false
        val serverIsIp = StaticDeny.ipv4(server) != null
        if (serverIsIp && !StaticDeny.isCloudflare(server)) return false
        val transportOk = p.network?.lowercase() in CDN_TRANSPORTS && port in CF_HTTPS_PORTS
        val behindCf = port == 443 && StaticDeny.isCloudflare(server)
        return transportOk || behindCf
    }

    /** [learned] first (they worked on this network before), then the built-in sample rotated by [seed]. */
    fun ipPool(learned: List<String>, seed: Int): List<String> {
        val rot = if (CF_SAMPLE.isEmpty()) CF_SAMPLE else {
            val k = Math.floorMod(seed, CF_SAMPLE.size)
            CF_SAMPLE.drop(k) + CF_SAMPLE.take(k)
        }
        return (learned + rot).filter { StaticDeny.ipv4(it) != null }.distinct()
    }

    fun cleanIpVariants(p: ProfileItem, ips: List<String>, max: Int): List<Variant> {
        val front = frontDomain(p) ?: return emptyList()
        return ips.filter { it != clean(p.server) }.take(max).map { ip ->
            Variant(
                Kind.CLEAN_IP,
                p.copy(
                    server = ip,
                    sni = clean(p.sni).ifEmpty { front },
                    host = clean(p.host).ifEmpty { front },
                    remarks = "${p.remarks} [wip $ip]",
                ),
                "ip:$ip",
            )
        }
    }

    fun sniSwapVariants(p: ProfileItem, ips: List<String>, snis: List<String>, max: Int): List<Variant> {
        val front = frontDomain(p) ?: return emptyList()
        val out = ArrayList<Variant>()
        val pool = ips.filter { it != clean(p.server) }
        var i = 0
        for (ip in pool) {
            if (out.size >= max || snis.isEmpty()) break
            val sni = snis[i % snis.size]; i++
            out += Variant(
                Kind.SNI_SWAP,
                p.copy(
                    server = ip, sni = sni, host = clean(p.host).ifEmpty { front }, insecure = true,
                    remarks = "${p.remarks} [wsni $sni]",
                ),
                "sni:$sni@$ip",
            )
        }
        return out
    }

    /** Up to [max] variants for one config: two thirds clean-IP, the rest SNI swaps (distinct IPs). */
    fun variants(p: ProfileItem, learned: List<String>, seed: Int, max: Int = 4): List<Variant> {
        if (!isCdnFronted(p)) return emptyList()
        val ips = ipPool(learned, seed)
        val nClean = ((max * 2) / 3).coerceAtLeast(1)
        val clean = cleanIpVariants(p, ips, nClean)
        val swapIps = ips.drop(clean.size)
        return clean + sniSwapVariants(p, swapIps, WHITE_SNIS, max - clean.size)
    }
}
