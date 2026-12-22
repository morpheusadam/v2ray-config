package com.v2ray.ang.automode

import org.junit.Assert.*
import org.junit.Test

class PingCensorTest {
    @Test fun belowFloorOnlyForPositiveSmallPings() {
        assertTrue(PingCensor.belowFloor(80))
        assertFalse(PingCensor.belowFloor(120))
        assertFalse(PingCensor.belowFloor(0))
        assertFalse(PingCensor.belowFloor(-1))
    }

    @Test fun floorRaisedWhenThirdUnderBase() {
        val many = listOf(50L, 60L, 70L, 80L, 300L, 400L, 500L, 600L)
        assertEquals(PingCensor.RAISED_FLOOR_MS, PingCensor.floorFor(many))
        assertEquals(PingCensor.MIN_PLAUSIBLE_MS, PingCensor.floorFor(listOf(300L, 400L, 500L, 600L, 700L, 800L)))
        assertEquals(PingCensor.MIN_PLAUSIBLE_MS, PingCensor.floorFor(listOf(10L, 20L)))
    }

    @Test fun identicalClusterNeedsFourWithinTolerance() {
        val p = mapOf("a" to 300L, "b" to 301L, "c" to 300L, "d" to 302L, "e" to 700L)
        assertEquals(setOf("a", "b", "c", "d"), PingCensor.identicalCluster(p))
        val three = mapOf("a" to 300L, "b" to 301L, "c" to 300L, "e" to 700L)
        assertTrue(PingCensor.identicalCluster(three).isEmpty())
    }

    @Test fun suspectAndTiebreak() {
        val p = mapOf("a" to 90L, "b" to 400L)
        assertTrue(PingCensor.isSuspect(90, "a", p))
        assertFalse(PingCensor.isSuspect(400, "b", p))
        assertEquals(0.0, PingCensor.tiebreak(90, true), 0.0)
        assertTrue(PingCensor.tiebreak(100, false) > PingCensor.tiebreak(2000, false))
    }
}
