package com.v2ray.ang.automode

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZombieWhitelistTest {
    private var t = 1_000_000_000_000L
    private fun book() = ZombieBook(v3 = true, now = { t })

    @Test
    fun whitelistBlocksSameIpPortCopies() {
        val b = book()
        val bad = b.keysOf("83.243.86.215", "8443", "durov.example.top", "uuid-a")
        b.mark(bad, ZombieReason.WHITELIST, "wifi1")
        assertTrue(b.isBlocked(bad, "wifi1"))
        // Same box listed by another sub with another uuid / sni.
        assertTrue(b.isBlocked(b.keysOf("83.243.86.215", "8443", "other.example.top", "uuid-b"), "mobile"))
        // A /24 neighbour on the same port.
        assertTrue(b.isBlocked(b.keysOf("83.243.86.216", "8443", "x.example.org", "uuid-c"), ""))
        // Same /24, other port: a different service, still allowed.
        assertFalse(b.isBlocked(b.keysOf("83.243.86.209", "8880", "", "uuid-d"), ""))
    }

    @Test
    fun secondWhitelistIsLongAndGlobal() {
        val b = book()
        val bad = b.keysOf("83.243.86.215", "8443", "durov.example.top", "uuid-a")
        b.mark(bad, ZombieReason.WHITELIST, "wifi1")
        t += 13 * ZombieBook.H
        assertFalse(b.isBlocked(bad, "otherNet")) // one look at a lossy line may be wrong
        b.mark(bad, ZombieReason.WHITELIST, "wifi1")
        t += 6 * 24 * ZombieBook.H
        assertTrue(b.isBlocked(bad, "otherNet"))
        assertFalse(b.isBlocked(b.keysOf("83.243.86.216", "8443", "x", "u"), "")) // /24 part ends after 48 h
        t += 2 * 24 * ZombieBook.H
        assertFalse(b.isBlocked(bad, ""))
    }

    @Test
    fun cloudflareAndDomainHostsGetNoSiblingBlock() {
        val b = book()
        b.mark(b.keysOf("104.16.1.1", "443", "a.example.com", "u1"), ZombieReason.WHITELIST, "")
        assertFalse(b.isBlocked(b.keysOf("104.16.1.1", "443", "b.example.com", "u2"), ""))
        b.mark(b.keysOf("cdn.example.com", "443", "a.example.com", "u1"), ZombieReason.WHITELIST, "")
        assertFalse(b.isBlocked(b.keysOf("cdn.example.com", "443", "c.example.com", "u3"), ""))
    }

    @Test
    fun serializeKeepsWhitelistSiblings() {
        val b = book()
        b.mark(b.keysOf("83.243.86.215", "8443", "s", "u"), ZombieReason.WHITELIST, "")
        val c = book(); c.load(b.serialize())
        assertTrue(c.isBlocked(c.keysOf("83.243.86.215", "8443", "s2", "u2"), ""))
    }
}
