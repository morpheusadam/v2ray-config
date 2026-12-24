package com.v2ray.ang.automode.brain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContextBookTest {
    @Test fun lowEvidence_leavesGlobalExactlyUntouched() {
        // evidence < 6 => the old (a,b), bit for bit
        assertEquals(7.0 to 3.0, ContextBook.blend(7.0, 3.0, 4.0, 1.0))
        assertEquals(1.0 to 1.0, ContextBook.blend(1.0, 1.0, 1.0, 1.0))
    }

    @Test fun weight_boundedByHalf() {
        assertEquals(0.0, ContextBook.weight(5.9), 0.0)
        assertEquals(0.0, ContextBook.weight(6.0), 1e-12)
        assertTrue(ContextBook.weight(12.0) in 0.0..0.5)
        assertEquals(0.5, ContextBook.weight(18.0), 1e-12)
        assertEquals(0.5, ContextBook.weight(1000.0), 1e-12)
    }

    @Test fun blend_staysBetweenGlobalAndContext() {
        val (a, b) = ContextBook.blend(2.0, 8.0, 20.0, 2.0)
        assertTrue(a in 2.0..20.0 && b in 2.0..8.0)
        // at most half way
        assertTrue(a <= 2.0 + 0.5 * (20.0 - 2.0) + 1e-9)
    }

    @Test fun adjust_noRecord_isGlobal() {
        val c = ContextBook(MemKV())
        assertEquals(5.0 to 2.0, c.adjust("op:1|h0", "g1", 5.0, 2.0))
    }

    @Test fun record_thenAdjust_needsEnoughSamples() {
        val c = ContextBook(MemKV())
        repeat(3) { c.record("op:1|h2", "g1", true, now = 100L) }
        assertEquals(4.0 to 2.0, c.adjust("op:1|h2", "g1", 4.0, 2.0, now = 100L))
        repeat(20) { c.record("op:1|h2", "g1", true, now = 100L) }
        val (a, b) = c.adjust("op:1|h2", "g1", 4.0, 2.0, now = 100L)
        assertTrue(a > 4.0) // context liked this config
        assertTrue(a <= 4.0 + 0.5 * (24.0 - 4.0) + 1e-9)
        assertNotNull(c.posterior("op:1|h2", "g1", now = 100L))
        assertTrue(b >= 1.0)
    }

    @Test fun contextsAreSeparate_andUnknownIsSkipped() {
        val c = ContextBook(MemKV())
        c.record("op:1|h1", "g1", true, now = 5L)
        assertNull(c.posterior("op:1|h2", "g1", now = 5L))
        assertNull(c.posterior("op:1|h1", "g2", now = 5L))
        c.record("unknown|h1", "g1", true, now = 5L)
        assertNull(c.posterior("unknown|h1", "g1", now = 5L))
    }

    @Test fun oldEvidenceDecays() {
        val c = ContextBook(MemKV())
        repeat(20) { c.record("op:1|h1", "g1", true, now = 1_000L) }
        val fresh = c.posterior("op:1|h1", "g1", now = 1_000L)!!
        val old = c.posterior("op:1|h1", "g1", now = 1_000L + (ContextBook.HALF_LIFE_MS * 3).toLong())!!
        assertTrue(old.first < fresh.first)
        assertTrue(old.first >= 1.0)
    }

    @Test fun keepAndContextCaps() {
        val kv = MemKV()
        val c = ContextBook(kv)
        for (i in 0 until ContextBook.KEEP + 10) c.record("op:1|h1", "g$i", true, now = 1L)
        var n = 0
        for (i in 0 until ContextBook.KEEP + 10) if (c.get("op:1|h1", "g$i") != null) n++
        assertEquals(ContextBook.KEEP, n)
        for (i in 0 until ContextBook.MAX_CTX + 5) c.record("op:$i|h1", "g", true, now = 1L)
        assertNull(c.get("op:0|h1", "g")) // oldest context dropped
    }

    @Test fun helpers_withoutStore_giveGlobal() {
        assertEquals(3.0 to 4.0, Contextual.adjust("op:1", "g", 3.0, 4.0))
        Contextual.record("op:1", "g", true)
    }

    @Test fun netCtx() {
        assertEquals(NetCtx.Kind.CELL, NetCtx.kind("op:43211"))
        assertEquals(NetCtx.Kind.WIFI, NetCtx.kind("wifi:ab12"))
        assertEquals(NetCtx.Kind.UNKNOWN, NetCtx.kind("unknown"))
        assertEquals(0, NetCtx.hourBucket(0)); assertEquals(0, NetCtx.hourBucket(5))
        assertEquals(1, NetCtx.hourBucket(6)); assertEquals(2, NetCtx.hourBucket(12))
        assertEquals(3, NetCtx.hourBucket(23)); assertEquals(3, NetCtx.hourBucket(99))
        assertEquals("op:1|h3", NetCtx.contextKey("op:1", 20))
    }

    @Test fun quantiles() {
        assertNull(Quantiles.of(emptyList(), 0.9))
        assertEquals(9L, Quantiles.of((1L..10L).toList(), 0.9))
        assertEquals(5L, Quantiles.of((1L..10L).toList(), 0.5))
        assertEquals(7L, Quantiles.of(listOf(7L), 0.1))
    }
}
