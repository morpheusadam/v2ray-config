package com.v2ray.ang.automode.brain

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FragmentTunerTest {
    private fun cfg(security: String = "tls", extraStream: String = "") =
        """{"outbounds":[{"protocol":"vless","streamSettings":{"network":"tcp","security":"$security"$extraStream}},{"protocol":"freedom"}]}"""

    private fun ss(json: String) = JsonParser.parseString(json).asJsonObject
        .getAsJsonArray("outbounds")[0].asJsonObject.getAsJsonObject("streamSettings")

    @Test fun limits_areTheBriefs() {
        assertEquals(2, FragmentTuner.MAX_EXTRA)
        assertEquals(2, FragmentTuner.EXTRA.size)
        assertEquals(24L * 3600_000, FragmentTuner.TTL_MS)
        assertFalse(FragmentTuner.EXTRA.contains(FragmentTuner.Variant.NONE))
    }

    @Test fun frag_shape() {
        val out = FragmentTuner.applyVariant(cfg(), FragmentTuner.Variant.FRAG)!!
        val tcp = ss(out).getAsJsonObject("finalmask").getAsJsonArray("tcp")
        assertEquals(1, tcp.size())
        val f = tcp[0].asJsonObject
        assertEquals("fragment", f.get("type").asString)
        val s = f.getAsJsonObject("settings")
        assertEquals("tlshello", s.get("packets").asString)
        assertEquals("10-30", s.get("length").asString)
        assertEquals("10-20", s.get("delay").asString)
        assertNull(ss(out).getAsJsonObject("finalmask").get("udp"))
    }

    @Test fun noise_addsUdpNoise() {
        val out = FragmentTuner.applyVariant(cfg(), FragmentTuner.Variant.NOISE)!!
        val fm = ss(out).getAsJsonObject("finalmask")
        assertEquals("fragment", fm.getAsJsonArray("tcp")[0].asJsonObject.get("type").asString)
        assertEquals("noise", fm.getAsJsonArray("udp")[0].asJsonObject.get("type").asString)
    }

    @Test fun reality_usesFirstPackets() {
        val out = FragmentTuner.applyVariant(cfg("reality"), FragmentTuner.Variant.FRAG)!!
        val s = ss(out).getAsJsonObject("finalmask").getAsJsonArray("tcp")[0].asJsonObject.getAsJsonObject("settings")
        assertEquals("1-3", s.get("packets").asString)
    }

    @Test fun notApplicable_returnsNull() {
        assertNull(FragmentTuner.applyVariant(cfg("none"), FragmentTuner.Variant.FRAG))
        assertNull(FragmentTuner.applyVariant(cfg(), FragmentTuner.Variant.NONE))
        assertNull(FragmentTuner.applyVariant("not json", FragmentTuner.Variant.FRAG))
        assertNull(FragmentTuner.applyVariant("""{"outbounds":[]}""", FragmentTuner.Variant.FRAG))
        assertNull(FragmentTuner.applyVariant(cfg(extraStream = ""","sockopt":{"dialerProxy":"x"}"""), FragmentTuner.Variant.FRAG))
    }

    @Test fun userFinalmask_isRespected() {
        val own = cfg(extraStream = ""","finalmask":{"tcp":[{"type":"header-custom","settings":{}}]}""")
        assertNull(FragmentTuner.applyVariant(own, FragmentTuner.Variant.FRAG))
    }

    @Test fun existingFragment_isReplaced() {
        val old = cfg(extraStream = ""","finalmask":{"tcp":[{"type":"fragment","settings":{"packets":"1-3","length":"50-100"}}]}""")
        val out = FragmentTuner.applyVariant(old, FragmentTuner.Variant.FRAG)!!
        val tcp = ss(out).getAsJsonObject("finalmask").getAsJsonArray("tcp")
        assertEquals(1, tcp.size())
        assertEquals("10-30", tcp[0].asJsonObject.getAsJsonObject("settings").get("length").asString)
    }

    @Test fun winnerCache_ttl_forget_andNoneNeverStored() {
        val kv = MemKV()
        val pk = FragmentTuner.profileKey("example.org", "443")
        assertEquals("example.org:443", pk)
        assertNull(FragmentTuner.winner("op:1", pk, 0L, kv))
        FragmentTuner.remember("op:1", pk, FragmentTuner.Variant.FRAG, 1_000L, kv)
        assertEquals(FragmentTuner.Variant.FRAG, FragmentTuner.winner("op:1", pk, 1_000L + FragmentTuner.TTL_MS, kv))
        assertNull(FragmentTuner.winner("op:1", pk, 1_001L + FragmentTuner.TTL_MS, kv))
        assertNull(FragmentTuner.winner("op:2", pk, 2_000L, kv)) // other network
        FragmentTuner.forget("op:1", pk, kv)
        assertNull(FragmentTuner.winner("op:1", pk, 2_000L, kv))
        FragmentTuner.remember("op:1", pk, FragmentTuner.Variant.NONE, 1L, kv)
        assertNull(FragmentTuner.winner("op:1", pk, 2L, kv))
    }

    @Test fun cacheIsBounded() {
        val kv = MemKV()
        for (i in 0 until FragmentTuner.MAX_ENTRIES + 5) FragmentTuner.remember("op:1", "h$i:443", FragmentTuner.Variant.NOISE, 10L, kv)
        assertNull(FragmentTuner.winner("op:1", "h0:443", 11L, kv))
        assertNotNull(FragmentTuner.winner("op:1", "h${FragmentTuner.MAX_ENTRIES + 4}:443", 11L, kv))
    }

    @Test fun trialWinsOverCache_andEnds() {
        val pk = FragmentTuner.profileKey("t.example", "8443")
        FragmentTuner.beginTrial(pk, FragmentTuner.Variant.NOISE)
        assertEquals(FragmentTuner.Variant.NOISE, FragmentTuner.forcedFor("t.example", "8443", "op:1"))
        FragmentTuner.endTrial(pk)
        assertNull(FragmentTuner.forcedFor("t.example", "8443", "op:1")) // no data = old behavior
    }

    @Test fun rescueRules() {
        assertTrue(FragmentTuner.mayRescue(true, true, 0))
        assertFalse(FragmentTuner.mayRescue(false, true, 0))
        assertFalse(FragmentTuner.mayRescue(true, false, 0))
        assertFalse(FragmentTuner.mayRescue(true, true, FragmentTuner.RESCUE_BUDGET))
        assertTrue(FragmentTuner.rescuable("TLS_HANDSHAKE_FAILURE"))
        assertTrue(FragmentTuner.rescuable("TIMEOUT"))
        assertFalse(FragmentTuner.rescuable("BAD_CERT"))
        assertFalse(FragmentTuner.rescuable("DNS_FAIL"))
        assertFalse(FragmentTuner.rescuable("WHITELIST"))
        assertFalse(FragmentTuner.rescuable("HTTP_FAIL"))
    }
}
