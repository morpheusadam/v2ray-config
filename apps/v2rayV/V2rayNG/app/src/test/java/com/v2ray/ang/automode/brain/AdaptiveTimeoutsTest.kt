package com.v2ray.ang.automode.brain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveTimeoutsTest {
    private val base = 5_000L

    @Test fun noData_isExactlyBase() {
        assertEquals(base, AdaptiveTimeouts.timeout(base, emptyList()))
        val t = AdaptiveTimeouts(MemKV())
        assertEquals(base, t.timeoutFor("op:1", "probe", base))
    }

    @Test fun fewerThanMinSamples_isBase() {
        assertEquals(base, AdaptiveTimeouts.timeout(base, List(AdaptiveTimeouts.MIN_SAMPLES - 1) { 100L }))
    }

    @Test fun fastNetwork_clampedToLowerBound() {
        assertEquals((base * 0.6).toLong(), AdaptiveTimeouts.timeout(base, List(20) { 50L }))
    }

    @Test fun slowNetwork_clampedToUpperBound() {
        assertEquals((base * 1.5).toLong(), AdaptiveTimeouts.timeout(base, List(20) { 20_000L }))
    }

    @Test fun midNetwork_isP90TimesFactor() {
        val s = (1..20).map { 1_000L + it * 10 } // p90 = 1180
        val t = AdaptiveTimeouts.timeout(base, s)
        assertEquals((1_180 * 1.5).toLong().coerceIn(3_000, 7_500), t)
        assertTrue(t in 3_000..7_500)
    }

    @Test fun alwaysInsideBand() {
        for (v in listOf(1L, 300L, 2_000L, 4_000L, 9_000L, 60_000L)) {
            val t = AdaptiveTimeouts.timeout(base, List(15) { v })
            assertTrue("v=$v t=$t", t in 3_000..7_500)
        }
    }

    @Test fun windowCapped_andPersisted() {
        val kv = MemKV()
        val a = AdaptiveTimeouts(kv)
        repeat(50) { a.add("op:1", "tcp", 400L + it, now = 1_000L) }
        assertEquals(AdaptiveTimeouts.WINDOW, a.samples("op:1", "tcp", now = 1_000L).size)
        // a fresh instance over the same store sees the same data
        assertEquals(AdaptiveTimeouts.WINDOW, AdaptiveTimeouts(kv).samples("op:1", "tcp", now = 2_000L).size)
    }

    @Test fun staleWindow_isIgnored() {
        val a = AdaptiveTimeouts(MemKV())
        repeat(20) { a.add("op:1", "probe", 100L, now = 1_000L) }
        val later = 1_000L + AdaptiveTimeouts.STALE_MS + 1
        assertEquals(base, a.timeoutFor("op:1", "probe", base, now = later))
        assertTrue(a.timeoutFor("op:1", "probe", base, now = 2_000L) < base)
    }

    @Test fun unknownNetworkAndBadValues_notStored() {
        val a = AdaptiveTimeouts(MemKV())
        a.add("unknown", "tcp", 100L)
        a.add("op:1", "tcp", 0L)
        a.add("op:1", "tcp", -5L)
        assertTrue(a.samples("unknown", "tcp").isEmpty())
        assertTrue(a.samples("op:1", "tcp").isEmpty())
    }

    @Test fun networksAreIndependent_andCapped() {
        val a = AdaptiveTimeouts(MemKV())
        repeat(20) { a.add("op:1", "probe", 100L, now = 5L) }
        assertEquals(base, a.timeoutFor("op:2", "probe", base, now = 5L))
        for (i in 0 until AdaptiveTimeouts.MAX_NETS + 3) a.add("wifi:$i", "probe", 100L, now = 5L)
        assertTrue(a.samples("op:1", "probe", now = 5L).isEmpty()) // oldest network evicted
    }

    @Test fun lastRaceWithZeroSuccesses_usesBase() {
        val fast = List(20) { 50L }
        assertEquals((base * 0.6).toLong(), AdaptiveTimeouts.timeout(base, fast))
        assertEquals(base, AdaptiveTimeouts.timeout(base, fast, lastRaceSuccesses = 0))
        assertEquals((base * 0.6).toLong(), AdaptiveTimeouts.timeout(base, fast, lastRaceSuccesses = 2))
        val a = AdaptiveTimeouts(MemKV())
        repeat(20) { a.add("op:1", "probe", 50L, now = 1_000L) }
        assertTrue(a.timeoutFor("op:1", "probe", base, now = 2_000L) < base)
        a.recordRace("op:1", 0, now = 2_000L)
        assertEquals(0, a.lastRaceSuccesses("op:1", now = 2_000L))
        assertEquals(base, a.timeoutFor("op:1", "probe", base, now = 2_000L))
        a.recordRace("op:1", 3, now = 3_000L)
        assertTrue(a.timeoutFor("op:1", "probe", base, now = 3_000L) < base)
        // a stale "0 successes" record is ignored
        a.recordRace("op:1", 0, now = 3_000L)
        assertEquals(null, a.lastRaceSuccesses("op:1", now = 3_000L + AdaptiveTimeouts.STALE_MS + 1))
        a.recordRace("unknown", 0)
        assertEquals(null, a.lastRaceSuccesses("unknown"))
    }

    @Test fun helpers_neverThrow_andFallBackToBase() {
        // No MMKV in a plain JVM: the helpers must answer with the constant.
        assertEquals(3000, Timeouts.tcpMs("op:1", 3000))
        assertEquals(5000L, Timeouts.probeMs("op:1", 5000L))
        Timeouts.recordTcp("op:1", 100L)
        Timeouts.recordProbe("op:1", 100L)
    }
}
