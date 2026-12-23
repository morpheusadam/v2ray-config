package com.v2ray.ang.ui.dashboard

import java.net.Inet4Address
import java.net.NetworkInterface

/**
 * Choosing the address another device should type in to use this phone's connection.
 *
 * A phone has many interfaces and most of them are useless to a neighbour: the mobile-data
 * one, the VPN's own tun, loopback. What matters is the one the neighbour can actually
 * reach — the hotspot the phone is hosting, or the Wi-Fi it has joined.
 */
object ShareAddress {

    /** One IPv4 address on one interface, already reduced to plain values so it can be tested. */
    data class Candidate(val ifaceName: String, val address: String, val isUp: Boolean = true)

    /** Hotspot first (the neighbour is on it), then Wi-Fi, then cable/USB tethering. */
    private fun rank(name: String): Int {
        val n = name.lowercase()
        return when {
            n.startsWith("ap") || n.startsWith("swlan") || n.startsWith("softap") -> 0
            n.startsWith("wlan") || n.startsWith("wifi") -> 1
            n.startsWith("rndis") || n.startsWith("eth") || n.startsWith("usb") -> 2
            else -> -1
        }
    }

    /** RFC 1918 private ranges: the only ones a LAN neighbour can be on. */
    fun isPrivateLan(address: String): Boolean {
        val p = address.split(".").mapNotNull { it.toIntOrNull() }
        if (p.size != 4 || p.any { it !in 0..255 }) return false
        return p[0] == 10 ||
            (p[0] == 172 && p[1] in 16..31) ||
            (p[0] == 192 && p[1] == 168)
    }

    fun pick(candidates: List<Candidate>): String? =
        candidates
            .filter { it.isUp && rank(it.ifaceName) >= 0 && isPrivateLan(it.address) }
            .minByOrNull { rank(it.ifaceName) }
            ?.address

    /** What the QR code carries: a scheme every proxy client and OS settings page understands. */
    fun proxyUri(ip: String, port: Int): String = "socks5://$ip:$port"

    /** Reads the live interfaces. Never throws: no address is a normal answer. */
    fun current(): String? = runCatching {
        val found = mutableListOf<Candidate>()
        for (nif in NetworkInterface.getNetworkInterfaces().toList()) {
            for (addr in nif.inetAddresses.toList()) {
                if (addr is Inet4Address && !addr.isLoopbackAddress) {
                    found += Candidate(nif.name, addr.hostAddress.orEmpty(), nif.isUp)
                }
            }
        }
        pick(found)
    }.getOrNull()
}
