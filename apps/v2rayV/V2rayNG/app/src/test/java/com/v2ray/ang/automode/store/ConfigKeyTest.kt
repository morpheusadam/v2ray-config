package com.v2ray.ang.automode.store

import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.dto.entities.ProfileItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ConfigKeyTest {
    private fun vless(host: String = "Example.com", port: String = "443", id: String = "11111111-2222-3333-4444-555555555555") =
        ProfileItem.create(EConfigType.VLESS).apply {
            server = host; serverPort = port; password = id
            network = "ws"; path = "/p"; this.host = "h.example.com"; security = "tls"; sni = "s.example.com"
        }

    @Test fun remarkAndSubscriptionIgnored() {
        val a = vless().apply { remarks = "A"; subscriptionId = "x"; addedTime = 1 }
        val b = vless().apply { remarks = "B"; subscriptionId = "y"; addedTime = 99 }
        assertEquals(ConfigKey.of(a), ConfigKey.of(b))
    }

    @Test fun caseTrailingDotAndUuidCaseIgnored() {
        val a = vless(host = "Example.com.", id = "AAAAAAAA-2222-3333-4444-555555555555")
        val b = vless(host = "example.com", id = "aaaaaaaa-2222-3333-4444-555555555555")
        assertEquals(ConfigKey.of(a), ConfigKey.of(b))
    }

    @Test fun ipv6BracketsNormalized() {
        assertEquals(ConfigKey.normHost("[2001:DB8::1]"), ConfigKey.normHost("2001:db8::1"))
    }

    @Test fun differentPortOrUuidOrPathDiffers() {
        val base = ConfigKey.of(vless())
        assertNotEquals(base, ConfigKey.of(vless(port = "8443")))
        assertNotEquals(base, ConfigKey.of(vless(id = "11111111-2222-3333-4444-555555555556")))
        assertNotEquals(base, ConfigKey.of(vless().apply { path = "/q" }))
        assertNotEquals(base, ConfigKey.of(vless().apply { sni = "other.example.com" }))
        assertNotEquals(base, ConfigKey.of(vless().apply { security = "reality" }))
    }

    @Test fun collapseKeepsBestHistoryThenOldest() {
        data class It(val k: String, val h: Double, val t: Long)
        val items = listOf(It("a", 0.5, 5), It("b", 0.5, 1), It("a", 0.9, 9), It("b", 0.5, 0), It("c", 0.1, 3))
        val out = ConfigKey.collapse(items, { it.k }, { it.h }, { it.t })
        assertEquals(listOf(It("a", 0.9, 9), It("b", 0.5, 0), It("c", 0.1, 3)), out)
    }

    @Test fun collapseEqualItemsKeepsOne() {
        val out = ConfigKey.collapse(listOf("x", "x", "y"), { it })
        assertEquals(listOf("x", "y"), out)
    }
}
