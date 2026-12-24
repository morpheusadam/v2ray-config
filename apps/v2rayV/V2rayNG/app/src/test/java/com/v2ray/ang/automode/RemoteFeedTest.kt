package com.v2ray.ang.automode

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteFeedTest {
    private val json = """
        {"v":1,"updatedAt":"2026-12-24T03:00:00Z","nextAt":"2026-12-24T06:00:00Z","ttlHours":12,
         "top":[{"u":"vless://a@1.2.3.4:443","k":"1.2.3.4:443","s":80,"tier":1},
                {"u":"vless://b@5.6.7.8:443","k":"5.6.7.8:443","s":60,"tier":2}],
         "families":{"vless/reality":{"t":300,"o":120,"rate":0.4}},
         "dead":["9.9.9.9:443"]}
    """.trimIndent()
    private val t0 = RemoteBlocklist.parseExpiry("2026-12-24T03:00:00Z")!!
    private val h = 3_600_000L

    @Test fun `parses a v1 feed in order`() {
        val f = RemoteFeed.parse(json)!!
        assertEquals(listOf("1.2.3.4:443", "5.6.7.8:443"), f.top.map { it.key })
        assertEquals(0.4, f.families["vless/reality"]!!, 1e-9)
        assertTrue("9.9.9.9:443" in f.dead)
    }

    @Test fun `garbage and wrong version give null`() {
        assertNull(RemoteFeed.parse(null))
        assertNull(RemoteFeed.parse("<html>404</html>"))
        assertNull(RemoteFeed.parse("""{"v":2,"updatedAt":"2026-12-24T03:00:00Z"}"""))
    }

    @Test fun `refetch only after nextAt`() {
        val f = RemoteFeed.parse(json)!!
        assertFalse(RemoteFeed.shouldRefetch(f, t0 + h))
        assertTrue(RemoteFeed.shouldRefetch(f, t0 + 4 * h))
        assertTrue(RemoteFeed.shouldRefetch(null, t0))
    }

    @Test fun `prior fades with local tests`() {
        val f = RemoteFeed.parse(json)!!
        val none = RemoteFeed.blend(0.2, "1.2.3.4:443", "x", 0.0, t0, f)
        val some = RemoteFeed.blend(0.2, "1.2.3.4:443", "x", 9.0, t0, f)
        assertTrue(none > some && some > 0.2)
        assertEquals(0.2, RemoteFeed.blend(0.2, "7.7.7.7:1", "x", 0.0, t0, f), 1e-9)
    }

    @Test fun `family rate is weaker than a listed score and stale feed weaker still`() {
        val f = RemoteFeed.parse(json)!!
        val fam = RemoteFeed.blend(0.1, "7.7.7.7:1", "vless/reality", 0.0, t0, f)
        val listed = RemoteFeed.blend(0.1, "1.2.3.4:443", "vless/reality", 0.0, t0, f)
        val stale = RemoteFeed.blend(0.1, "1.2.3.4:443", "vless/reality", 0.0, t0 + 24 * h, f)
        assertTrue(listed > fam && fam > 0.1)
        assertTrue(stale < listed && stale > 0.1)
    }

    @Test fun `dead keys are evicted unless connected within the hour`() {
        val f = RemoteFeed.parse(json)!!
        assertTrue(RemoteFeed.isDead("9.9.9.9:443", t0 + h, 0L, f))
        assertFalse(RemoteFeed.isDead("9.9.9.9:443", t0 + h, t0 + h - 1000, f))
        assertFalse(RemoteFeed.isDead("1.1.1.1:1", t0 + h, 0L, f))
        assertFalse("stale feed evicts nothing", RemoteFeed.isDead("9.9.9.9:443", t0 + 24 * h, 0L, f))
        assertFalse(RemoteFeed.isDead("9.9.9.9:443", t0, 0L, null))
    }

    @Test fun `family key follows the feed spec`() {
        assertEquals("vless/reality", RemoteFeed.familyKey("vless", "reality", "tcp"))
        assertEquals("trojan/ws-tls", RemoteFeed.familyKey("trojan", "tls", "ws"))
        assertEquals("vmess/tcp", RemoteFeed.familyKey("vmess", "none", null))
        assertNotNull(RemoteFeed.parse(json)!!.entry("5.6.7.8:443"))
    }

    @Test fun `stale feed refetches even before nextAt`() {
        val f = RemoteFeed.parse(
            """{"v":1,"updatedAt":"2026-12-24T03:00:00Z","nextAt":"2026-12-30T03:00:00Z","ttlHours":1}"""
        )!!
        assertFalse(RemoteFeed.shouldRefetch(f, t0 + h / 2))
        assertTrue(RemoteFeed.shouldRefetch(f, t0 + 2 * h))
    }

    @Test fun `non finite numbers are rejected`() {
        val f = RemoteFeed.parse(
            """{"v":1,"updatedAt":"2026-12-24T03:00:00Z","ttlHours":"NaN",
               "top":[{"u":"vless://a@1.2.3.4:443","k":"1.2.3.4:443","s":"NaN","tier":1}],
               "families":{"x":{"rate":"Infinity"},"y":{"rate":0.5}}}"""
        )!!
        assertEquals(0.0, f.top[0].score, 0.0)
        assertFalse("x" in f.families)
        assertEquals(0.5, f.families["y"]!!, 1e-9)
        assertEquals(12 * h, f.ttlMs)
    }
}
