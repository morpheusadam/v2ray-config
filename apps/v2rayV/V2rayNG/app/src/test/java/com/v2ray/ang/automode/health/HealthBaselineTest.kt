package com.v2ray.ang.automode.health

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthBaselineTest {
    private var t = 1_000_000_000L
    private fun book(max: Int = 300) = HealthBaseline({ t }, max)

    @Test fun ewmaMovesByAlpha() {
        val b = book()
        b.update("k", "n", 200, 1000.0)
        b.update("k", "n", 300, 2000.0)
        val s = b.get("k", "n")!!
        assertEquals(230.0, s.rttMs, 0.001) // 0.3*300 + 0.7*200
        assertEquals(1300.0, s.kbps, 0.001)
        assertEquals(30.0, s.rttDev, 0.001) // 0.3*|300-200|
        assertEquals(2, s.samples)
    }

    @Test fun staleEntriesAreIgnored() {
        val b = book()
        b.update("k", "n", 200, 1000.0)
        t += HealthBaseline.STALE_MS + 1
        assertNull(b.get("k", "n"))
    }

    @Test fun perNetworkSeparation() {
        val b = book()
        repeat(3) { b.update("k", "wifi", 100, 3000.0) }
        repeat(3) { b.update("k", "mobile", 400, 500.0) }
        assertEquals(100.0, b.get("k", "wifi")!!.rttMs, 0.001)
        assertEquals(400.0, b.get("k", "mobile")!!.rttMs, 0.001)
        assertNull(b.get("k", "other"))
    }

    @Test fun capEvictsOldestByUpdated() {
        val b = book(max = 3)
        for (i in 1..4) { t += 10; b.update("k$i", "n", 100, 0.0) }
        assertEquals(3, b.size())
        assertNull(b.get("k1", "n"))
        assertNotNull(b.get("k4", "n"))
    }

    @Test fun badSampleIsNotMergedAndSecondStrikeHandsOff() {
        val b = book()
        repeat(4) { b.observe("k", "n", 200, 1000.0) }
        val before = b.get("k", "n")!!
        val o1 = b.observe("k", "n", 900, 100.0)
        assertEquals(Health.BAD, o1.verdict)
        assertFalse(o1.strikeHandoff)
        assertEquals(before, b.get("k", "n"))
        t += 3_600_000
        val o2 = b.observe("k", "n", 900, 100.0)
        assertTrue(o2.strikeHandoff)
        assertEquals(before.rttMs, b.get("k", "n")!!.rttMs, 0.0001)
    }

    @Test fun strikesOlderThan24hDoNotCount() {
        val b = book()
        repeat(4) { b.observe("k", "n", 200, 1000.0) }
        b.observe("k", "n", 900, 100.0)
        t += 25 * 3_600_000L
        // entry still fresh (14 d), but the first strike expired
        assertFalse(b.observe("k", "n", 900, 100.0).strikeHandoff)
    }

    @Test fun degradedMergesGentlyAndDemotes() {
        val b = book()
        repeat(4) { b.observe("k", "n", 200, 1000.0) }
        val o = b.observe("k", "n", 400, 1000.0)
        assertEquals(Health.DEGRADED, o.verdict)
        assertEquals(220.0, b.get("k", "n")!!.rttMs, 0.001) // alpha 0.1
        assertTrue(b.isDemotedLite("k", "n"))
        t += HealthBaseline.DEMOTE_MS + 1
        assertFalse(b.isDemotedLite("k", "n"))
    }

    @Test fun serializeRoundTrip() {
        val b = book()
        repeat(3) { b.update("k", "n", 200, 1000.0) }
        b.strike("k", "n")
        val c = book().also { it.load(b.serialize()) }
        assertEquals(b.get("k", "n"), c.get("k", "n"))
    }
}
