package com.v2ray.ang.automode.sup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StandbyLogicTest {
    private fun c(g: String, tier: Int = 0, score: Double = 0.0, fp: String = "fp-$g", sub: String? = null, demoted: Boolean = false, blocked: Boolean = false) =
        StandbyCand(g, fp, tier, score, sub, demoted, blocked)

    @Test fun picksBestTierThenScore() {
        val r = StandbyLogic.pick(listOf(c("a", 1, 900.0), c("b", 0, 100.0), c("c", 0, 300.0)), "live", "fp-live", null, emptySet())
        assertEquals("c", r?.guid)
    }

    @Test fun neverPicksLiveGuidOrSameFingerprint() {
        val r = StandbyLogic.pick(listOf(c("live"), c("twin", fp = "fp-live"), c("ok", tier = 2)), "live", "fp-live", null, emptySet())
        assertEquals("ok", r?.guid)
    }

    @Test fun skipsBlockedSkippedAndSameSlash24() {
        val list = listOf(c("blk", blocked = true), c("sk"), c("net", sub = "1.2.3"), c("dom", sub = null, tier = 1), c("far", sub = "9.9.9", tier = 2))
        val r = StandbyLogic.pick(list, "live", "fp-live", "1.2.3", setOf("sk"))
        assertEquals("dom", r?.guid)
    }

    @Test fun demotedGoesLast() {
        val r = StandbyLogic.pick(listOf(c("d", 0, 999.0, demoted = true), c("n", 2, 1.0)), null, null, null, emptySet())
        assertEquals("n", r?.guid)
    }

    @Test fun nothingLeftGivesNull() {
        assertNull(StandbyLogic.pick(listOf(c("live")), "live", "fp-live", null, emptySet()))
    }

    @Test fun subnet24() {
        assertEquals("10.0.5", StandbyLogic.subnet24("10.0.5.77"))
        assertNull(StandbyLogic.subnet24("example.com"))
        assertNull(StandbyLogic.subnet24("1.2.3.999"))
        assertNull(StandbyLogic.subnet24(null))
    }

    @Test fun validityExpiresAfterTenMinutes() {
        val s = Standby("b", "fp-b", 1_000, 500.0)
        assertTrue(StandbyLogic.isValid(s, 1_000 + 599_999, "live", "fp-live"))
        assertFalse(StandbyLogic.isValid(s, 1_000 + 600_001, "live", "fp-live"))
        assertFalse(StandbyLogic.isValid(null, 0, "live", null))
        // it became the live config (or its twin): no longer a standby
        assertFalse(StandbyLogic.isValid(s, 2_000, "b", "fp-b"))
        assertFalse(StandbyLogic.isValid(s, 2_000, "live", "fp-b"))
    }

    @Test fun firstRunWaitsTwoMinutesAfterConnect() {
        assertFalse(StandbyLogic.due(null, 119_000, 0, 0, "live", null))
        assertTrue(StandbyLogic.due(null, 120_000, 0, 0, "live", null))
    }

    @Test fun attemptsAreRateCappedToThreeMinutes() {
        assertFalse(StandbyLogic.due(null, 200_000, 100_000, 0, "live", null))
        assertTrue(StandbyLogic.due(null, 280_000, 100_000, 0, "live", null))
    }

    @Test fun freshStandbyIsNotRefreshedAgingOneIs() {
        val s = Standby("b", "fp-b", 300_000, 500.0)
        assertFalse(StandbyLogic.due(s, 400_000, 300_000, 0, "live", null))
        assertFalse(StandbyLogic.due(s, 300_000 + 419_000, 0, 0, "live", null))
        assertTrue(StandbyLogic.due(s, 300_000 + 420_000, 0, 0, "live", null))
    }

    @Test fun backgroundRulesFollowMeteredAndBattery() {
        assertTrue(StandbyLogic.canRun(metered = false, batteryLow = true))
        assertTrue(StandbyLogic.canRun(metered = true, batteryLow = false))
        assertFalse(StandbyLogic.canRun(metered = true, batteryLow = true))
        assertTrue(StandbyLogic.withinBudget(false, 99_000_000))
        assertTrue(StandbyLogic.withinBudget(true, 2_000_000))
        assertFalse(StandbyLogic.withinBudget(true, 2_800_000))
    }

    @Test
    fun ownServersComeFirstAlsoBlockedOrNextToTheLiveOne() {
        fun c(g: String, tier: Int, subnet: String?, blocked: Boolean = false) =
            StandbyCand(guid = g, fp = g, tier = tier, score = 0.0, subnet = subnet, demoted = false, blocked = blocked)
        val all = listOf(c("gold", 0, "2.2.2"), c("near", 0, "1.1.1"), c("mine", 2, "1.1.1", blocked = true))
        assertEquals(listOf("mine", "gold"), StandbyLogic.order(all, "live", "live", "1.1.1", emptySet(), setOf("mine")).map { it.guid })
        assertEquals(listOf("gold"), StandbyLogic.order(all, "live", "live", "1.1.1", emptySet()).map { it.guid })
    }
}
