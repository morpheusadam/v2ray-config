package com.v2ray.ang.automode

import org.junit.Assert.*
import org.junit.Test

class StreamingPipelineTest {
    private val H = 3600_000L

    @Test fun freshnessGateIs24Hours() {
        val now = 100 * H
        assertTrue(SubFreshness.isFresh(now - 23 * H, now))
        assertFalse(SubFreshness.isFresh(now - 25 * H, now))
        assertFalse("never fetched = stale", SubFreshness.isFresh(0, now))
    }

    @Test fun feedHandsOutBatchesInOrderAndClosesCleanly() {
        val f = CandidateFeed<String>()
        assertTrue(f.isOpen)
        assertNull(f.poll())
        f.offer(listOf("a", "b"))
        f.offer(listOf("c"))
        assertEquals(listOf("a", "b", "c"), generateSequence { f.poll() }.toList())
        f.close()
        assertFalse(f.isOpen)
        assertTrue(f.isEmpty())
    }

    @Test fun speedSignalNudgesTheScoreButNeverBeyondItsWeight() {
        val base = 0.4
        assertEquals(base, FastPlan.withSpeed(base, 0.0), 1e-9)
        assertEquals(base + FastPlan.SPEED_WEIGHT, FastPlan.withSpeed(base, 1.0), 1e-9)
        assertEquals("signal is clamped", base + FastPlan.SPEED_WEIGHT, FastPlan.withSpeed(base, 7.0), 1e-9)
        assertTrue(FastPlan.withSpeed(0.4, 0.8) > FastPlan.withSpeed(0.4, 0.1))
    }
}
