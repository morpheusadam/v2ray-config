package com.v2ray.ang.automode.smart

import com.google.gson.JsonParser
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.DataInputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

class SmartLineTest {
    private val closing = ArrayList<AutoCloseable>()
    @After fun tearDown() = closing.forEach { it.close() }

    /** The core's port of one server: answers the opening with its own name, then echoes. Silent or refusing when told so. */
    private inner class Fake(val name: String, @Volatile var mode: String = "ok") {
        val asked = AtomicInteger()
        private val ss = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")).also { closing += it }
        val server = SmartServer(name, ss.localPort)
        init {
            thread(isDaemon = true) { runCatching { while (true) { val s = ss.accept(); thread(isDaemon = true) { runCatching { s.use(::serve) } } } } }
        }
        private fun serve(s: Socket) {
            val i = DataInputStream(s.getInputStream()); val o = s.getOutputStream()
            i.readFully(ByteArray(7)); i.readFully(ByteArray(i.readUnsignedByte() + 2))
            o.write(byteArrayOf(5, 0, 5, 0, 0, 1, 0, 0, 0, 0, 0, 0))
            asked.incrementAndGet()
            val b = ByteArray(40_000); val n = i.read(b)
            when (mode) { "silent" -> { Thread.sleep(60_000); return }; "closes" -> return }
            o.write("$name:$n;".toByteArray())
            while (true) { val k = i.read(b); if (k < 0) return; if (mode == "silent") { Thread.sleep(60_000) }; o.write(b, 0, k) }
        }
    }

    private fun line(vararg f: Fake, probe: (SmartServer) -> Boolean = { true }) =
        SmartLine(f.map { it.server }, probe).start().also { closing += it }

    /** Fast for so long that the other one's first probe does not overtake it. */
    private fun SmartServer.best() = repeat(20) { good(1) }

    private val hello = byteArrayOf(0x16, 3, 1, 0, 10) + ByteArray(10)

    private fun open(l: SmartLine, first: ByteArray, port: Int = 443): Socket = Socket("127.0.0.1", l.port).also {
        closing += it
        it.soTimeout = 9_000
        SmartLineTestSocks.connect(it, "example.com", port)
        it.getOutputStream().write(first)
    }

    private fun Socket.text(): String? = ByteArray(200).let { b -> getInputStream().read(b).let { n -> if (n < 0) null else String(b, 0, n) } }

    @Test
    fun `a silent or refusing server costs a moment, not the connection`() {
        for (mode in listOf("silent", "closes")) {
            val a = Fake("a", mode); val b = Fake("b")
            a.server.best()
            val s = open(line(a, b), hello)
            assertEquals("b:15;", s.text())
            assertEquals(1, a.asked.get())
            s.getOutputStream().write("more".toByteArray())
            assertEquals("more", s.text())
        }
    }

    @Test
    fun `a server that answers in time is the only one asked`() {
        val a = Fake("a"); val b = Fake("b")
        a.server.best()
        repeat(3) { assertEquals("a:15;", open(line(a, b), hello).text()) }
        assertEquals(0, b.asked.get())
    }

    @Test
    fun `bytes that must not be repeated go to one server`() {
        val a = Fake("a", "closes"); val b = Fake("b")
        a.server.best()
        val l = line(a, b)
        assertNull(open(l, "POST /pay".toByteArray(), 80).text())
        assertEquals(0, b.asked.get())
        assertEquals(1, l.lost.get())
        assertTrue(SmartLine.repeatable("GET / ".toByteArray(), 80))
        assertTrue(SmartLine.repeatable(byteArrayOf(0, 20), 53))
        assertFalse(SmartLine.repeatable(byteArrayOf(0x16, 9, 9, 9, 9), 443))
    }

    @Test
    fun `a hello that arrives in two pieces is passed on whole`() {
        val a = Fake("a")
        val s = open(line(a), hello.copyOf(7))
        Thread.sleep(150)
        s.getOutputStream().write(hello.copyOfRange(7, 15))
        assertEquals("a:15;", s.text())
    }

    @Test
    fun `everybody down, then one comes back while the app still waits`() {
        val a = Fake("a", "closes"); val b = Fake("b", "closes")
        val s = open(line(a, b), hello)
        thread { Thread.sleep(1_500); b.mode = "ok" }
        assertEquals("b:15;", s.text())
    }

