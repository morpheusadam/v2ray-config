package com.v2ray.ang.automode

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoolDiversityTest {
    private fun p(type: EConfigType, sec: String? = null, net: String? = null) =
        ProfileItem.create(type).also { it.security = sec; it.network = net; it.server = "x.com"; it.serverPort = "1" }

    @Test fun udpDetection() {
        assertTrue(PoolDiversity.isUdp(p(EConfigType.WIREGUARD)))
        assertTrue(PoolDiversity.isUdp(p(EConfigType.HYSTERIA2)))
        assertFalse(PoolDiversity.isUdp(p(EConfigType.VLESS, "none", "tcp")))
    }

    @Test fun realityAndCdn() {
        assertTrue(PoolDiversity.isRealityOrCdn(p(EConfigType.VLESS, "reality", "tcp")))
        assertTrue(PoolDiversity.isRealityOrCdn(p(EConfigType.VLESS, "tls", "ws")))
        assertFalse(PoolDiversity.isRealityOrCdn(p(EConfigType.VLESS, "none", "tcp")))
    }

    @Test fun neverEvictsNewestAndPicksOldestOtherwise() {
        val items = List(4) { p(EConfigType.VLESS, "none", "tcp") }
        assertEquals(0, PoolDiversity.evictIndex(items) { false })
    }

    @Test fun demotedGoFirst() {
        val items = List(4) { p(EConfigType.VLESS, "none", "tcp") }
        assertEquals(2, PoolDiversity.evictIndex(items) { it === items[2] })
    }
}
