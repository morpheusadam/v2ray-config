package com.v2ray.ang.automode.national

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.random.Random

/**
 * Finds which resolvers of this line can carry a DNS tunnel. For each candidate (carrier DNS,
 * system DNS, domestic and public resolvers; see [ResolverRanking.candidates]) it sends one tiny
 * TXT query under the tunnel's zone and records whether any DNS answer (NOERROR or NXDOMAIN)
 * came back and how fast. The top [ResolverRanking.KEEP] per network are remembered in the book.
 */
object ResolverScanner {
    private const val TIMEOUT_MS = 1_500

    suspend fun scan(context: Context, domain: String, carrier: String): List<ResolverResult> =
        withContext(Dispatchers.IO) {
            val (carrierDns, systemDns) = NationalEnv.dnsServers(context)
            val cands = ResolverRanking.candidates(carrierDns, systemDns, Carrier.isIranian(carrier))
            val net = NationalEnv.underlying(context)
            coroutineScope {
                cands.map { (addr, kind) -> async { probe(net, addr, kind, domain) } }.awaitAll()
            }
        }

    /** Scans, ranks and stores the best resolvers for [network]; returns them best first. */
    suspend fun scanAndRemember(context: Context, domain: String, carrier: String, network: String): List<ResolverResult> {
        val all = scan(context, domain, carrier)
        val top = ResolverRanking.top(all)
        if (network.isNotEmpty() && top.isNotEmpty()) {
            NationalEnv.store.mutate { NationalBook.withResolvers(it, network, top) }
        }
        return top
    }

    private fun probe(net: android.net.Network?, addr: String, kind: ResolverKind, domain: String): ResolverResult {
        val t0 = System.currentTimeMillis()
        var s: DatagramSocket? = null
        return try {
            s = DatagramSocket()
            s.soTimeout = TIMEOUT_MS
            try { net?.bindSocket(s) } catch (_: Throwable) {}
            val id = Random.nextInt(1, 0xFFFF)
            val q = DnsWire.buildQuery(id, "p${Random.nextInt(100000, 999999)}.$domain", DnsWire.TYPE_TXT)
            s.send(DatagramPacket(q, q.size, InetAddress.getByName(addr), 53))
            val buf = ByteArray(1500)
            val pkt = DatagramPacket(buf, buf.size)
            s.receive(pkt)
            val rcode = DnsWire.replyRcode(buf, pkt.length, id)
            val ok = rcode == 0 || rcode == 3
            ResolverResult(addr, kind, ok, System.currentTimeMillis() - t0, if (ok) pkt.length else 0)
        } catch (_: Throwable) {
            ResolverResult(addr, kind, false, System.currentTimeMillis() - t0)
        } finally {
            try { s?.close() } catch (_: Throwable) {}
        }
    }
}
