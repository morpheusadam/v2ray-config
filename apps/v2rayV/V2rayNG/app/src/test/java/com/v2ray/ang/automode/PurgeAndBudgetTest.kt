package com.v2ray.ang.automode

import com.v2ray.ang.automode.ai.StabilityLearner
import org.junit.Assert.*
import org.junit.Test

class PurgeAndBudgetTest {
    private val H = 3600_000L

    @Test fun pingExpiresAfterThirtyMinutes() {
        val now = 10 * H
        assertTrue(PingCensor.isFresh(now - 29 * 60_000, now))
        assertFalse(PingCensor.isFresh(now - 31 * 60_000, now))
    }

    @Test fun stabilityCapsAt2000AndDropsOld() {
        val s = StabilityLearner(null)
        val now = 100L * 24 * H
        for (i in 0 until 2500) s.survived("fp$i", "sub", "b", now - (i % 5) * H)
        s.survived("ancient", "sub", "b", now - 20L * 24 * H)
        val evicted = s.prune(now = now)
        assertTrue(evicted >= 501)
        assertTrue(s.stats("c:").size <= 2000)
        assertFalse(s.stats("c:").containsKey("ancient"))
    }

    @Test fun zombieExpiryPurged() {
        var t = 0L
        val b = ZombieBook { t }
        b.mark(b.keysOf("1.1.1.1", "443", "a", "s"), ZombieReason.FLAKY)
        b.mark(b.keysOf("1.1.1.1", "443", "a", "s"), ZombieReason.FLAKY)
        t += 13 * H
        assertEquals(1, b.purgeExpired())
        assertEquals(0, b.entries().size)
    }

    @Test fun setupBudgetFor5000ConfigsUnder500ms() {
        val book = ZombieBook()
        val items = (0 until 5000).map { Triple("10.${it / 250}.${it % 250}.1", "443", "id$it") }
        val t0 = System.nanoTime()
        val kept = ConfigDedupe.dedupe(items) { it }.filter { !book.isBlocked(book.keysOf(it.first, it.second, "", it.third)) }
        val sorted = kept.sortedByDescending { it.third.hashCode() }.take(100)
        val ms = (System.nanoTime() - t0) / 1_000_000
        assertEquals(100, sorted.size)
        assertTrue("setup took $ms ms", ms < 500)
    }
}
