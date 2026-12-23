package com.v2ray.ang.automode

import com.v2ray.ang.automode.gate.DnsResult
import com.v2ray.ang.automode.gate.GateFail
import com.v2ray.ang.automode.gate.GateLogic
import com.v2ray.ang.automode.gate.GateSteps
import com.v2ray.ang.automode.gate.GateVerdict
import com.v2ray.ang.automode.gate.StallDetector
import com.v2ray.ang.automode.gate.VerifyOrder
import com.v2ray.ang.automode.gate.VerifyQueue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GateLogicTest {
    private val full = 256 * 1024L
    private fun steps(g1: Boolean = true, dns: DnsResult = DnsResult.PRIMARY, g3: Boolean = true, bytes: Long = full, kbps: Double = 900.0) =
        GateSteps(g1, dns, g3, bytes, kbps)

    @Test fun allGood_passes() {
        val r = GateLogic.verdict(steps(), 300)
        assertEquals(GateVerdict.PASS, r.verdict); assertNull(r.reason)
    }
    @Test fun g1Fail_isFail() {
        val r = GateLogic.verdict(steps(g1 = false), 300)
        assertEquals(GateVerdict.FAIL, r.verdict); assertEquals(GateFail.HTTP, r.reason)
    }
    @Test fun g3Fail_isFail() {
        val r = GateLogic.verdict(steps(g3 = false), 300)
        assertEquals(GateVerdict.FAIL, r.verdict); assertEquals(GateFail.HTTP, r.reason)
    }
    @Test fun dnsFail_isFailDns() {
        val r = GateLogic.verdict(steps(dns = DnsResult.FAIL, bytes = 0, kbps = 0.0), 300)
        assertEquals(GateVerdict.FAIL, r.verdict); assertEquals(GateFail.DNS, r.reason)
        val s = GateLogic.verdict(steps(dns = DnsResult.FAIL), 300)
        assertEquals(GateVerdict.SOFT, s.verdict); assertEquals(GateFail.DNS, s.reason)
    }
    @Test fun dnsFallback_failsUntilAllowed() {
        val r = GateLogic.verdict(steps(dns = DnsResult.FALLBACK), 300, allowDnsFallback = false)
        assertEquals(GateVerdict.FAIL, r.verdict); assertEquals(GateFail.DNS, r.reason); assertTrue(r.dnsFallback)
        val ok = GateLogic.verdict(steps(dns = DnsResult.FALLBACK), 300, allowDnsFallback = true)
        assertEquals(GateVerdict.PASS, ok.verdict); assertTrue(ok.dnsFallback)
    }
    @Test fun zeroBytes_isDeadAfterConnect() {
        val r = GateLogic.verdict(steps(bytes = 0, kbps = 0.0), 300)
        assertEquals(GateVerdict.FAIL, r.verdict); assertEquals(GateFail.DEAD_AFTER_CONNECT, r.reason)
    }
    @Test fun partialBytes_isSoftSlow() {
        val r = GateLogic.verdict(steps(bytes = 40_000), 300)
        assertEquals(GateVerdict.SOFT, r.verdict); assertEquals(GateFail.SLOW, r.reason)
    }
    @Test fun belowThreshold_isSoft() {
        val r = GateLogic.verdict(steps(kbps = 120.0), 300)
        assertEquals(GateVerdict.SOFT, r.verdict); assertEquals(GateFail.SLOW, r.reason)
    }
    @Test fun exactlyAtThreshold_passes() {
        assertEquals(GateVerdict.PASS, GateLogic.verdict(steps(kbps = 300.0), 300).verdict)
    }
    @Test fun httpFailBeatsSpeed() {
        assertEquals(GateVerdict.FAIL, GateLogic.verdict(steps(g3 = false, kbps = 5000.0), 300).verdict)
    }

    @Test fun stall_steadyFlowNeverAborts() {
        val s = StallDetector()
        var t = 0L
        repeat(40) { t += 100; assertFalse(s.feed(8 * 1024, t)) }
    }
    @Test fun stall_abortsWhenWindowBelow16k() {
        val s = StallDetector()
        assertFalse(s.feed(4096, 0))
        assertFalse(s.feed(0, 700))
        assertFalse(s.feed(1024, 1400))
        assertTrue(s.feed(0, 1600))
    }
    @Test fun stall_noByteYet_neverAborts() {
        val s = StallDetector()
        assertFalse(s.feed(0, 500)); assertFalse(s.feed(0, 5000))
    }
    @Test fun stall_slowStartThenFastRecovers() {
        val s = StallDetector()
        assertFalse(s.feed(20_000, 0))
        assertFalse(s.feed(20_000, 1500))
        assertFalse(s.feed(20_000, 3000))
    }

    @Test fun order_ascending_slowLast() {
        val d = listOf(4000L, 300L, 2600L, 900L, 2500L, 120L)
        assertEquals(listOf(120L, 300L, 900L, 2500L, 2600L, 4000L), VerifyOrder.sort(d) { it })
    }
    @Test fun order_isStable() {
        val items = listOf("a" to 500L, "b" to 500L, "c" to 3000L, "d" to 3000L, "e" to 100L)
        assertEquals(listOf("e", "a", "b", "c", "d"), VerifyOrder.sort(items) { it.second }.map { it.first })
    }
    @Test fun queue_ordersAndHoldsLateUntilAllowed() {
        val q = VerifyQueue<String>()
        q.add("slow", 3000); q.add("mid", 800); q.add("fast", 200); q.add("mid2", 800)
        assertEquals("fast", q.poll(false)); assertEquals("mid", q.poll(false)); assertEquals("mid2", q.poll(false))
        assertNull(q.poll(false))
        assertEquals(1, q.size())
        assertEquals("slow", q.poll(true))
        assertTrue(q.isEmpty())
    }

    @Test fun threshold_freshBaselineUsedAsStored() {
        // 35% of 2000 = 700, floor 250
        assertEquals(700L, GateLogic.threshold(0.35, 250, 2000, 5 * 60_000L, 100.0))
    }
    @Test fun threshold_staleBaselineTakesMaxWithSample() {
        assertEquals(1400L, GateLogic.threshold(0.35, 250, 2000, 20 * 60_000L, 4000.0))
        assertEquals(700L, GateLogic.threshold(0.35, 250, 2000, 20 * 60_000L, 100.0))
    }
    @Test fun threshold_noBaselineUsesSampleAndFloor() {
        assertEquals(250L, GateLogic.threshold(0.35, 250, 0, Long.MAX_VALUE, 300.0))
        assertEquals(350L, GateLogic.threshold(0.35, 250, 0, Long.MAX_VALUE, 1000.0))
    }
    @Test fun lateDelay_unknownIsLate() {
        assertTrue(VerifyOrder.isLate(0)); assertTrue(VerifyOrder.isLate(2501)); assertFalse(VerifyOrder.isLate(2500))
    }
    @Test fun dnsFail_reasonExists() {
        assertEquals(ZombieReason.DNS_FAIL, ZombieReason.valueOf("DNS_FAIL"))
    }
}
