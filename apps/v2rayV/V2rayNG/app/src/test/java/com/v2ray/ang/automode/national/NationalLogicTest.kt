package com.v2ray.ang.automode.national

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.automode.store.BookBackend
import com.v2ray.ang.automode.store.MmkvBook
import org.junit.Assert.*
import org.junit.Test

private fun cdn(server: String = "cdn.example.com", host: String = "front.example.com") =
    ProfileItem.create(EConfigType.VLESS).also {
        it.remarks = "c"; it.server = server; it.serverPort = "443"; it.security = "tls"
        it.network = "ws"; it.host = host; it.sni = host
    }

private fun plain(server: String, port: String = "443") =
    ProfileItem.create(EConfigType.VLESS).also {
        it.remarks = "p"; it.server = server; it.serverPort = port; it.security = "reality"; it.network = "tcp"
    }

class CarrierTest {
    @Test fun normalizeAndName() {
        assertEquals("43211", Carrier.normalize(" 43211 "))
        assertEquals("", Carrier.normalize("abc"))
        assertEquals("", Carrier.normalize(null))
        assertEquals("", Carrier.normalize("123"))
        assertTrue(Carrier.isIranian("43235"))
        assertFalse(Carrier.isIranian("23410"))
        assertEquals("Irancell", Carrier.name("43235"))
        assertEquals("99999", Carrier.name("99999"))
    }
}

class WhiteSniTest {
    @Test fun sampleIpsAreCloudflare() {
        assertTrue(WhiteSni.CF_SAMPLE.isNotEmpty())
        WhiteSni.CF_SAMPLE.forEach { assertTrue(it, com.v2ray.ang.automode.StaticDeny.isCloudflare(it)) }
    }
    @Test fun cdnDetection() {
        assertTrue(WhiteSni.isCdnFronted(cdn()))
        assertFalse(WhiteSni.isCdnFronted(plain("203.0.113.5")))
        val noTls = cdn(); noTls.security = "none"
        assertFalse(WhiteSni.isCdnFronted(noTls))
        val ssP = cdn().copy(configType = EConfigType.SHADOWSOCKS)
        assertFalse(WhiteSni.isCdnFronted(ssP))
    }
    @Test fun variantsShape() {
        val v = WhiteSni.variants(cdn(), listOf("104.16.1.1"), 3, 4)
        assertEquals(4, v.size)
        assertEquals("104.16.1.1", v[0].profile.server)
        assertEquals(WhiteSni.Kind.CLEAN_IP, v[0].kind)
        assertTrue(v.any { it.kind == WhiteSni.Kind.SNI_SWAP })
        assertEquals(v.size, v.map { it.profile.server }.distinct().size)
        v.filter { it.kind == WhiteSni.Kind.SNI_SWAP }.forEach {
            assertTrue(it.profile.sni in WhiteSni.WHITE_SNIS)
            assertEquals("front.example.com", it.profile.host)
        }
        assertTrue(WhiteSni.variants(plain("203.0.113.5"), emptyList(), 0).isEmpty())
    }
    @Test fun ipPoolLearnedFirstAndFiltered() {
        val p = WhiteSni.ipPool(listOf("1.2.3.4", "bad"), 5)
        assertEquals("1.2.3.4", p[0])
        assertFalse(p.contains("bad"))
        assertEquals(p.size, p.distinct().size)
    }
}

class ResolverRankingTest {
    private fun r(a: String, k: ResolverKind, ok: Boolean, ms: Long) = ResolverResult(a, k, ok, ms)
    @Test fun rankOrder() {
        val res = listOf(
            r("8.8.8.8", ResolverKind.PUBLIC, true, 10), r("1.1.1.1", ResolverKind.PUBLIC, true, 5),
            r("10.0.0.1", ResolverKind.CARRIER, true, 300), r("2.2.2.2", ResolverKind.SYSTEM, false, 1),
            r("217.218.127.127", ResolverKind.DOMESTIC, true, 50),
        )
        assertEquals(listOf("10.0.0.1", "217.218.127.127", "1.1.1.1"), ResolverRanking.top(res).map { it.addr })
        assertEquals("2.2.2.2", ResolverRanking.rank(res).last().addr)
    }
    @Test fun candidatesDedupeAndDomestic() {
        val c = ResolverRanking.candidates(listOf("8.8.8.8", "10.0.0.1"), listOf("10.0.0.1"), true)
        assertEquals(c.size, c.map { it.first }.distinct().size)
        assertEquals(ResolverKind.CARRIER, c.first { it.first == "8.8.8.8" }.second)
        assertTrue(c.any { it.second == ResolverKind.DOMESTIC })
        assertFalse(ResolverRanking.candidates(emptyList(), emptyList(), false).any { it.second == ResolverKind.DOMESTIC })
    }
    @Test fun bookRoundTripAndRemember() {
        var book = ResolverRanking.remember(emptyMap(), "wifi1", listOf(
            r("1.1.1.1", ResolverKind.PUBLIC, true, 5), r("9.9.9.9", ResolverKind.PUBLIC, true, 6),
            r("8.8.8.8", ResolverKind.PUBLIC, true, 7), r("4.4.4.4", ResolverKind.PUBLIC, true, 8),
        ))
        assertEquals(ResolverRanking.KEEP, book["wifi1"]!!.size)
        book = ResolverRanking.remember(book, "wifi2", listOf(r("x", ResolverKind.PUBLIC, false, 1)))
        assertFalse(book.containsKey("wifi2"))
        assertEquals(book, ResolverRanking.decodeBook(ResolverRanking.encodeBook(book)))
    }
}

