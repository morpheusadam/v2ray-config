package com.v2ray.ang.automode.cleanip

import java.net.InetSocketAddress
import java.util.Random
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Cloudflare clean-IP finder (R&D #7 / audit row 34 P8). Pure sampling + cache + policy here; the only I/O is
 * [CleanIpScanner.tlsProbe]. It only serves CDN-fronted configs (see WhiteSni.isCdnFronted) and only produces EXTRA
 * candidates (same config, address swapped, SNI/Host kept); it never touches the normal race.
 */
object CfRanges {
    /** Published Cloudflare IPv4 ranges (https://www.cloudflare.com/ips-v4). */
    val CIDRS = listOf(
        "173.245.48.0/20", "103.21.244.0/22", "103.22.200.0/22", "103.31.4.0/22", "141.101.64.0/18",
        "108.162.192.0/18", "190.93.240.0/20", "188.114.96.0/20", "197.234.240.0/22", "198.41.128.0/17",
        "162.158.0.0/15", "104.16.0.0/13", "104.24.0.0/14", "172.64.0.0/13", "131.0.72.0/22",
    )

    private val parsed: List<Pair<Long, Long>> by lazy { CIDRS.map { parse(it) } } // base, size

    private fun parse(c: String): Pair<Long, Long> {
        val (ip, bits) = c.split('/')
        val p = ip.split('.').map { it.toLong() }
        val base = (p[0] shl 24) or (p[1] shl 16) or (p[2] shl 8) or p[3]
        return base to (1L shl (32 - bits.toInt()))
    }

    fun ipToString(v: Long) = "${(v shr 24) and 255}.${(v shr 16) and 255}.${(v shr 8) and 255}.${v and 255}"

    fun contains(ip: String): Boolean {
        val p = ip.split('.').mapNotNull { it.toLongOrNull() }
        if (p.size != 4 || p.any { it !in 0..255 }) return false
        val v = (p[0] shl 24) or (p[1] shl 16) or (p[2] shl 8) or p[3]
        return parsed.any { (b, s) -> v >= b && v < b + s }
    }

    /** [n] distinct random IPs inside the ranges (weighted by range size, never a .0 / .255 host). Deterministic per [seed]. */
    fun sample(n: Int, seed: Long): List<String> {
        val rnd = Random(seed)
        val total = parsed.sumOf { it.second }
        val out = LinkedHashSet<String>()
        var guard = 0
        while (out.size < n && guard++ < n * 20) {
            var r = (rnd.nextDouble() * total).toLong()
            for ((b, s) in parsed) {
                if (r < s) {
                    val v = b + r
                    val last = (v and 255).toInt()
                    if (last != 0 && last != 255) out += ipToString(v)
                    break
                }
                r -= s
            }
        }
        return out.toList()
    }
}

/** Top results per network key, 6 h TTL. Pure; [encode]/[parse] let the caller persist it as one string. */
data class CleanIpEntry(val ip: String, val ms: Long, val at: Long)

class CleanIpCache(private val map: Map<String, List<CleanIpEntry>> = emptyMap()) {
    companion object {
        const val TOP = 3
        const val TTL_MS = 6L * 60 * 60 * 1000
        const val MAX_KEYS = 10

        fun parse(s: String?): CleanIpCache {
            if (s.isNullOrBlank()) return CleanIpCache()
            val m = LinkedHashMap<String, List<CleanIpEntry>>()
            for (line in s.lines()) {
                val parts = line.split('\t')
                if (parts.size != 2 || parts[0].isEmpty()) continue
                val es = parts[1].split(';').mapNotNull {
                    val f = it.split(',')
                    if (f.size != 3) return@mapNotNull null
                    val ms = f[1].toLongOrNull() ?: return@mapNotNull null
                    val at = f[2].toLongOrNull() ?: return@mapNotNull null
                    if (!CfRanges.contains(f[0])) null else CleanIpEntry(f[0], ms, at)
                }
                if (es.isNotEmpty()) m[parts[0]] = es
            }
            return CleanIpCache(m)
        }
    }

    private fun key(k: String) = k.replace('\t', ' ').replace('\n', ' ')

    /** Fresh entries for [network], fastest first. */
    fun get(network: String, now: Long): List<String> =
        map[key(network)].orEmpty().filter { now - it.at in 0..TTL_MS }.sortedBy { it.ms }.map { it.ip }

    /** Replaces the network's list with the best [TOP] of [results]; an empty result keeps what was there. */
    fun put(network: String, results: List<CleanIpEntry>, now: Long): CleanIpCache {
        if (results.isEmpty()) return this
        val m = LinkedHashMap(map)
        val k = key(network)
        m.remove(k)
        m[k] = results.sortedBy { it.ms }.distinctBy { it.ip }.take(TOP).map { it.copy(at = now) }
        while (m.size > MAX_KEYS) m.remove(m.keys.first())
        return CleanIpCache(m)
    }

    fun encode(): String = map.entries.joinToString("\n") { (k, v) -> k + "\t" + v.joinToString(";") { "${it.ip},${it.ms},${it.at}" } }
    override fun equals(other: Any?) = other is CleanIpCache && other.map == map
    override fun hashCode() = map.hashCode()
}

/** When the scanner may run at all (pure). */
object CleanIpPolicy {
    const val NORMAL_RACE_QUIET_MS = 10_000L

    /** National mode: always allowed (the ladder is already past the normal race). Normal mode: only after 10 s with no live result. */
    fun mayRun(national: Boolean, raceAgeMs: Long, raceHasLive: Boolean): Boolean =
        national || (!raceHasLive && raceAgeMs >= NORMAL_RACE_QUIET_MS)
}

object CleanIpScanner {
    const val SAMPLE = 30
    const val PARALLEL = 8
    const val PER_IP_MS = 1_500L
    const val TOTAL_MS = 6_000L

    /** TCP connect + TLS handshake (certificate must match [sni]); handshake time in ms, or -1. */
    fun tlsProbe(sni: String, port: Int = 443, timeoutMs: Int = PER_IP_MS.toInt()): (String) -> Long = { ip ->
        val t0 = System.nanoTime()
        try {
            val raw = java.net.Socket()
            raw.use {
                raw.connect(InetSocketAddress(ip, port), timeoutMs)
                raw.soTimeout = timeoutMs
                val ssl = (SSLSocketFactory.getDefault() as SSLSocketFactory).createSocket(raw, sni, port, true) as SSLSocket
                val prm = ssl.sslParameters
                prm.serverNames = listOf(SNIHostName(sni))
                prm.endpointIdentificationAlgorithm = "HTTPS"
                ssl.sslParameters = prm
                ssl.startHandshake()
            }
            (System.nanoTime() - t0) / 1_000_000
        } catch (_: Throwable) { -1L }
    }

    /**
     * Probes [ips] with at most [parallel] workers inside [totalMs]; returns the working ones, fastest first.
     * [probe] is injected so the orchestration is testable.
     */
    fun scan(
        ips: List<String>, probe: (String) -> Long, now: Long,
        parallel: Int = PARALLEL, totalMs: Long = TOTAL_MS,
    ): List<CleanIpEntry> {
        if (ips.isEmpty()) return emptyList()
        val pool = Executors.newFixedThreadPool(parallel.coerceIn(1, PARALLEL)) { r -> Thread(r, "cleanip").apply { isDaemon = true } }
        try {
            val deadline = System.currentTimeMillis() + totalMs
            val futures = ips.map { ip -> pool.submit(Callable { if (System.currentTimeMillis() >= deadline) -1L else probe(ip) }) }
            val out = ArrayList<CleanIpEntry>()
            futures.forEachIndexed { i, f ->
                val left = (deadline - System.currentTimeMillis()).coerceAtLeast(1)
                val ms = try { f.get(left, TimeUnit.MILLISECONDS) }
                catch (e: InterruptedException) { throw e } // cancelled by the caller: stop at once (finally shuts the pool down)
                catch (_: Throwable) { f.cancel(true); -1L }
                if (ms in 0..PER_IP_MS * 2) out += CleanIpEntry(ips[i], ms, now)
            }
            return out.sortedBy { it.ms }
        } finally { pool.shutdownNow() }
    }

    /** Fresh cached IPs for [network], else a scan of a new [SAMPLE]-IP sample against [sni]. Caller stores [cache] back. */
    fun find(network: String, sni: String, cache: CleanIpCache, now: Long, probe: (String) -> Long = tlsProbe(sni)): Pair<List<String>, CleanIpCache> {
        val cached = cache.get(network, now)
        if (cached.size >= CleanIpCache.TOP) return cached to cache
        val found = scan(CfRanges.sample(SAMPLE, now / 60_000L), probe, now)
        val next = cache.put(network, found, now)
        return next.get(network, now).ifEmpty { cached } to next
    }
}
