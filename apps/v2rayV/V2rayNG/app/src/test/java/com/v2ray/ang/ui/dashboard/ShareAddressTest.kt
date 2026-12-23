package com.v2ray.ang.ui.dashboard

import com.v2ray.ang.ui.dashboard.ShareAddress.Candidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareAddressTest {

    @Test
    fun hotspotBeatsWifi() {
        val ip = ShareAddress.pick(
            listOf(Candidate("wlan0", "192.168.1.20"), Candidate("ap0", "192.168.43.1"))
        )
        assertEquals("192.168.43.1", ip)
    }

    @Test
    fun wifiBeatsUsbTether() {
        val ip = ShareAddress.pick(
            listOf(Candidate("rndis0", "192.168.42.129"), Candidate("wlan0", "10.0.0.5"))
        )
        assertEquals("10.0.0.5", ip)
    }

    @Test
    fun mobileDataTunAndPublicAreIgnored() {
        val ip = ShareAddress.pick(
            listOf(
                Candidate("rmnet_data0", "10.20.30.40"),
                Candidate("tun0", "172.19.0.1"),
                Candidate("wlan0", "8.8.8.8"),
                Candidate("wlan1", "169.254.1.1"),
            )
        )
        assertNull(ip)
    }

    @Test
    fun downInterfaceIsSkipped() {
        assertNull(ShareAddress.pick(listOf(Candidate("wlan0", "192.168.1.2", isUp = false))))
    }

    @Test
    fun emptyGivesNull() {
        assertNull(ShareAddress.pick(emptyList()))
    }

    @Test
    fun privateRanges() {
        assertTrue(ShareAddress.isPrivateLan("10.1.2.3"))
        assertTrue(ShareAddress.isPrivateLan("172.16.0.1"))
        assertTrue(ShareAddress.isPrivateLan("172.31.255.1"))
        assertTrue(ShareAddress.isPrivateLan("192.168.0.9"))
        assertFalse(ShareAddress.isPrivateLan("172.32.0.1"))
        assertFalse(ShareAddress.isPrivateLan("100.64.0.1"))
        assertFalse(ShareAddress.isPrivateLan("192.169.0.1"))
        assertFalse(ShareAddress.isPrivateLan("300.1.1.1"))
        assertFalse(ShareAddress.isPrivateLan("not-an-ip"))
    }

    @Test
    fun proxyUriFormat() {
        assertEquals("socks5://192.168.43.1:10808", ShareAddress.proxyUri("192.168.43.1", 10808))
    }
}
