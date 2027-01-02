package com.v2ray.ang.automode.national

import org.junit.Assert.*
import org.junit.Test

class NetworkStateClassifierTest {
    private fun f(host: String, k: ForeignKind, ok: Boolean) = ForeignProbe(host, k, ok)
    private fun foreign(allow: Boolean, block: Boolean) = listOf(
        f("g1", ForeignKind.ALLOW, allow), f("g2", ForeignKind.ALLOW, allow), f("cf", ForeignKind.ALLOW, allow),
        f("tg", ForeignKind.BLOCK, block), f("ig", ForeignKind.BLOCK, block),
    )
    private fun dom(ok: Boolean) = listOf(DomesticProbe("aparat.com", ok), DomesticProbe("digikala.com", ok))
    private fun tcp(ok: Boolean) = listOf(TcpProbe("1.1.1.1", 443, ok), TcpProbe("8.8.8.8", 443, ok))
    private fun r(fo: List<ForeignProbe>, d: Boolean, sys: Boolean?, pub: Boolean?, t: Boolean) =
        ProbeResults(fo, dom(d), sys, pub, tcp(t))
    private fun st(p: ProbeResults) = NetworkStateClassifier.classify(p)

    @Test fun open() {
        val v = st(r(foreign(true, true), true, true, true, true))
        assertEquals(NetworkState.OPEN, v.state); assertFalse(v.dnsPoisoned)
    }
    @Test fun filteredBlockedSitesButAllowOk() {
        assertEquals(NetworkState.FILTERED, st(r(foreign(true, false), true, true, true, true)).state)
    }
    @Test fun filteredWebDeadButIpAndDnsLeak() {
        val v = st(r(foreign(false, false), true, false, true, true))
        assertEquals(NetworkState.FILTERED, v.state)
        assertTrue(v.dnsPoisoned); assertTrue(v.dnsTunnelViable)
    }
    @Test fun dnsPoisonedDemotesOpen() {
        val v = st(r(foreign(true, true), true, false, true, true))
        assertEquals(NetworkState.FILTERED, v.state); assertTrue(v.dnsPoisoned)
    }
    @Test fun tieredAllowlistOnly() {
        assertEquals(NetworkState.TIERED, st(r(foreign(true, false), true, true, false, false)).state)
    }
    @Test fun nationalOnly() {
        val v = st(r(foreign(false, false), true, false, false, false))
        assertEquals(NetworkState.NATIONAL_ONLY, v.state); assertFalse(v.dnsTunnelViable)
    }
    @Test fun nationalOnlyWithDnsTunnelPossible() {
        val v = st(r(foreign(false, false), true, false, true, false))
        assertEquals(NetworkState.NATIONAL_ONLY, v.state); assertTrue(v.dnsTunnelViable)
    }
    @Test fun total() {
        assertEquals(NetworkState.TOTAL, st(r(foreign(false, false), false, false, false, false)).state)
    }
    private fun plain(ok: Boolean) = listOf(f("debian", ForeignKind.PLAIN, ok), f("example", ForeignKind.PLAIN, ok))
    @Test fun openPortsWithSilentSitesAreACut() {
        assertEquals(NetworkState.NATIONAL_ONLY, st(r(foreign(false, false) + plain(false), true, false, false, true)).state)
    }
    @Test fun onlyAllowlistedSitesAreTieredEvenWithOpenPorts() {
        assertEquals(NetworkState.TIERED, st(r(foreign(true, false) + plain(false), true, true, false, true)).state)
    }
    @Test fun ordinarySitesOpenIsJustFiltered() {
        assertEquals(NetworkState.FILTERED, st(r(foreign(true, false) + plain(true), true, true, true, true)).state)
    }
    @Test fun nothingDomesticEitherIsABadLineNotACut() {
        assertFalse(st(r(foreign(true, false) + plain(false), false, true, true, true)).state.cut)
    }
    @Test fun aNameFromTheCacheIsNoInternet() {
        assertEquals(NetworkState.TOTAL, st(ProbeResults(domestic = dom(false), publicDnsUdpOk = false, systemDnsOk = true, tcp = tcp(false))).state)
    }
    @Test fun emptyInputIsTotal() { assertEquals(NetworkState.TOTAL, st(ProbeResults()).state) }
    @Test fun domesticOnlyIsNationalOnly() {
        val p = ProbeResults(domestic = dom(true), publicDnsUdpOk = false, systemDnsOk = false)
        assertEquals(NetworkState.NATIONAL_ONLY, st(p).state)
    }
    @Test fun blockKindOkMeansNotTiered() {
        val fo = listOf(f("g", ForeignKind.ALLOW, true), f("tg", ForeignKind.BLOCK, true), f("ig", ForeignKind.BLOCK, false))
        assertNotEquals(NetworkState.TIERED, st(ProbeResults(fo, dom(true), true, true, tcp(false))).state)
    }
}
