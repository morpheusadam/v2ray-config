package com.v2ray.ang.automode.sup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupervisorLogicTest {
    @Test fun firstSwitchAllowed() {
        assertEquals(SwitchDecision.Allow, SwitchGovernor().decide(SwitchReason.HARD_FAIL, 1_000))
    }

    @Test fun secondSwitchWithin20sIsDeferred() {
        val g = SwitchGovernor()
        g.recordSwitch(SwitchReason.HEALTH, 100_000)
        assertEquals(SwitchDecision.Defer(120_000), g.decide(SwitchReason.HEALTH, 110_000))
        assertEquals(SwitchDecision.Allow, g.decide(SwitchReason.HEALTH, 120_000))
    }

    @Test fun threeSwitchesInTwoMinutesPause() {
        val g = SwitchGovernor()
        g.recordSwitch(SwitchReason.HEALTH, 0)
        g.recordSwitch(SwitchReason.HARD_FAIL, 25_000)
        g.recordSwitch(SwitchReason.HEALTH, 50_000)
        assertEquals(SwitchDecision.Paused(170_000), g.decide(SwitchReason.HEALTH, 80_000))
        assertEquals(SwitchDecision.Paused(170_000), g.decide(SwitchReason.ZOMBIE, 169_999))
        assertEquals(SwitchDecision.Allow, g.decide(SwitchReason.HEALTH, 170_000))
    }

    @Test fun switchesFarApartNeverPause() {
        val g = SwitchGovernor()
        var t = 0L
        repeat(10) { g.recordSwitch(SwitchReason.HEALTH, t); t += 60_001 }
        assertEquals(SwitchDecision.Allow, g.decide(SwitchReason.HEALTH, t))
    }

    @Test fun manualBypassesDebounceAndPause() {
        val g = SwitchGovernor()
        g.recordSwitch(SwitchReason.HEALTH, 0)
        g.recordSwitch(SwitchReason.HEALTH, 25_000)
        g.recordSwitch(SwitchReason.HEALTH, 50_000)
        assertTrue(g.decide(SwitchReason.HEALTH, 60_000) is SwitchDecision.Paused)
        assertEquals(SwitchDecision.Allow, g.decide(SwitchReason.MANUAL, 60_000))
        g.recordSwitch(SwitchReason.MANUAL, 60_000)
        // a manual pick lifts the pause (the user chose, the chain starts over) but keeps the 20 s gap
        assertEquals(SwitchDecision.Defer(80_000), g.decide(SwitchReason.HEALTH, 61_000))
        assertEquals(SwitchDecision.Allow, g.decide(SwitchReason.HEALTH, 80_000))
    }

    @Test fun manualSwitchesDoNotCountTowardPause() {
        val g = SwitchGovernor()
        repeat(5) { g.recordSwitch(SwitchReason.MANUAL, it * 1_000L) }
        assertEquals(SwitchDecision.Allow, g.decide(SwitchReason.HEALTH, 100_000))
    }

    @Test fun quickRecheckTimings() {
        assertEquals(LiveTiming.HEALTH_MS, LiveTiming.nextHealthDelay(0))
        assertEquals(LiveTiming.HARD_RECHECK_MS, LiveTiming.nextHealthDelay(1))
        // hard failure is decided within ~60 s even when every probe burns its 4 s cap... 3 targets x 4 s = 12 s
        assertTrue(LiveTiming.hardFailBudgetMs(12_000) <= 61_000)
    }

    @Test fun planNeverTargetsTheLiveConfig() {
        assertFalse(SwitchPlan.usable("a", "a"))
        assertFalse(SwitchPlan.usable(null, "a"))
        assertFalse(SwitchPlan.usable("", "a"))
        assertTrue(SwitchPlan.usable("b", "a"))
    }
}
