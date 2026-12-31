package com.v2ray.ang.automode.national

import org.junit.Assert.*
import org.junit.Test

class NationalArchiveTest {
    private val day = 86_400_000L
    private fun e(k: String, now: Long, t: ConfigTraits = ConfigTraits()) =
        ArchiveEntry(k, "fp$k", "net", NetworkState.NATIONAL_ONLY, t, now, now)

    @Test fun recordOnlyInNationalOrTiered() {
        assertTrue(NationalArchive.shouldRecord(NetworkState.NATIONAL_ONLY, true))
        assertTrue(NationalArchive.shouldRecord(NetworkState.TIERED, true))
        assertFalse(NationalArchive.shouldRecord(NetworkState.OPEN, true))
        assertFalse(NationalArchive.shouldRecord(NetworkState.FILTERED, true))
        assertFalse(NationalArchive.shouldRecord(NetworkState.TIERED, false))
    }
    @Test fun upsertBumpsPosterior() {
        val l = NationalArchive.record(emptyList(), e("a", 0), 0)
        val l2 = NationalArchive.record(l, e("a", 5), 5)
        assertEquals(1, l2.size); assertEquals(3.0, l2[0].alpha, 0.0)
    }
    @Test fun ttlSixtyDays() {
        val p = NationalArchive.prune(listOf(e("old", 0), e("new", 59 * day)), 61 * day)
        assertEquals(listOf("new"), p.map { it.key })
    }
    @Test fun capEvictsLowestScore() {
        var l = emptyList<ArchiveEntry>()
        l = NationalArchive.record(l, e("star", 0, ConfigTraits(starlinkIp = true)), 0)
        for (i in 0 until 250) l = NationalArchive.record(l, e("k$i", 0), 0)
        assertEquals(200, l.size); assertTrue(l.any { it.key == "star" })
    }
    @Test fun droppedOnlyAfterThreeConsecutiveFails() {
        val a = NationalArchive.applyRetest(e("a", 0), false, 1); assertNotNull(a)
        val b = NationalArchive.applyRetest(a!!, false, 2); assertNotNull(b)
        assertNull(NationalArchive.applyRetest(b!!, false, 3))
    }
    @Test fun successResetsStreak() {
        var x = NationalArchive.applyRetest(e("a", 0), false, 1)!!
        x = NationalArchive.applyRetest(x, false, 2)!!
        x = NationalArchive.applyRetest(x, true, 3)!!
        assertEquals(0, x.failStreak)
        assertNotNull(NationalArchive.applyRetest(x, false, 4))
    }
    @Test fun retestDueEveryTwoDays() {
        val a = e("a", 0).copy(lastTested = 0)
        val b = e("b", 0).copy(lastTested = 3 * day)
        assertEquals(listOf("a"), NationalArchive.dueForRetest(listOf(a, b), 4 * day).map { it.key })
    }
    @Test fun rankByPosterior() {
        val good = e("good", 0).copy(alpha = 9.0, beta = 1.0)
        val bad = e("bad", 0).copy(alpha = 1.0, beta = 5.0)
        assertEquals("good", NationalArchive.ranked(listOf(bad, good), 0).first().key)
    }
    @Test fun seedingByTraits() {
        assertNull(NationalArchive.seedEntry("x", "f", ConfigTraits(transport = "ws"), 0))
        assertNotNull(NationalArchive.seedEntry("x", "f", ConfigTraits(starlinkIp = true), 0))
        assertNotNull(NationalArchive.seedEntry("x", "f", ConfigTraits(dnstt = true), 0))
    }
    @Test fun stageOrderDnsttLast() {
        assertEquals(Stage.DNSTT, NationalArchive.stageOrder(NetworkState.NATIONAL_ONLY).last())
        assertEquals(Stage.ARCHIVE, NationalArchive.stageOrder(NetworkState.TIERED).first())
        assertTrue(NationalArchive.stageOrder(NetworkState.TOTAL).isEmpty())
        assertEquals(listOf(Stage.NORMAL), NationalArchive.stageOrder(NetworkState.OPEN))
    }
    @Test fun stageOrderFull() {
        val full = listOf(Stage.ARCHIVE, Stage.GOLDEN, Stage.STARLINK, Stage.FEED, Stage.WHITE_SNI, Stage.NORMAL, Stage.DNSTT)
        assertEquals(full, NationalArchive.stageOrder(NetworkState.NATIONAL_ONLY))
        assertEquals(full, NationalArchive.stageOrder(NetworkState.TIERED))
    }
}
