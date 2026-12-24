package com.v2ray.ang.handler

import org.junit.Assert.*
import org.junit.Test

class UxHelpersTest {
    @Test fun portHopNormalize() {
        assertEquals("20000-30000,40000", PortHop.normalize(" 20000:30000, 40000 "))
        assertEquals("1-2", PortHop.normalize("1-2"))
        assertEquals("443", PortHop.normalize("443;abc;70000;9-3"))
        assertNull(PortHop.normalize("abc"))
        assertNull(PortHop.normalize(""))
        assertNull(PortHop.normalize(null))
    }

    @Test fun portHopInterval() {
        assertEquals("30", PortHop.interval("30"))
        assertEquals("15", PortHop.interval(" 15s "))
        assertNull(PortHop.interval("0"))
        assertNull(PortHop.interval("5-10"))
        assertNull(PortHop.interval(null))
        assertEquals("20", PortHop.intervalFrom(mapOf("hopInterval" to "20s", "x" to "1")))
        assertNull(PortHop.intervalFrom(mapOf("a" to "b")))
    }

    @Test fun presetList() {
        assertTrue(BypassPreset.PACKAGES.size >= 15)
        assertEquals(BypassPreset.PACKAGES.size, BypassPreset.PACKAGES.toSet().size)
        assertTrue(BypassPreset.PACKAGES.all(BypassPreset::isValidPackage))
        assertTrue(BypassPreset.active(false).isEmpty())
        assertEquals(BypassPreset.PACKAGES.size, BypassPreset.active(true).size)
        assertFalse(BypassPreset.isValidPackage("not a package"))
    }

    @Test fun echPolicy() {
        assertEquals("x", EchPolicy.resolve(false, "x", "tls", "a.com", true))
        assertNull(EchPolicy.resolve(false, null, "tls", "a.com", true))
        assertNull(EchPolicy.resolve(true, null, "reality", "a.com", true))
        assertNull(EchPolicy.resolve(true, "", "tls", "1.2.3.4", false))
        assertEquals("a.com+https://1.1.1.1/dns-query", EchPolicy.resolve(true, null, "tls", "a.com", true))
    }

    @Test fun jsonImportSingleAndArray() {
        val one = """{"protocol":"vless","settings":{"vnext":[]},"streamSettings":{"network":"tcp"}}"""
        val w = JsonOutboundImport.wrap(one)!!
        assertTrue(w.contains("\"inbounds\"") && w.contains("\"routing\"") && w.contains("\"tag\":\"proxy\"") && w.contains("freedom"))
        val arr = JsonOutboundImport.wrap("[$one,$one]")!!
        assertTrue(arr.contains("\"outbounds\""))
        val obj = JsonOutboundImport.wrap("""{"outbounds":[$one]}""")!!
        assertTrue(obj.contains("\"inbounds\"") && obj.contains("\"routing\""))
    }

    @Test fun jsonImportRejects() {
        assertNull(JsonOutboundImport.wrap("vless://abc"))
        assertNull(JsonOutboundImport.wrap("{}"))
        assertNull(JsonOutboundImport.wrap("[]"))
        assertNull(JsonOutboundImport.wrap("""{"inbounds":[],"outbounds":[{"protocol":"vless","settings":{}}],"routing":{}}"""))
        assertNull(JsonOutboundImport.wrap("{broken"))
    }
}
