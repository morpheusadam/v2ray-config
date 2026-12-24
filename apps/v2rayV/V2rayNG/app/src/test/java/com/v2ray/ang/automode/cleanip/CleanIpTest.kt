package com.v2ray.ang.automode.cleanip

import com.v2ray.ang.automode.national.NationalGateLogic
import org.junit.Assert.*
import org.junit.Test

class CleanIpTest {
    @Test fun sampleIsInsideCloudflareRangesAndDeterministic() {
        val a = CfRanges.sample(30, 7L)
        assertEquals(30, a.size)
        assertEquals(30, a.toSet().size)
        assertTrue(a.all { CfRanges.contains(it) })
        assertTrue(a.none { it.endsWith(".0") || it.endsWith(".255") })
        assertEquals(a, CfRanges.sample(30, 7L))
        assertNotEquals(a, CfRanges.sample(30, 8L))
        assertFalse(CfRanges.contains("8.8.8.8"))
        assertFalse(CfRanges.contains("10.10.34.5"))
    }

    @Test fun cacheKeepsTop3PerNetworkWithSixHourTtl() {
        val t0 = 1_000_000L
        val c = CleanIpCache().put("net-a", listOf(
            CleanIpEntry("104.16.0.9", 300, 0), CleanIpEntry("104.16.0.8", 100, 0),
            CleanIpEntry("104.16.0.7", 200, 0), CleanIpEntry("104.16.0.6", 400, 0),
        ), t0)
        assertEquals(listOf("104.16.0.8", "104.16.0.7", "104.16.0.9"), c.get("net-a", t0 + 1))
        assertTrue(c.get("net-b", t0).isEmpty())
        assertEquals(3, c.get("net-a", t0 + CleanIpCache.TTL_MS).size)
        assertTrue(c.get("net-a", t0 + CleanIpCache.TTL_MS + 1).isEmpty())
        assertSame(c, c.put("net-a", emptyList(), t0 + 5))
        assertEquals(c, CleanIpCache.parse(c.encode()))
        assertTrue(CleanIpCache.parse("net\tevil,1,2").get("net", 3).isEmpty())
    }

    @Test fun cacheCapsNetworks() {
        var c = CleanIpCache()
        for (i in 0 until 15) c = c.put("n$i", listOf(CleanIpEntry("104.16.0.1", 1, 0)), 10)
        assertTrue(c.get("n0", 11).isEmpty())
        assertEquals(1, c.get("n14", 11).size)
    }

    @Test fun scanKeepsWorkingFastestFirst() {
        val ips = listOf("104.16.0.1", "104.16.0.2", "104.16.0.3", "104.16.0.4")
        val res = CleanIpScanner.scan(ips, { when (it) { "104.16.0.1" -> 50L; "104.16.0.3" -> 20L; else -> -1L } }, 5L)
        assertEquals(listOf("104.16.0.3", "104.16.0.1"), res.map { it.ip })
    }

    @Test fun scanRespectsTotalBudget() {
        val t0 = System.currentTimeMillis()
        val res = CleanIpScanner.scan(CfRanges.sample(30, 1), { Thread.sleep(5_000); 1L }, 0, parallel = 8, totalMs = 400)
        assertTrue(res.isEmpty())
        assertTrue(System.currentTimeMillis() - t0 < 2_000)
    }

    @Test fun findUsesFreshCacheWithoutScanning() {
        val cache = CleanIpCache().put("n", listOf("104.16.0.1", "104.16.0.2", "104.16.0.3").map { CleanIpEntry(it, 5, 0) }, 100)
        val (ips, next) = CleanIpScanner.find("n", "x.example", cache, 200) { error("must not probe") }
        assertEquals(3, ips.size)
        assertSame(cache, next)
    }

    @Test fun policyNeverDelaysNormalRace() {
        assertTrue(CleanIpPolicy.mayRun(true, 0, true))
        assertFalse(CleanIpPolicy.mayRun(false, 9_999, false))
        assertTrue(CleanIpPolicy.mayRun(false, 10_000, false))
        assertFalse(CleanIpPolicy.mayRun(false, 60_000, true))
    }

    @Test fun dnsFallbackRuleAndPoisonFilter() {
        assertTrue(NationalGateLogic.shouldRetryViaDoh(false, false, 5_000))
        assertFalse(NationalGateLogic.shouldRetryViaDoh(false, true, 5_000))
        assertFalse(NationalGateLogic.shouldRetryViaDoh(true, false, 5_000))
        assertFalse(NationalGateLogic.shouldRetryViaDoh(false, false, 1_000))
        val j = """{"Status":0,"Answer":[{"name":"x","type":1,"data":"10.10.34.35"},{"name":"x","type":1,"data":"142.250.1.1"}]}"""
        assertEquals("142.250.1.1", NationalGateLogic.firstPublicA(j))
        assertNull(NationalGateLogic.firstPublicA("""{"Answer":[{"data":"10.10.34.36"},{"data":"0.0.0.0"}]}"""))
        assertNull(NationalGateLogic.firstPublicA("{}"))
    }
}