class DnsTunnelTest {
    @Test fun parseLink() {
        val ep = DnsTunnel.parse("dnstt://PUBKEY@t.Example.com?kind=xdns&resolvers=1.1.1.1,bad host,8.8.8.8:53&inner=vless%3A%2F%2Fx#nm")!!
        assertEquals(TunnelKind.XDNS, ep.kind); assertEquals("t.example.com", ep.domain)
        assertEquals("PUBKEY", ep.pubKey); assertEquals("nm", ep.name)
        assertEquals(listOf("1.1.1.1", "8.8.8.8:53"), ep.resolvers)
        assertEquals("vless://x", ep.innerLink)
        assertEquals(TunnelKind.DNSTT, DnsTunnel.parse("dnstt://K@a.b.org")!!.kind)
    }
    @Test fun parseRejects() {
        assertNull(DnsTunnel.parse("dnstt://@a.b.org"))
        assertNull(DnsTunnel.parse("dnstt://K@not_a_domain"))
        assertNull(DnsTunnel.parse("vless://x"))
        assertNull(DnsTunnel.parse("{\"type\":\"dnstt\",\"domain\":\"a.b.org\"}"))
        assertNull(DnsTunnel.parse("{\"type\":\"other\",\"domain\":\"a.b.org\"}"))
    }
    @Test fun parseJson() {
        val ep = DnsTunnel.parse("{\"type\":\"xdns\",\"domain\":\"t.example.com\",\"inner\":\"vless://x\",\"resolvers\":[\"1.1.1.1\"],\"name\":\"n\"}")!!
        assertEquals(TunnelKind.XDNS, ep.kind); assertEquals(listOf("1.1.1.1"), ep.resolvers); assertEquals("n", ep.name)
    }
    @Test fun finalMaskShape() {
        val m = DnsTunnel.xdnsFinalMask("t.example.com", listOf("1.1.1.1", "9.9.9.9:5353"))
        val o = com.v2ray.ang.util.JsonUtil.parseString(m)!!
        val u = o.getAsJsonArray("udp")[0].asJsonObject
        assertEquals("xdns", u.get("type").asString)
        val s = u.getAsJsonObject("settings")
        assertEquals("t.example.com", s.getAsJsonArray("domains")[0].asJsonObject.getAsJsonArray("names")[0].asString)
        val addrs = s.getAsJsonArray("resolvers")[0].asJsonObject.getAsJsonArray("addrs").map { it.asString }
        assertEquals(listOf("1.1.1.1:53", "9.9.9.9:5353"), addrs)
        assertThrows(IllegalArgumentException::class.java) { DnsTunnel.xdnsFinalMask("bad domain", listOf("1.1.1.1")) }
    }
    @Test fun withPortForms() {
        assertEquals("1.1.1.1:53", DnsTunnel.withPort("1.1.1.1"))
        assertEquals("1.1.1.1:5353", DnsTunnel.withPort("udp://1.1.1.1:5353"))
        assertEquals("[2001:db8::1]:53", DnsTunnel.withPort("2001:db8::1"))
        assertEquals("[2001:db8::1]:53", DnsTunnel.withPort("[2001:db8::1]"))
    }
    @Test fun xdnsProfileNeedsResolvers() {
        val ep = DnsTunnel.parse("dnstt://K@t.example.com?kind=xdns")!!
        assertNull(DnsTunnel.xdnsProfile(plain("203.0.113.5"), ep, emptyList()))
        val p = DnsTunnel.xdnsProfile(plain("203.0.113.5"), ep, listOf("1.1.1.1"))!!
        assertTrue(p.finalMask!!.contains("xdns"))
    }
    @Test fun dnsttPlanAndBackend() {
        val plan = DnsTunnel.DnsttPlan("t.example.com", "PUB", "1.1.1.1", 7000)
        assertEquals(listOf("bin", "-udp", "1.1.1.1:53", "-pubkey", "PUB", "t.example.com", "127.0.0.1:7000"), plan.argv("bin"))
        val p = DnsTunnel.dnsttProfile(plain("203.0.113.5"), plan)
        assertEquals("127.0.0.1", p.server); assertEquals("7000", p.serverPort)
        assertFalse(DnsTunnel.NoDnsttBackend.available)
        assertFalse(DnsTunnel.NoDnsttBackend.start(plan))
    }
}

