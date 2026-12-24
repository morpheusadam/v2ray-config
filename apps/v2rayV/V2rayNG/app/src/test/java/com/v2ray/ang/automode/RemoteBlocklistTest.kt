package com.v2ray.ang.automode

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteBlocklistTest {
    private val now = 1_800_000_000_000L
    private fun iso(ms: Long) = java.time.Instant.ofEpochMilli(ms).toString()
    private fun book() = ZombieBook(v3 = true, now = { now })

    @Test
    fun parsesShapeAndCapsExpiry() {
        val far = iso(now + 30L * 24 * 3_600_000)
        val soon = iso(now + 3_600_000)
        val p = RemoteBlocklist.parse("""{"hosts":{"1.2.3.4:443":"$far","5.6.7.8:8443":"$soon"},"nets":{"9.9.9.0:443":"$far"}}""", now)
        assertEquals(2, p.hosts.size)
        assertEquals(now + RemoteBlocklist.HOST_CAP_MS, p.hosts.first { it.key == "1.2.3.4:443" }.untilMs)
        assertEquals(now + 3_600_000, p.hosts.first { it.key == "5.6.7.8:8443" }.untilMs)
        assertEquals("9.9.9:443", p.nets.single().key)
        assertEquals(now + RemoteBlocklist.NET_CAP_MS, p.nets.single().untilMs)
    }

    @Test
    fun dropsExpiredAndMalformed() {
        val past = iso(now - 1000)
        val p = RemoteBlocklist.parse("""{"hosts":{"1.2.3.4:443":"$past","bad":"x"},"nets":{}}""", now)
        assertTrue(p.hosts.isEmpty())
        for (s in listOf(null, "", "not json", "[]", "{}", """{"hosts":5}""")) {
            val q = RemoteBlocklist.parse(s, now)
            assertTrue(q.hosts.isEmpty() && q.nets.isEmpty())
        }
    }

    @Test
    fun expiryFormats() {
        assertEquals(1_800_000_000_000L, RemoteBlocklist.parseExpiry("2027-01-15T08:00:00Z"))
        assertEquals(1_800_000_000_000L, RemoteBlocklist.parseExpiry("2027-01-15T08:00:00+00:00"))
        assertEquals(1_800_000_000_000L, RemoteBlocklist.parseExpiry("2027-01-15 08:00:00"))
        assertEquals(1_800_000_000_000L, RemoteBlocklist.parseExpiry("1800000000"))
        assertEquals(1_800_000_000_000L, RemoteBlocklist.parseExpiry("1800000000000"))
        assertEquals(null, RemoteBlocklist.parseExpiry("soon"))
    }

    @Test
    fun applyRemoteBlocksHostAndNetThenReplaces() {
        val b = book()
        val exp = iso(now + 3_600_000)
        b.applyRemote(RemoteBlocklist.parse("""{"hosts":{"1.2.3.4:443":"$exp"},"nets":{"9.9.9.0:8443":"$exp"}}""", now))
        assertTrue(b.isBlocked(b.keysOf("1.2.3.4", "443", "a.example", "u1"), ""))
        assertFalse(b.isBlocked(b.keysOf("1.2.3.5", "443", "", "u2"), ""))   // host entry: no /24 spill
        assertFalse(b.isBlocked(b.keysOf("1.2.3.4", "8443", "", "u3"), ""))  // other port
        assertTrue(b.isBlocked(b.keysOf("9.9.9.77", "8443", "", "u4"), ""))  // net entry
        assertFalse(b.isBlocked(b.keysOf("9.9.9.77", "443", "", "u5"), ""))
        // a fresh list replaces the previous remote marks
        b.applyRemote(RemoteBlocklist.parse("""{"hosts":{"2.2.2.2:443":"$exp"},"nets":{}}""", now))
        assertFalse(b.isBlocked(b.keysOf("1.2.3.4", "443", "", "u1"), ""))
        assertTrue(b.isBlocked(b.keysOf("2.2.2.2", "443", "", "u6"), ""))
    }

    @Test
    fun applyRemoteKeepsLocalMarksAndExpires() {
        val b = book()
        val local = b.keysOf("7.7.7.7", "443", "l.example", "ul")
        b.mark(local, ZombieReason.WHITELIST, "")
        b.applyRemote(RemoteBlocklist.parse("""{"hosts":{},"nets":{}}""", now))
        assertTrue(b.isBlocked(local, ""))
    }

    @Test
    fun verifiedSourcePinnedFirst() {
        val v = AutoModeSource(url = AutoModeNetwork.VERIFIED_SOURCE_URL)
        val a = AutoModeSource(url = "https://x/a"); val c = AutoModeSource(url = "https://x/c")
        val out = AutoModeSourceManager.pinVerifiedFirst(listOf(a, c), listOf(a, v, c))
        assertEquals(listOf(v, a, c), out)
        assertEquals(listOf(a, c), AutoModeSourceManager.pinVerifiedFirst(listOf(a, c), listOf(a, c)))
    }
}
