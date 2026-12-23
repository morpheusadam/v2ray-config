package com.v2ray.ang.automode

import org.junit.Assert.*
import org.junit.Test

class ConfigDedupeTest {
    private fun k(h: String, p: String, i: String) = Triple(h, p, i)

    @Test fun dropsSameHostPort() {
        val items = listOf(k("a.com", "443", "x"), k("A.com", "443", "y"), k("b.com", "443", "x"))
        assertEquals(2, ConfigDedupe.dedupe(items) { it }.size)
    }

    @Test fun capsPerHost() {
        val items = (1..10).map { k("h.com", "${1000 + it}", "i$it") }
        assertEquals(ConfigDedupe.HOST_CAP, ConfigDedupe.dedupe(items) { it }.size)
    }

    @Test fun skipsBlankHost() {
        assertTrue(ConfigDedupe.dedupe(listOf(k(" ", "1", "x"))) { it }.isEmpty())
    }
}
