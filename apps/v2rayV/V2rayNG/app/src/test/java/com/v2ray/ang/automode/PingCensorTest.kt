package com.v2ray.ang.automode

import org.junit.Assert.*
import org.junit.Test

class PingCensorTest {
    @Test fun fastPingIsNotSuspectAnyMore() {
        assertEquals(0L, PingCensor.MIN_PLAUSIBLE_MS)
        assertFalse(PingCensor.belowFloor(80))
        assertFalse(PingCensor.belowFloor(1))
        assertFalse(PingCensor.belowFloor(0))
        assertFalse(PingCensor.isSuspect(90, "a", mapOf("a" to 90L, "b" to 400L)))
    }

    @Test fun noGeneralFloorEvenWhenManyAreFast() {
        val many = listOf(50L, 60L, 70L, 80L, 300L, 400L, 500L, 600L)
        assertEquals(PingCensor.MIN_PLAUSIBLE_MS, PingCensor.floorFor(many))
        assertEquals(PingCensor.MIN_PLAUSIBLE_MS, PingCensor.floorFor(listOf(10L, 20L)))
        assertTrue(PingCensor.belowFloor(10, PingCensor.IRAN_FLOOR_MS))
    }

    @Test fun identicalClusterNeedsFourWithinTolerance() {
        val p = mapOf("a" to 300L, "b" to 301L, "c" to 300L, "d" to 302L, "e" to 700L)
        assertEquals(setOf("a", "b", "c", "d"), PingCensor.identicalCluster(p))
        val three = mapOf("a" to 300L, "b" to 301L, "c" to 300L, "e" to 700L)
        assertTrue(PingCensor.identicalCluster(three).isEmpty())
    }

    @Test fun suspectIsIdenticalClusterOnlyAndTiebreak() {
        val same = mapOf("a" to 300L, "b" to 301L, "c" to 300L, "d" to 302L, "e" to 700L)
        assertTrue(PingCensor.isSuspect(300, "a", same))
        assertFalse(PingCensor.isSuspect(700, "e", same))
        assertEquals(0.0, PingCensor.tiebreak(90, true), 0.0)
        assertTrue(PingCensor.tiebreak(100, false) > PingCensor.tiebreak(2000, false))
    }
}
