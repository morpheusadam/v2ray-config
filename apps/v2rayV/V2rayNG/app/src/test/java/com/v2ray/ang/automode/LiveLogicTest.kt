package com.v2ray.ang.automode

import org.junit.Assert.*
import org.junit.Test

class LiveLogicTest {
    @Test fun hardStopWaitsBeforeDeadline() =
        assertEquals(HardStopAction.WAIT, HardStop.decide(5_000, 19_000, false, 3, false))

    @Test fun hardStopNeverConnectsUnverified() {
        assertEquals(HardStopAction.USE_POOL, HardStop.decide(19_000, 19_000, false, 2, false))
        assertEquals(HardStopAction.SEARCH, HardStop.decide(19_000, 19_000, false, 2, true))
        assertEquals(HardStopAction.SEARCH, HardStop.decide(25_000, 19_000, false, 0, false))
        assertEquals(HardStopAction.WAIT, HardStop.decide(25_000, 19_000, true, 0, false))
    }

    @Test fun liveVerdict() {
        assertEquals(LiveVerdict.OK, LiveCheck.judge(3, 300_000, 400.0, 250))
        assertEquals(LiveVerdict.OK, LiveCheck.judge(2, 262_144, 250.0, 250))
        assertEquals(LiveVerdict.ZOMBIE, LiveCheck.judge(1, 300_000, 900.0, 250))
        assertEquals(LiveVerdict.ZOMBIE, LiveCheck.judge(3, 1_000, 900.0, 250))
        assertEquals(LiveVerdict.SLOW, LiveCheck.judge(3, 300_000, 100.0, 250))
    }

    @Test fun twoConsecutiveFailuresSwitch() {
        val h = HealthHysteresis()
        assertFalse(h.onHealth(false))
        assertTrue(h.onHealth(false))
    }

    @Test fun successResetsFailures() {
        val h = HealthHysteresis()
        assertFalse(h.onHealth(false))
        assertFalse(h.onHealth(true))
        assertFalse(h.onHealth(false))
    }

    @Test fun liveHealthSwitchesOnlyAfterTwoConsecutiveBad() {
        val h = HealthHysteresis()
        assertFalse(h.onHealthVerdict("a", true))
        assertTrue(h.onHealthVerdict("a", true))
    }

    @Test fun liveHealthNonBadResetsStreak() {
        val h = HealthHysteresis()
        assertFalse(h.onHealthVerdict("a", true))
        assertFalse(h.onHealthVerdict("a", false))
        assertFalse(h.onHealthVerdict("a", true))
        assertTrue(h.onHealthVerdict("a", true))
    }

    @Test fun liveHealthStreakIsPerConfig() {
        val h = HealthHysteresis()
        assertFalse(h.onHealthVerdict("a", true))
        assertFalse(h.onHealthVerdict("b", true))
        assertTrue(h.onHealthVerdict("b", true))
    }

    @Test fun speedBelowGateSwitchesImmediately() {
        val h = HealthHysteresis()
        assertTrue(h.onSpeed(100.0, 250))
        assertFalse(h.onSpeed(250.0, 250))
    }

    @Test fun preferHoldAndCap() {
        val h = HealthHysteresis()
        assertFalse(h.mayPrefer(100.0, 110.0, 0))      // not 20% faster
        assertTrue(h.mayPrefer(100.0, 130.0, 0))
        h.recordSwitch(0)
        assertFalse(h.mayPrefer(100.0, 300.0, 10_000))  // hold 30 s
        assertTrue(h.mayPrefer(100.0, 300.0, 40_000))
        for (i in 1..5) h.recordSwitch(40_000L + i * 40_000L)
        assertFalse(h.mayPrefer(100.0, 300.0, 300_000)) // 6 in the hour
        assertTrue(h.mayPrefer(100.0, 300.0, 4_000_000)) // window slid
    }

    @Test fun firstWaveManualBeforeLastGoodBeforeRest() {
        val out = FirstWave.order(listOf("m1", "m2"), listOf("l1", "m1"), listOf("r1", "l1", "m2", "r2")) { it }
        assertEquals(listOf("m1", "m2", "l1", "r1", "r2"), out)
    }

    @Test fun consecutiveFailsCountsAndResets() {
        val h = HealthHysteresis()
        assertEquals(0, h.consecutiveFails())
        h.onHealth(false)
        assertEquals(1, h.consecutiveFails())
        h.onHealth(true)
        assertEquals(0, h.consecutiveFails())
    }

    @Test fun recheckPendingOnlyAfterFirstBad() {
        val h = HealthHysteresis()
        assertFalse(h.recheckPending("a"))
        h.onHealthVerdict("a", true)
        assertTrue(h.recheckPending("a"))
        assertFalse(h.recheckPending("b"))
        h.onHealthVerdict("a", true)
        assertFalse(h.recheckPending("a"))
    }

    @Test fun recheckPendingClearsOnGoodVerdict() {
        val h = HealthHysteresis()
        h.onHealthVerdict("a", true)
        h.onHealthVerdict("a", false)
        assertFalse(h.recheckPending("a"))
    }
}