    @Test
    fun `a connection stuck on a dead server is closed so the app asks again`() {
        val a = Fake("a")
        val s = open(line(a, probe = { false }), hello)
        assertEquals("a:15;", s.text())
        a.server.bad(); a.server.bad()
        a.mode = "silent"
        s.soTimeout = 14_000
        s.getOutputStream().write(1)
        val t = System.currentTimeMillis()
        assertNull(runCatching { s.text() }.getOrNull())
        assertTrue(System.currentTimeMillis() - t in 6_000..13_000)
    }

    @Test
    fun `UDP is refused`() {
        Socket("127.0.0.1", line(Fake("a")).port).use { s ->
            s.getOutputStream().write(byteArrayOf(5, 1, 0, 5, 3, 0, 1, 0, 0, 0, 0, 0, 0))
            val r = ByteArray(12).also { DataInputStream(s.getInputStream()).readFully(it) }
            assertEquals(7, r[3].toInt())
        }
    }

    @Test
    fun `the living come first by speed, then the lately living`() {
        val fast = SmartServer("fast", 1).apply { repeat(9) { good(100) } }
        val slow = SmartServer("slow", 2).apply { good(3000) }
        val rested = SmartServer("rested", 3).apply { good(1); bad() }
        val never = SmartServer("never", 4)
        val gone = SmartServer("gone", 5).apply { good(1); repeat(5) { bad() } }
        assertEquals(listOf("fast", "slow", "rested", "never", "gone"), listOf(gone, never, rested, slow, fast).sortedBy { it.rank() }.map { it.name })
    }

    @Test
    fun `the config gets one port per server and keeps everything else`() {
        fun cfg(addr: String, dialer: String?) = """{"inbounds":[{"tag":"socks","port":10808}],"outbounds":[
            {"tag":"proxy","protocol":"vless","settings":{"address":"$addr"}${dialer?.let { ""","streamSettings":{"sockopt":{"dialerProxy":"$it"}}""" } ?: ""}},
            {"tag":"direct","protocol":"freedom"},{"tag":"frag","protocol":"freedom","settings":{"fragment":{"length":"$addr"}}}],
            "dns":{"servers":["1.1.1.1",{"address":"10.1.1.1"},"https://dns.google/dns-query"],"hosts":{"$addr":["9.9.9.9"]}},
            "routing":{"rules":[{"type":"field","outboundTag":"direct","domain":["geosite:ir"]}]}}"""
        val j = JsonParser.parseString(SmartConfig.weave(listOf(cfg("a.com", null), cfg("b.com", "frag")), listOf(2001, 2002), 3000)).asJsonObject
        val outs = j.getAsJsonArray("outbounds").map { it.asJsonObject }
        assertEquals(listOf("proxy", "direct", "frag", "smart-out-0-proxy", "smart-out-1-proxy", "smart-out-1-frag"), outs.map { it.get("tag").asString })
        assertEquals(3000, outs[0].getAsJsonObject("settings").getAsJsonArray("servers")[0].asJsonObject.get("port").asInt)
        assertTrue(outs[4].toString().contains(""""dialerProxy":"smart-out-1-frag""""))
        assertTrue(outs[5].toString().contains("b.com"))
        assertEquals(listOf(10808, 2001, 2002), j.getAsJsonArray("inbounds").map { it.asJsonObject.get("port").asInt })
        val rules = j.getAsJsonObject("routing").getAsJsonArray("rules").map { it.asJsonObject.get("outboundTag").asString }
        assertEquals(listOf("smart-out-0-proxy", "smart-out-1-proxy", "direct"), rules)
        assertEquals(setOf("a.com", "b.com"), j.getAsJsonObject("dns").getAsJsonObject("hosts").keySet())
        assertEquals("tcp://1.1.1.1", j.getAsJsonObject("dns").getAsJsonArray("servers")[0].asString)
    }
}

private object SmartLineTestSocks {
    fun connect(s: Socket, host: String, port: Int) {
        val h = host.toByteArray()
        s.getOutputStream().write(byteArrayOf(5, 1, 0, 5, 1, 0, 3, h.size.toByte()) + h + byteArrayOf((port shr 8).toByte(), port.toByte()))
        DataInputStream(s.getInputStream()).readFully(ByteArray(12))
    }
}
