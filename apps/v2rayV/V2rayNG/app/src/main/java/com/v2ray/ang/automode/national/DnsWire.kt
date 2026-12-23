package com.v2ray.ang.automode.national

import java.nio.ByteBuffer

/** Minimal DNS A-query builder/parser for the UDP/53 probe (pure, testable). */
object DnsWire {
    fun buildQuery(id: Int, name: String): ByteArray {
        val labels = name.trim('.').split('.')
        val bb = ByteBuffer.allocate(12 + name.length + 2 + 4)
        bb.putShort(id.toShort()); bb.putShort(0x0100.toShort()) // RD
        bb.putShort(1); bb.putShort(0); bb.putShort(0); bb.putShort(0)
        for (l in labels) { bb.put(l.length.toByte()); bb.put(l.toByteArray(Charsets.US_ASCII)) }
        bb.put(0); bb.putShort(1); bb.putShort(1) // A, IN
        return bb.array().copyOf(bb.position())
    }

    /** True when the reply matches [id], rcode is 0 and it carries at least one answer. */
    fun isGoodAnswer(reply: ByteArray, len: Int, id: Int): Boolean {
        if (len < 12) return false
        val rid = ((reply[0].toInt() and 0xff) shl 8) or (reply[1].toInt() and 0xff)
        val qr = (reply[2].toInt() and 0x80) != 0
        val rcode = reply[3].toInt() and 0x0f
        val an = ((reply[6].toInt() and 0xff) shl 8) or (reply[7].toInt() and 0xff)
        return rid == (id and 0xffff) && qr && rcode == 0 && an > 0
    }

    /** Filters out the usual poisoning answers (0.0.0.0, 127/8, 10.10.34.x block page, RFC1918). */
    fun isPlausiblePublicIp(ip: String): Boolean {
        val p = ip.split('.').mapNotNull { it.toIntOrNull() }
        if (p.size != 4) return false
        val (a, b) = p[0] to p[1]
        return !(a == 0 || a == 127 || a == 10 || (a == 172 && b in 16..31) || (a == 192 && b == 168) || a >= 224)
    }
}