class NationalLadderTest {
    @Test fun poolStagesOrder() {
        assertEquals(
            listOf(Stage.ARCHIVE, Stage.GOLDEN, Stage.STARLINK, Stage.WHITE_SNI),
            NationalLadder.poolStages(NetworkState.NATIONAL_ONLY),
        )
        assertEquals(NationalLadder.poolStages(NetworkState.TIERED), NationalLadder.poolStages(null))
        assertTrue(NationalLadder.poolStages(NetworkState.OPEN).isEmpty())
        assertTrue(NationalLadder.poolStages(NetworkState.TOTAL).isEmpty())
    }
    @Test fun starlinkCandidates() {
        val key = { p: ProfileItem -> p.server.orEmpty() }
        val pool = listOf(plain("9.161.65.1"), plain("9.161.65.1"), plain("9.161.65.2"), plain("203.0.113.5"))
        val c = NationalLadder.starlinkCandidates(pool, setOf("9.161.65.2"), key)
        assertEquals(listOf("9.161.65.1"), c.map { it.profile.server })
        assertTrue(c.all { it.stage == Stage.STARLINK })
    }
    @Test fun whiteSniRoundRobinAndLimits() {
        val key = { p: ProfileItem -> p.server.orEmpty() }
        val pool = listOf(cdn("a.example.com"), cdn("b.example.com"), plain("203.0.113.5"))
        val c = NationalLadder.whiteSniCandidates(pool, emptyList(), 0, key, bases = 2, perBase = 3)
        assertEquals(6, c.size)
        assertTrue(c.all { it.stage == Stage.WHITE_SNI })
        assertTrue(NationalLadder.whiteSniCandidates(listOf(plain("203.0.113.5")), emptyList(), 0, key).isEmpty())
    }
    @Test fun traits() {
        assertTrue(NationalLadder.traitsOf(plain("9.161.65.1")).starlinkIp)
        val t = NationalLadder.traitsOf(cdn())
        assertTrue(t.cdnFront); assertEquals("ws", t.transport); assertEquals(443, t.port)
    }
}

class NationalGateLogicTest {
    @Test fun verdicts() {
        assertEquals(NVerdict.FAIL, NationalGateLogic.verdict(false, 1_000_000, 0, false))
        assertEquals(NVerdict.PASS, NationalGateLogic.verdict(true, 64 * 1024, 0, false))
        assertEquals(NVerdict.SOFT, NationalGateLogic.verdict(true, 10_000, 0, false))
        assertEquals(NVerdict.FAIL, NationalGateLogic.verdict(true, 0, 0, false))
        assertEquals(NVerdict.SOFT, NationalGateLogic.verdict(true, 100_000, 100, true))
        assertEquals(NVerdict.PASS, NationalGateLogic.verdict(true, 100_000, 9_000, true))
        // a pass that needed the DNS fallback ranks as SOFT; a clean pass stays PASS; a fail stays FAIL
        assertEquals(NVerdict.SOFT, NationalGateLogic.verdict(true, 100_000, 9_000, true, viaDnsFallback = true))
        assertEquals(NVerdict.PASS, NationalGateLogic.verdict(true, 100_000, 9_000, true, viaDnsFallback = false))
        assertEquals(NVerdict.FAIL, NationalGateLogic.verdict(true, 0, 0, false, viaDnsFallback = true))
    }
    @Test fun pick() {
        val v = listOf(NVerdict.SOFT, NVerdict.FAIL, NVerdict.PASS, NVerdict.PASS)
        assertEquals(2, NationalGateLogic.pick(listOf(5, 0, 1, 9), v))
        assertEquals(1, NationalGateLogic.pick(listOf(5, 9, 0), listOf(NVerdict.SOFT, NVerdict.SOFT, NVerdict.FAIL)))
        assertEquals(-1, NationalGateLogic.pick(listOf(0), listOf(NVerdict.FAIL)))
    }
}

