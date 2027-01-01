package com.v2ray.ang.automode

import com.v2ray.ang.automode.store.BookBackend
import com.v2ray.ang.automode.store.MmkvBook
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.locks.ReentrantLock

class ZombieBookV3Test {
    private val H = 3_600_000L
    private var t = 10_000_000L
    private val book = ZombieBook(true) { t }
    private fun k(host: String, port: String = "443", sni: String = "a.com", s: String = "pw") = book.keysOf(host, port, sni, s)

    @Test fun timeoutIsPerNetwork() {
        val x = k("1.1.1.1")
        book.mark(x, ZombieReason.TIMEOUT, "op:1")
        assertTrue(book.isBlocked(x, "op:1"))
        assertFalse(book.isBlocked(x, "wifi:9"))
        assertFalse(book.isBlocked(x))
    }

    @Test fun timeoutEscalatesTwoTwelveFortyEight() {
        val x = k("1.1.1.1")
        book.mark(x, ZombieReason.TIMEOUT, "n")
        t += 3 * H; assertFalse(book.isBlocked(x, "n"))
        book.mark(x, ZombieReason.TIMEOUT, "n")
        t += 11 * H; assertTrue(book.isBlocked(x, "n"))
        t += 2 * H; assertFalse(book.isBlocked(x, "n"))
        book.mark(x, ZombieReason.TIMEOUT, "n")
        t += 47 * H; assertTrue(book.isBlocked(x, "n"))
        t += 2 * H; assertFalse(book.isBlocked(x, "n"))
        book.mark(x, ZombieReason.TIMEOUT, "n") // stays at the 48 h step
        t += 47 * H; assertTrue(book.isBlocked(x, "n"))
    }

    @Test fun timeoutsAloneOnlyPushAServerBack() {
        val x = k("1.1.1.1")
        assertEquals(0, book.timeouts(x, "n"))
        book.mark(x, ZombieReason.TIMEOUT, "n")
        assertEquals(1, book.timeouts(x, "n"))
        book.mark(k("2.2.2.2"), ZombieReason.NOT_TLS, "n") // same sni:port is refused now
        assertEquals(0, book.timeouts(x, "n"))
    }
    @Test fun firstTimeoutsDoNotBlockTheSubnet() {
        for (i in 1..3) book.mark(k("9.9.9.$i", sni = "s$i.com", s = "p$i"), ZombieReason.TIMEOUT, "n")
        assertFalse(book.isBlocked(k("9.9.9.9", sni = "z.com", s = "z"), "n"))
        for (i in 1..3) book.mark(k("9.9.9.$i", sni = "s$i.com", s = "p$i"), ZombieReason.TIMEOUT, "n")
        assertTrue(book.isBlocked(k("9.9.9.9", sni = "z.com", s = "z"), "n"))
    }
    @Test fun tlsFailureIsPerNetworkToo() {
        val x = k("1.1.1.1")
        book.mark(x, ZombieReason.TLS_HANDSHAKE_FAILURE, "n")
        assertTrue(book.isBlocked(x, "n"))
        assertFalse(book.isBlocked(x, "other"))
    }

    @Test fun nonNetworkReasonsStayGlobal() {
        val x = k("1.1.1.1")
        book.mark(x, ZombieReason.CONN_REFUSED, "n")
        assertTrue(book.isBlocked(x, "other"))
        assertTrue(book.isBlocked(x))
    }

    @Test fun slowIsDemotedFirstTrashedAfterTwoSamples() {
        val x = k("1.1.1.1")
        book.mark(x, ZombieReason.FLAKY, "n")
        assertFalse(book.isBlocked(x, "n"))
        assertTrue(book.isDemoted(x))
        assertEquals(0, book.count())
        t += H
        book.mark(x, ZombieReason.FLAKY, "n")
        assertTrue(book.isBlocked(x, "n"))
        assertTrue(book.isBlocked(x, "other")) // slow trash is global
        assertFalse(book.isDemoted(x))
        t += 13 * H
        assertFalse(book.isBlocked(x, "n"))
    }

    @Test fun oldSlowSampleExpires() {
        val x = k("1.1.1.1")
        book.mark(x, ZombieReason.FLAKY)
        t += 25 * H
        book.mark(x, ZombieReason.FLAKY)
        assertFalse(book.isBlocked(x)) // second sample is a new first sample
        assertTrue(book.isDemoted(x))
    }

    @Test fun uuidNeedsThreeDistinctHosts() {
        book.mark(k("1.1.1.1", s = "uu"), ZombieReason.TLS_HANDSHAKE_FAILURE, "n")
        book.mark(k("2.2.2.2", "8443", "b.com", "uu"), ZombieReason.TLS_HANDSHAKE_FAILURE, "n")
        val victim = k("9.9.9.9", "2053", "zz.com", "uu")
        assertFalse(book.isBlocked(victim, "n"))
        book.mark(k("3.3.3.3", "9443", "c.com", "uu"), ZombieReason.TLS_HANDSHAKE_FAILURE, "n")
        assertTrue(book.isBlocked(victim, "n"))
        assertFalse(book.isBlocked(victim, "other"))
    }

