package com.v2ray.ang.automode

import org.junit.Assert.assertEquals
import org.junit.Test

class LineLatencyTest {
    private fun feed(net: String, ms: Long, n: Int, now: Long) = repeat(n) { LineLatency.record(net, ms, now) }

    @Test fun normalLineKeepsEveryBudgetAndSlowLineStretchesIt() {
        val now = 1_000_000_000L
        feed("a", 900, 3, now)
        assertEquals("too few samples", 1.0, LineLatency.factor(now), 1e-9)
        feed("b", 170, 8, now)
        assertEquals("normal line", 1.0, LineLatency.factor(now), 1e-9)
        feed("c", 500, 8, now)
        assertEquals(2.0, LineLatency.factor(now), 1e-9)
        feed("c", 5_000, 16, now)
        assertEquals("capped", 3.0, LineLatency.factor(now), 1e-9)
        assertEquals("stale", 1.0, LineLatency.factor(now + 6 * 60_000L), 1e-9)
        feed("d", 170, 1, now)
        assertEquals("new network starts over", 1.0, LineLatency.factor(now), 1e-9)
    }
}
