package com.v2ray.ang.automode.brain

import com.v2ray.ang.automode.brain.PreWarmPlan.Item
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreWarmPlanTest {
    @Test fun picksTopTwoByStability() {
        val p = PreWarmPlan.pick(listOf(Item("a", "h1", 443, 0.2), Item("b", "h2", 443, 0.9), Item("c", "h3", 443, 0.5)))
        assertEquals(listOf("b", "c"), p.map { it.guid })
    }

    @Test fun skipsInvalid_andCapsAtTwo() {
        val p = PreWarmPlan.pick(listOf(Item("a", "", 443, 0.9), Item("b", "h", 0, 0.8), Item("c", "h", 70000, 0.7),
            Item("d", "h4", 443, 0.1), Item("e", "h5", 443, 0.2), Item("f", "h6", 443, 0.3)))
        assertEquals(listOf("f", "e"), p.map { it.guid })
        assertEquals(0, PreWarmPlan.pick(emptyList()).size)
    }

    @Test fun debounce() {
        assertTrue(PreWarmPlan.mayRun(0L, 5L))
        assertFalse(PreWarmPlan.mayRun(1_000L, 1_000L + PreWarmPlan.MIN_GAP_MS - 1))
        assertTrue(PreWarmPlan.mayRun(1_000L, 1_000L + PreWarmPlan.MIN_GAP_MS))
        assertTrue(PreWarmPlan.mayRun(5_000L, 1_000L)) // clock went back
    }

    @Test fun budget_isSmall() {
        assertEquals(2, PreWarmPlan.TOP)
        assertTrue(PreWarmPlan.TOTAL_MS <= 4_000L)
        assertTrue(PreWarmPlan.STEP_MS <= 2_000)
    }

    @Test fun isIp() {
        assertTrue(PreWarmPlan.isIp("1.2.3.4"))
        assertTrue(PreWarmPlan.isIp("2001:db8::1"))
        assertFalse(PreWarmPlan.isIp("example.org"))
    }
}
