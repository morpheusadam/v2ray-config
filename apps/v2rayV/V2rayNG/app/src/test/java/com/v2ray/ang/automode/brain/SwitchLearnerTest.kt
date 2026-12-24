package com.v2ray.ang.automode.brain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SwitchLearnerTest {
    private val D = SwitchLearner.Factors.DEFAULT

    @Test fun default_isTodaysConstants() {
        assertEquals(1.0, D.gateFactor, 0.0)
        assertEquals(0.25, D.slowFraction, 0.0)
        assertEquals(1.2, D.preferRatio, 0.0)
    }

    @Test fun noData_orFewSamples_isDefault() {
        assertEquals(D, SwitchLearner.factors(emptyList()))
        assertEquals(D, SwitchLearner.factors(List(SwitchLearner.MIN_SAMPLES - 1) { 500.0 }))
        assertEquals(D, SwitchLearner(MemKV()).factorsFor("op:1"))
    }

    @Test fun steadyLine_loosensGate_tightensPrefer_within30() {
        val f = SwitchLearner.factors(List(30) { 1000.0 + (it % 3) })
        assertEquals(1.0, f.gateFactor, 0.0) // a steady line never makes the gate stricter than today's
        assertTrue(f.slowFraction in 0.25..0.325 + 1e-9 || f.slowFraction in 0.175..0.25)
        assertTrue(f.preferRatio >= 1.05)
        assertTrue(f.preferRatio <= 1.2)
    }

    @Test fun unevenLine_neverLeavesBand() {
        val s = (1..40).map { if (it % 2 == 0) 100.0 else 4000.0 }
        val f = SwitchLearner.factors(s)
        assertTrue(f.gateFactor in 0.7..1.0)
        assertTrue(f.slowFraction in 0.25 * 0.7..0.25 * 1.3)
        assertTrue(f.preferRatio in 1.05..1.2 * 1.3)
    }

    @Test fun anySamples_alwaysBounded() {
        val sets = listOf(List(20) { 1.0 }, List(20) { 1e9 }, (1..20).map { it * 37.0 }, List(20) { 0.0 })
        for (s in sets) {
            val f = SwitchLearner.factors(s)
            assertTrue(f.gateFactor in 0.7..1.0)
            assertTrue(f.slowFraction in 0.175..0.325)
            assertTrue(f.preferRatio in 1.05..1.56 + 1e-9)
        }
    }

    @Test fun storeRoundTrip_windowAndStale() {
        val kv = MemKV()
        val l = SwitchLearner(kv)
        repeat(60) { l.add("op:1", 500.0 + it, now = 10L) }
        assertEquals(SwitchLearner.WINDOW, SwitchLearner(kv).samples("op:1", now = 10L).size)
        assertTrue(SwitchLearner(kv).samples("op:1", now = 10L + SwitchLearner.STALE_MS + 1).isEmpty())
        l.add("unknown", 500.0)
        l.add("op:2", 0.0)
        assertTrue(l.samples("unknown").isEmpty() && l.samples("op:2").isEmpty())
    }

    @Test fun helpers_withoutStore_giveToday() {
        assertEquals(0L, LearnedSwitch.gateKBps(0L, "op:1")) // gate 0 stays 0
        assertEquals(100L, LearnedSwitch.gateKBps(100L, "op:1"))
        assertEquals(0.25, LearnedSwitch.slowFraction("op:1"), 0.0)
        assertEquals(1.2, LearnedSwitch.preferRatio("op:1"), 0.0)
        LearnedSwitch.record("op:1", 300.0)
    }
}
