package com.v2ray.ang.automode.national

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URL
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Runs every probe in parallel, OUTSIDE the VPN (bound to the underlying non-VPN network when one exists,
 * Proxy.NO_PROXY otherwise, like LineBaseline), within [TOTAL_MS] overall. Blocking: call off the main thread.
 */
object NetworkStateProbe {
    const val TOTAL_MS = 3000L
    private const val PLAIN_MS = 1500L

    /** Probes start this far apart: a small home modem drops everything when twenty connections open at once. */
    private const val GAP_MS = 80L
    private const val PER_PROBE_MS = 2500

    val FOREIGN = listOf(
        "https://connectivitycheck.gstatic.com/generate_204" to ForeignKind.ALLOW,
        "https://www.google.com/generate_204" to ForeignKind.ALLOW,
        "https://cp.cloudflare.com/generate_204" to ForeignKind.ALLOW,
        "https://api.telegram.org/" to ForeignKind.BLOCK,
        "https://www.instagram.com/" to ForeignKind.BLOCK,
        "https://www.debian.org/" to ForeignKind.PLAIN,
        "https://example.com/" to ForeignKind.PLAIN,
        "https://www.kernel.org/" to ForeignKind.PLAIN,
    )
    val DOMESTIC = listOf("https://www.aparat.com/", "https://www.digikala.com/", "https://dl2.soft98.ir/")
    const val DNS_NAME = "www.wikipedia.org"
    val PUBLIC_DNS = listOf("1.1.1.1", "8.8.8.8", "9.9.9.9")
    val TCP_IPS = listOf("1.1.1.1" to 443, "8.8.8.8" to 443, "9.9.9.9" to 443)

    fun run(context: Context): ProbeResults {
        val net = underlyingNetwork(context)
        val pool = Executors.newCachedThreadPool()
        try {
            var n = 0
            fun <T> go(f: () -> T): java.util.concurrent.Future<T> = (GAP_MS * n++).let { wait -> pool.submit(Callable { Thread.sleep(wait); f() }) }
            val fT = FOREIGN.map { (u, k) -> go { ForeignProbe(hostOf(u), k, http(net, u, true)) } }
            val dT = DOMESTIC.map { u -> go { DomesticProbe(hostOf(u), http(net, u, false)) } }
            val sysT = go { systemDns(net) }
            val pubT = PUBLIC_DNS.map { s -> go { publicDns(net, s) } }
            val tcpT = TCP_IPS.map { (ip, port) -> go { TcpProbe(ip, port, tcp(net, ip, port)) } }
            val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(TOTAL_MS)
            fun <T> get(f: java.util.concurrent.Future<T>): T? = runCatching {
                f.get((deadline - System.nanoTime()).coerceAtLeast(1), TimeUnit.NANOSECONDS)
            }.getOrNull()
            return ProbeResults(
                foreign = fT.mapIndexed { i, f -> get(f) ?: ForeignProbe(hostOf(FOREIGN[i].first), FOREIGN[i].second, false) },
                domestic = dT.mapIndexed { i, f -> get(f) ?: DomesticProbe(hostOf(DOMESTIC[i]), false) },
                systemDnsOk = get(sysT) ?: false,
                publicDnsUdpOk = pubT.any { get(it) == true },
                tcp = tcpT.mapIndexed { i, f -> get(f) ?: TcpProbe(TCP_IPS[i].first, TCP_IPS[i].second, false) },
            )
        } finally {
            pool.shutdownNow()
        }
    }

    /** One ordinary foreign site that opens is proof enough that the line is not cut: three connections instead of fourteen. */
    fun plainOpens(context: Context): Boolean {
        val net = underlyingNetwork(context)
        val pool = Executors.newCachedThreadPool()
        try {
            val done = java.util.concurrent.ExecutorCompletionService<Boolean>(pool)
            val sites = FOREIGN.filter { it.second == ForeignKind.PLAIN }
            sites.forEachIndexed { i, (u, _) -> done.submit { Thread.sleep(GAP_MS * i); http(net, u, true) } }
            val end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(PLAIN_MS)
            repeat(sites.size) {
                val f = done.poll((end - System.nanoTime()).coerceAtLeast(1), TimeUnit.NANOSECONDS) ?: return false
                if (runCatching { f.get() }.getOrDefault(false)) return true
            }
            return false
        } finally {
            pool.shutdownNow()
        }
    }

    fun detect(context: Context): NetworkVerdict = NetworkStateClassifier.classify(run(context))

    private fun hostOf(u: String) = URL(u).host

    private fun underlyingNetwork(context: Context): Network? = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        fun real(n: Network): Boolean = cm.getNetworkCapabilities(n)?.let {
            it.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && !it.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        } == true
        // The one Android uses: a connected but dead Wi-Fi may stand first in the list while mobile data works.
        val all = cm.allNetworks.filter(::real)
        cm.activeNetwork?.takeIf(::real)
            ?: all.firstOrNull { cm.getNetworkCapabilities(it)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true }
            ?: all.firstOrNull()
    }.getOrNull()

    /** 204 endpoints need 2xx/3xx; other pages count as reachable on any HTTP status. */
    private fun http(net: Network?, url: String, strict: Boolean): Boolean = runCatching {
        val u = URL(url)
        val c = (net?.openConnection(u) ?: u.openConnection(Proxy.NO_PROXY)) as HttpURLConnection
        c.connectTimeout = PER_PROBE_MS; c.readTimeout = PER_PROBE_MS
        c.instanceFollowRedirects = false; c.requestMethod = "GET"
        try {
            val code = c.responseCode
            if (strict && url.endsWith("generate_204")) code in 200..399 else code > 0
        } finally { c.disconnect() }
    }.getOrDefault(false)

    private fun systemDns(net: Network?): Boolean = runCatching {
        val addrs = if (net != null) net.getAllByName(DNS_NAME) else InetAddress.getAllByName(DNS_NAME)
        addrs.any { it.address.size == 4 && DnsWire.isPlausiblePublicIp(it.hostAddress ?: "") }
    }.getOrDefault(false)

    private fun publicDns(net: Network?, server: String): Boolean = runCatching {
        val id = (System.nanoTime() and 0x7fff).toInt()
        val q = DnsWire.buildQuery(id, DNS_NAME)
        DatagramSocket().use { s ->
            net?.bindSocket(s)
            s.soTimeout = PER_PROBE_MS
            s.send(DatagramPacket(q, q.size, InetSocketAddress(server, 53)))
            val buf = ByteArray(512)
            val pkt = DatagramPacket(buf, buf.size)
            s.receive(pkt)
            DnsWire.isGoodAnswer(buf, pkt.length, id)
        }
    }.getOrDefault(false)

    private fun tcp(net: Network?, ip: String, port: Int): Boolean = runCatching {
        val s = net?.socketFactory?.createSocket() ?: java.net.Socket()
        s.use { it.connect(InetSocketAddress(ip, port), PER_PROBE_MS) }
        true
    }.getOrDefault(false)
}
