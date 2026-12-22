package com.v2ray.ang.automode

import org.junit.Assert.*
import org.junit.Test

class ZombieBookTest {
    private var t = 1_000_000L
    private val book = ZombieBook { t }

    @Test fun fingerprintStableAndCaseInsensitive() {
        val a = book.keysOf("Host.com", "443", "SNI.com", "secret")
        val b = book.keysOf("host.com", "443", "sni.com", "secret")
        assertEquals(a.fp, b.fp)
        assertNotEquals(a.fp, book.keysOf("host.com", "444", "sni.com", "secret").fp)
        assertFalse(a.secret.contains("secret"))
    }

    @Test fun markBlocksAndExpires() {
        val k = book.keysOf("1.2.3.4", "443", "a.com", "s")
        assertFalse(book.isBlocked(k))
        book.mark(k, ZombieReason.CONN_REFUSED)
        assertTrue(book.isBlocked(k))
        t += 49L * 3600_000
        assertFalse(book.isBlocked(k))
    }

    @Test fun flakyHasShortTtl() {
        val k = book.keysOf("1.2.3.4", "443", "a.com", "s")
        book.mark(k, ZombieReason.FLAKY)
        t += 13L * 3600_000
        assertFalse(book.isBlocked(k))
    }

    @Test fun twoStrikesLongTtl() {
        val k = book.keysOf("1.2.3.4", "443", "a.com", "s")
        book.mark(k, ZombieReason.TIMEOUT)
        t += 3600_000
        book.mark(k, ZombieReason.TIMEOUT)
        t += 60L * 3600_000
        assertTrue(book.isBlocked(k))
    }

    @Test fun tlsFailurePropagatesToSiblingsWithSameSniPortAndSecret() {
        val dead = book.keysOf("1.1.1.1", "443", "shared.com", "pw")
        book.mark(dead, ZombieReason.TLS_HANDSHAKE_FAILURE)
        assertTrue(book.isBlocked(book.keysOf("9.9.9.9", "443", "shared.com", "other")))
        assertTrue(book.isBlocked(book.keysOf("8.8.8.8", "8443", "different.com", "pw")))
        assertFalse(book.isBlocked(book.keysOf("7.7.7.7", "8443", "different.com", "zzz")))
    }

    @Test fun nonTlsFailureDoesNotPropagate() {
        book.mark(book.keysOf("1.1.1.1", "443", "shared.com", "pw"), ZombieReason.TIMEOUT)
        assertFalse(book.isBlocked(book.keysOf("9.9.9.9", "443", "shared.com", "x")))
    }

    @Test fun threeInOneSlash24BlocksNetwork() {
        for (i in 1..3) book.mark(book.keysOf("5.5.5.$i", "443", "s$i.com", "p$i"), ZombieReason.CONN_REFUSED)
        assertTrue(book.isBlocked(book.keysOf("5.5.5.200", "1234", "new.com", "q")))
    }

    @Test fun restoreAndSerializeRoundTrip() {
        val k = book.keysOf("1.2.3.4", "443", "a.com", "s")
        book.mark(k, ZombieReason.BAD_CERT)
        val copy = ZombieBook { t }
        copy.load(book.serialize())
        assertTrue(copy.isBlocked(k))
        copy.restore(k.fp)
        assertFalse(copy.isBlocked(k))
    }
}
