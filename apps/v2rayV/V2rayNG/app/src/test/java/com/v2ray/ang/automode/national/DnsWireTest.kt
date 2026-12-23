package com.v2ray.ang.automode.national

import org.junit.Assert.*
import org.junit.Test

class DnsWireTest {
    @Test fun queryShape() {
        val q = DnsWire.buildQuery(0x1234, "www.wikipedia.org")
        assertEquals(0x12, q[0].toInt()); assertEquals(0x34, q[1].toInt())
        assertEquals(3, q[12].toInt())
        assertEquals(12 + 1 + 3 + 1 + 9 + 1 + 3 + 1 + 4, q.size)
    }
    @Test fun answerParsing() {
        val r = ByteArray(40)
        r[0] = 0x12; r[1] = 0x34; r[2] = 0x81.toByte(); r[3] = 0x80.toByte(); r[7] = 1
        assertTrue(DnsWire.isGoodAnswer(r, 40, 0x1234))
        assertFalse(DnsWire.isGoodAnswer(r, 40, 0x9999))
        r[3] = 0x83.toByte()
        assertFalse(DnsWire.isGoodAnswer(r, 40, 0x1234))
        assertFalse(DnsWire.isGoodAnswer(r, 5, 0x1234))
    }
    @Test fun plausibleIp() {
        assertTrue(DnsWire.isPlausiblePublicIp("208.80.154.224"))
        assertFalse(DnsWire.isPlausiblePublicIp("10.10.34.35"))
        assertFalse(DnsWire.isPlausiblePublicIp("0.0.0.0"))
        assertFalse(DnsWire.isPlausiblePublicIp("127.0.0.1"))
        assertFalse(DnsWire.isPlausiblePublicIp("192.168.1.1"))
        assertFalse(DnsWire.isPlausiblePublicIp("abc"))
    }
    @Test fun txtQueryAndRcode() {
        val q = DnsWire.buildQuery(0x0102, "t.example.com", DnsWire.TYPE_TXT)
        assertEquals(0, q[q.size - 4].toInt()); assertEquals(16, q[q.size - 3].toInt())
        val r = ByteArray(20); r[0] = 1; r[1] = 2; r[2] = 0x81.toByte(); r[3] = 0x83.toByte()
        assertEquals(3, DnsWire.replyRcode(r, 20, 0x0102))
        assertEquals(-1, DnsWire.replyRcode(r, 20, 0x0103))
        assertEquals(-1, DnsWire.replyRcode(r, 5, 0x0102))
    }
}