class NationalBookTest {
    private class Mem : BookBackend {
        var s: String? = null
        override fun lock() {}
        override fun unlock() {}
        override fun get() = s
        override fun put(s: String) { this.s = s }
    }
    @Test fun archiveRoundTripThroughStore() {
        val mem = Mem()
        val store = NationalStore(MmkvBook(mem, { 0L }, 0))
        val p = cdn()
        store.mutate { NationalBook.record(it, "k1", "fp", p, "net1", NetworkState.NATIONAL_ONLY, "43211", 1000) }
        val d = store.data()
        assertEquals(1, d.entries.size)
        assertEquals("43211", d.entries[0].carrier)
        assertTrue(d.entries[0].traits.cdnFront)
        assertEquals("cdn.example.com", d.profiles["k1"]!!.server)
        // second record bumps posterior and keeps carrier when new one is empty
        store.mutate { NationalBook.record(it, "k1", "fp", p, "net1", NetworkState.TIERED, "", 2000) }
        val e = store.data().entries[0]
        assertEquals(3.0, e.alpha, 0.0); assertEquals("43211", e.carrier)
    }
    @Test fun retestDropsAfterFailures() {
        var d = NationalBook.record(NationalBookData(), "k", "f", plain("9.161.65.1"), "n", NetworkState.TIERED, "", 0)
        repeat(10) { d = NationalBook.retest(d, "k", false, 1_000L * (it + 1)) }
        assertTrue(d.entries.isEmpty()); assertTrue(d.profiles.isEmpty())
        assertSame(d, NationalBook.retest(d, "missing", true, 1))
    }
    @Test fun carrierRanking() {
        val now = 1_000L
        val a = ArchiveEntry("a", "f", "n1", NetworkState.TIERED, ConfigTraits(), now, now, carrier = "43211")
        val b = ArchiveEntry("b", "f", "n1", NetworkState.TIERED, ConfigTraits(), now, now, carrier = "43235")
        assertEquals("a", NationalArchive.ranked(listOf(b, a), now, "43211", "").first().key)
        assertEquals("b", NationalArchive.ranked(listOf(a, b), now, "43235", "").first().key)
    }
    @Test fun cfIpsAndResolversAndTunnels() {
        var d = NationalBookData()
        d = NationalBook.learnCfIp(d, "n", "104.16.1.1")
        d = NationalBook.learnCfIp(d, "n", "104.16.1.2")
        d = NationalBook.learnCfIp(d, "n", "104.16.1.1")
        assertEquals(listOf("104.16.1.1", "104.16.1.2"), NationalBook.cfIps(d, "n"))
        repeat(12) { d = NationalBook.learnCfIp(d, "n", "104.16.2.$it") }
        assertEquals(NationalBook.MAX_CF_IPS_PER_NET, NationalBook.cfIps(d, "n").size)
        d = NationalBook.withResolvers(d, "n", listOf(ResolverResult("1.1.1.1", ResolverKind.PUBLIC, true, 5)))
        assertEquals(listOf("1.1.1.1"), NationalBook.resolverBook(d)["n"])
        val d2 = NationalTunnels.add(d, "dnstt://K@t.example.com?kind=xdns")
        assertEquals(1, NationalTunnels.endpoints(d2).size)
        assertSame(d2, NationalTunnels.add(d2, "garbage").let { if (it == d2) d2 else it })
        assertEquals(1, NationalTunnels.add(d2, "dnstt://K@t.example.com?kind=xdns").tunnels.size)
        assertEquals(d2, NationalBook.parse(NationalBook.encode(d2)))
    }
}

class GoldenStageTest {
    private fun ref(guid: String, server: String) =
        com.v2ray.ang.automode.AutoModeEngine.ServerRef(guid, plain(server))

    @Test fun goldenRefsBecomeGoldenStageCandidatesInOrder() {
        val out = GoldenStage.fromRefs(listOf(ref("g1", "a.example.com"), ref("g2", "b.example.com")))
        assertEquals(listOf(Stage.GOLDEN, Stage.GOLDEN), out.map { it.stage })
        assertEquals(listOf("a.example.com", "b.example.com"), out.map { it.profile.server })
    }

    @Test fun duplicateEndpointOfferedOnce() {
        val out = GoldenStage.fromRefs(listOf(ref("g1", "a.example.com"), ref("g2", "a.example.com")))
        assertEquals(1, out.size)
    }

    @Test fun emptyBasketFallsThrough() {
        assertTrue(GoldenStage.fromRefs(emptyList()).isEmpty())
    }
}