    @Test fun sameHostOnTwoPortsCountsOnce() {
        book.mark(k("1.1.1.1", "443", "a.com", "uu"), ZombieReason.TLS_HANDSHAKE_FAILURE, "n")
        book.mark(k("1.1.1.1", "8443", "b.com", "uu"), ZombieReason.TLS_HANDSHAKE_FAILURE, "n")
        book.mark(k("1.1.1.1", "2053", "c.com", "uu"), ZombieReason.TLS_HANDSHAKE_FAILURE, "n")
        assertFalse(book.isBlocked(k("9.9.9.9", "1", "zz.com", "uu"), "n"))
    }

    @Test fun legacyModeKeepsOldRules() {
        val old = ZombieBook(false) { t }
        val x = old.keysOf("1.1.1.1", "443", "a.com", "pw")
        old.mark(x, ZombieReason.TLS_HANDSHAKE_FAILURE, "n")
        assertTrue(old.isBlocked(x, "other"))
        assertTrue(old.isBlocked(old.keysOf("8.8.8.8", "8443", "d.com", "pw"), "other"))
        val f = old.keysOf("5.5.5.5", "443", "e.com", "q")
        old.mark(f, ZombieReason.FLAKY)
        assertTrue(old.isBlocked(f))
    }

    private fun fill(b: ZombieBook, vararg e: Triple<String, ZombieReason, String>) =
        e.forEach { (h, r, n) -> b.mark(b.keysOf(h, "443", "a.com", "p$h"), r, n) }

    @Test fun mergeKeepsLaterExpiryAndIsCommutative() {
        val a = ZombieBook { t }
        val b = ZombieBook { t }
        fill(a, Triple("1.1.1.1", ZombieReason.TIMEOUT, "n"), Triple("2.2.2.2", ZombieReason.CONN_REFUSED, ""))
        t += H
        fill(b, Triple("1.1.1.1", ZombieReason.TIMEOUT, "n"), Triple("3.3.3.3", ZombieReason.HTTP_FAIL, ""))
        val ab = ZombieBook.merge(a, b, { t })
        val ba = ZombieBook.merge(b, a, { t })
        assertEquals(ab.serialize().lines().sorted(), ba.serialize().lines().sorted())
        assertEquals(3, ab.count())
        val later = b.entries().first { it.host == "1.1.1.1" }.until
        assertEquals(later, ab.entries().first { it.host == "1.1.1.1" }.until)
    }

    @Test fun mergeKeepsBlockOverSlow() {
        val a = ZombieBook { t }; val b = ZombieBook { t }
        val x = a.keysOf("1.1.1.1", "443", "a.com", "p")
        a.mark(x, ZombieReason.FLAKY); a.mark(x, ZombieReason.FLAKY) // trashed 12 h
        b.mark(x, ZombieReason.FLAKY) // slow window 24 h
        assertTrue(ZombieBook.merge(a, b, { t }).isBlocked(x))
        assertTrue(ZombieBook.merge(b, a, { t }).isBlocked(x))
    }

    @Test fun serializeRoundTripKeepsScopeAndSlow() {
        val x = k("1.1.1.1"); val y = k("2.2.2.2")
        book.mark(x, ZombieReason.TIMEOUT, "n")
        book.mark(y, ZombieReason.FLAKY)
        val c = ZombieBook { t }; c.load(book.serialize())
        assertTrue(c.isBlocked(x, "n")); assertFalse(c.isBlocked(x, "o"))
        assertTrue(c.isDemoted(y))
    }

    @Test fun restoreClearsEveryScope() {
        val x = k("1.1.1.1")
        book.mark(x, ZombieReason.TIMEOUT, "a"); book.mark(x, ZombieReason.TIMEOUT, "b")
        book.restore(x.fp)
        assertFalse(book.isBlocked(x, "a")); assertFalse(book.isBlocked(x, "b"))
    }

    // Two "processes" share one backend file; each only keeps its own MmkvBook handle.
    private class Fake : BookBackend {
        val lock = ReentrantLock(); var data: String? = null
        override fun lock() = lock.lock()
        override fun unlock() = lock.unlock()
        override fun get() = data
        override fun put(s: String) { data = s }
    }

    private fun write(m: MmkvBook, host: String) = m.update { raw ->
        ZombieBook { t }.also { it.load(raw); it.mark(it.keysOf(host, "443", "a.com", "p$host"), ZombieReason.CONN_REFUSED) }.serialize()
    }

    @Test fun writesFromTwoProcessesDoNotClobber() {
        val fake = Fake()
        val ui = MmkvBook(fake, { t }); val core = MmkvBook(fake, { t })
        ui.read(); core.read() // both caches primed with the empty book
        write(core, "1.1.1.1")
        write(ui, "2.2.2.2") // ui never saw the core write in its cache
        val b = ZombieBook { t }.also { it.load(fake.data.orEmpty()) }
        assertEquals(2, b.count())
    }

    @Test fun readIsCachedFiveSeconds() {
        val fake = Fake(); val m = MmkvBook(fake, { t })
        assertEquals("", m.read())
        fake.data = "x"
        assertEquals("", m.read())
        t += 5_001
        assertEquals("x", m.read())
    }

    @Test fun parallelWritersKeepAllEntries() {
        val fake = Fake()
        val ths = (1..4).map { n -> Thread { val m = MmkvBook(fake, { t }); for (i in 1..10) write(m, "$n.$n.$n.$i") } }
        ths.forEach { it.start() }; ths.forEach { it.join() }
        assertEquals(40, ZombieBook { t }.also { it.load(fake.data.orEmpty()) }.count())
    }
}
