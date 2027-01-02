package com.v2ray.ang.automode.telegram

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.DataInputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.concurrent.thread

class TgProxyTest {
    private val key = "00112233445566778899aabbccddeeff"
    private val keyBytes = key.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    private val site = "example.com".toByteArray().joinToString("") { "%02x".format(it) }

    private fun link(port: Int, secret: String) = "tg://proxy?server=127.0.0.1&port=$port&secret=$secret"

    @Test
    fun `links of every kind are read and written back`() {
        for (s in listOf(key, "dd$key", "ee$key$site")) {
            val p = TgProxy.parse(link(443, s))!!
            assertEquals("https://t.me/proxy?server=127.0.0.1&port=443&secret=$s", p.link)
            assertEquals(p, TgProxy.parse(p.link))
        }
        assertNotNull(TgProxy.parse("https://t.me/proxy?server=A.Example.com.&port=443&secret=7gARIjNEVWZ3iJmqu8zd7v9leGFtcGxlLmNvbQ%3D%3D"))
    }

    @Test
    fun `broken links are refused`() {
        listOf(
            "", "https://t.me/durov", "tg://socks?server=1.2.3.4&port=1", link(0, key), link(70000, key), link(443, "abc"),
            "https://evil.com/proxy?server=1.2.3.4&port=443&secret=$key",
            "tg://proxy?server=a%0Ab.com&port=443&secret=$key", link(443, "dd$key" + "00"),
        ).forEach { assertNull(it, TgProxy.parse(it)) }
    }

    @Test
    fun `addresses inside the operator's network are not servers`() {
        assertFalse(TgProxy.isPublic(InetAddress.getByName("10.10.34.36")))
        assertTrue(TgProxy.isPublic(InetAddress.getByName("149.154.167.51")))
    }

    @Test
    fun `the feed keeps good lines and order`() {
        val p = TgFeed.parse("""{"v":1,"updatedAt":"2027-01-02T00:00:00Z","top":["${link(1, key)}","junk","${link(2, key)}","${link(1, key)}"]}""")!!
        assertEquals(listOf(1, 2), p.list.map { it.port })
        assertNull(TgFeed.parse("""{"updatedAt":"x","top":[]}"""))
        assertNull(TgFeed.parse("<html>"))
    }

    @Test
    fun `only Telegram's own answer counts`() {
        for (s in listOf(key, "dd$key", "ee$key$site")) {
            assertNotNull(s, ask(s, Server.GOOD))
            assertNull(s, ask(s, Server.WRONG_NONCE))
            assertNull(s, ask(s, Server.SILENT))
        }
        assertNull("the real site answered", ask("ee$key$site", Server.WRONG_KEY))
    }

    private enum class Server { GOOD, WRONG_NONCE, SILENT, WRONG_KEY }

    /** A proxy with Telegram behind it, on this machine. */
    private fun ask(secret: String, how: Server): Int? = ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { ss ->
        thread(isDaemon = true) {
            runCatching {
                ss.accept().use { s ->
                    val inp = DataInputStream(s.getInputStream())
                    val out = s.getOutputStream()
                    if (how == Server.SILENT) { Thread.sleep(1500); return@use }
                    val tls = secret.startsWith("ee")
                    fun rec(): ByteArray {
                        val h = ByteArray(5).also(inp::readFully)
                        return h + ByteArray(ByteBuffer.wrap(h).getShort(3).toInt()).also(inp::readFully)
                    }
                    if (tls) {
                        val hello = rec()
                        check(hello.size == 517)
                        val mac = hello.copyOfRange(11, 43)
                        hello.fill(0, 11, 43)
                        val want = TgProbe.hmac(keyBytes, hello)
                        check(want.copyOf(28).contentEquals(mac.copyOf(28)))
                        fun r(t: Int, n: Int) = byteArrayOf(t.toByte(), 3, 3, (n shr 8).toByte(), n.toByte()) + ByteArray(n)
                        val reply = r(0x16, 122) + r(0x14, 1) + r(0x17, 900)
                        val k = if (how == Server.WRONG_KEY) ByteArray(16) else keyBytes
                        TgProbe.hmac(k, mac + reply).copyInto(reply, 11)
                        out.write(reply)
                        rec()   // change cipher
                    }
                    val first = if (tls) rec().let { it.copyOfRange(5, it.size) } else ByteArray(64 + 44).also(inp::readFully)
                    val dec = TgProbe.ctr(TgProbe.sha256(first.copyOfRange(8, 40), keyBytes), first.copyOfRange(40, 56))
                    val back = first.copyOfRange(8, 56).reversedArray()
                    val enc = TgProbe.ctr(TgProbe.sha256(back.copyOfRange(0, 32), keyBytes), back.copyOfRange(32, 48))
                    val plain = dec.update(first)
                    check(plain[56] == (if (secret == key) 0xee else 0xdd).toByte())
                    val nonce = plain.copyOfRange(64 + 4 + 24, 64 + 4 + 40)
                    if (how == Server.WRONG_NONCE) nonce[0] = (nonce[0] + 1).toByte()
                    val body = ByteBuffer.allocate(88).order(ByteOrder.LITTLE_ENDIAN)
                        .putInt(84).putLong(0).putLong(1).putInt(64).putInt(0x05162463).put(nonce).array()
                    val e = enc.update(body)
                    // in two pieces, as a real line delivers it
                    for (part in listOf(e.copyOfRange(0, 30), e.copyOfRange(30, e.size))) {
                        out.write(if (tls) byteArrayOf(0x17, 3, 3, 0, part.size.toByte()) + part else part)
                        out.flush()
                    }
                    Thread.sleep(300)
                }
            }
        }
        TgProbe.ping(TgProxy.parse(link(ss.localPort, secret))!!, ss.inetAddress, 1000)
    }
}
