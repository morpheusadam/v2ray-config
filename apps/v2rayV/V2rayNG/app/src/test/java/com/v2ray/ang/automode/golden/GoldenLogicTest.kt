package com.v2ray.ang.automode.golden

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoldenLogicTest {
    private val H = 3_600_000L
    private val D = GoldenLogic.DAY_MS
    private fun pass(l: List<GoldenEntry>, t: Long, kbps: Double = 800.0, key: String = "k") =
        GoldenLogic.onPass(l, key, "lbl", "{}", kbps, t)

    @Test fun threeSessionsOver24hPromote() {
        var l = pass(emptyList(), 0)
        l = pass(l, 2 * H)
        assertFalse(l[0].golden)
        l = pass(l, 25 * H)
        assertTrue(l[0].golden)
        assertEquals(3, l[0].sessions)
    }

    @Test fun threeSessionsInsideADayDoNot() {
        var l = pass(emptyList(), 0)
        l = pass(l, 2 * H); l = pass(l, 4 * H)
        assertFalse(l[0].golden)
    }

    @Test fun closePassesAreOneSession() {
        var l = pass(emptyList(), 0)
        l = pass(l, 5 * 60_000L); l = pass(l, 10 * 60_000L)
        assertEquals(1, l[0].sessions)
    }

    @Test fun failsOnDifferentDaysRemove() {
        var l = pass(emptyList(), 0)
        l = GoldenLogic.onFail(l, "k", D)
        l = GoldenLogic.onFail(l, "k", D + H) // same day: no extra count
        assertEquals(1, l.size)
        l = GoldenLogic.onFail(l, "k", 2 * D)
        assertEquals(1, l.size)
        l = GoldenLogic.onFail(l, "k", 3 * D)
        assertTrue(l.isEmpty())
    }

    @Test fun passResetsFailStreak() {
        var l = pass(emptyList(), 0)
        l = GoldenLogic.onFail(l, "k", D); l = GoldenLogic.onFail(l, "k", 2 * D)
        l = pass(l, 2 * D + H)
        l = GoldenLogic.onFail(l, "k", 3 * D)
        assertEquals(1, l.size)
    }

    @Test fun twoZombiesRemove() {
        var l = pass(emptyList(), 0)
        l = GoldenLogic.onZombie(l, "k"); assertEquals(1, l.size)
        l = GoldenLogic.onZombie(l, "k"); assertTrue(l.isEmpty())
    }

    @Test fun rankPrefersSpeedAndRecency() {
        val fast = GoldenEntry("a", "", "", 0, 10 * D, 0, 0, speeds = listOf(2000.0), alpha = 5.0, beta = 1.0, golden = true)
        val slow = fast.copy(key = "b", speeds = listOf(100.0))
        val old = fast.copy(key = "c", lastOk = 0)
        val now = 10 * D
        assertTrue(GoldenLogic.rank(fast, now) > GoldenLogic.rank(slow, now))
        assertTrue(GoldenLogic.rank(fast, now) > GoldenLogic.rank(old, now))
    }

    @Test fun pruneCapsGoldenAndDropsStaleCandidates() {
        val now = 100 * D
        val gold = (1..25).map { GoldenEntry("g$it", "", "", 0, now, now, now, speeds = listOf(it * 100.0), golden = true) }
        val stale = GoldenEntry("s", "", "", 0, now - 20 * D, 0, 0)
        val out = GoldenLogic.prune(gold + stale, now)
        assertEquals(GoldenLogic.CAP, out.count { it.golden })
        assertFalse(out.any { it.key == "s" })
        assertTrue(out.any { it.key == "g25" })
    }

    @Test fun reverifyOnlyDueGolden() {
        val now = 10 * D
        val a = GoldenEntry("a", "", "", 0, now, now - 2 * D, 0, golden = true)
        val b = a.copy(key = "b", lastCheck = now - H)
        val c = a.copy(key = "c", golden = false)
        assertEquals(listOf("a"), GoldenLogic.dueForReverify(listOf(a, b, c), now).map { it.key })
    }

    @Test fun serializeRoundTripWithAwkwardText() {
        val e = GoldenEntry("k", "la\tbel\nx\\", "{\"a\":\"b\\n\"}\t", 1, 2, 3, 4, 5, 2.5, 1.5, listOf(1.0, 2.5), true, 2, 7, 1)
        val back = GoldenLogic.parse(GoldenLogic.serialize(listOf(e, e.copy(key = "k2"))))
        assertEquals(listOf(e, e.copy(key = "k2")), back)
    }
}
