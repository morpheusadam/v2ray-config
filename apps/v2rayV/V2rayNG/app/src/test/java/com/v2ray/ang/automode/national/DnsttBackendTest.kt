package com.v2ray.ang.automode.national

import com.v2ray.ang.enums.EConfigType
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.atomic.AtomicInteger

private const val KEY = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"

/** A child process that has already exited (or runs until destroyed). */
private class FakeProc(private val exitsImmediately: Boolean) : Process() {
    @Volatile private var done = exitsImmediately
    private val latch = java.util.concurrent.CountDownLatch(if (exitsImmediately) 0 else 1)
    override fun getOutputStream(): OutputStream = OutputStream.nullOutputStream()
    override fun getInputStream(): InputStream = ByteArrayInputStream(ByteArray(0))
    override fun getErrorStream(): InputStream = ByteArrayInputStream(ByteArray(0))
    override fun waitFor(): Int { latch.await(); return 0 }
    override fun exitValue(): Int { if (!done) throw IllegalThreadStateException(); return 0 }
    override fun destroy() { done = true; latch.countDown() }
}

class DnsttCommandLineTest {
    @Test fun udpDefaultAndPort() {
        val plan = DnsTunnel.DnsttPlan("t.example.com", KEY, "9.9.9.9", 17053)
        assertEquals(
            listOf("/lib/libdnstt.so", "-udp", "9.9.9.9:53", "-pubkey", KEY, "t.example.com", "127.0.0.1:17053"),
            plan.argv("/lib/libdnstt.so"),
        )
        assertEquals(listOf("-udp", "9.9.9.9:5353"), DnsTunnel.resolverArgs("udp://9.9.9.9:5353"))
        assertEquals(listOf("-udp", "[2001:db8::1]:53"), DnsTunnel.resolverArgs("2001:db8::1"))
    }

    @Test fun dohAndDotFlags() {
        assertEquals(listOf("-doh", "https://dns.example/dns-query"), DnsTunnel.resolverArgs("https://dns.example/dns-query"))
        assertEquals(listOf("-dot", "dns.example:853"), DnsTunnel.resolverArgs("tls://dns.example"))
        assertEquals(listOf("-dot", "1.1.1.1:8853"), DnsTunnel.resolverArgs("dot://1.1.1.1:8853"))
        val p = DnsTunnel.DnsttPlan("t.example.com", KEY, "https://dns.example/q", 18000).argv("b")
        assertEquals(listOf("b", "-doh", "https://dns.example/q", "-pubkey", KEY, "t.example.com", "127.0.0.1:18000"), p)
    }

    @Test fun pubKeyAndDomainValidation() {
        assertTrue(DnsTunnel.validPubKey(KEY))
        assertFalse(DnsTunnel.validPubKey("PUB"))
        assertFalse(DnsTunnel.validPubKey(KEY.dropLast(1)))
    }

    @Test fun socksProfileForSocksServers() {
        val plan = DnsTunnel.DnsttPlan("t.example.com", KEY, "1.1.1.1", 7001)
        val p = DnsTunnel.dnsttSocksProfile(plan, "n", "u" to "pw")
        assertEquals(EConfigType.SOCKS, p.configType)
        assertEquals("127.0.0.1", p.server); assertEquals("7001", p.serverPort)
        assertEquals("u", p.username); assertEquals("pw", p.password)
        assertNull(DnsTunnel.dnsttSocksProfile(plan).username)
    }

    @Test fun innerProfileChoice() {
        val plan = DnsTunnel.DnsttPlan("t.example.com", KEY, "1.1.1.1", 7002)
        val blank = DnsTunnel.parse("dnstt://$KEY@t.example.com")!!
        assertEquals(EConfigType.SOCKS, NationalRunner.dnsttInnerProfile(blank, plan)!!.configType)
        val socks = blank.copy(innerLink = "socks5://user:secret@10.0.0.1:1080")
        val sp = NationalRunner.dnsttInnerProfile(socks, plan)!!
        assertEquals(EConfigType.SOCKS, sp.configType)
        assertEquals("127.0.0.1", sp.server); assertEquals("user", sp.username); assertEquals("secret", sp.password)
        assertNull(NationalRunner.dnsttInnerProfile(blank.copy(innerLink = "garbage"), plan))
    }
}

class DnsttPortAndOrderTest {
    @Test fun preferredWhenFree() {
        assertEquals(17053, DnsTunnel.pickPort(isFree = { true }))
    }

    @Test fun randomWhenPreferredBusy() {
        val seq = listOf(30001, 30002).iterator()
        val got = DnsTunnel.pickPort(isFree = { it != 17053 && it != 30001 }, random = { seq.next() })
        assertEquals(30002, got)
    }

    @Test fun noneFree() {
        assertEquals(-1, DnsTunnel.pickPort(isFree = { false }, random = { 40000 }, tries = 3))
    }

    @Test fun realLoopbackPortIsUsable() {
        val p = DnsTunnel.pickPort()
        assertTrue(p in 1..65535)
    }

    private fun ep(kind: String, d: String) = DnsTunnel.parse("dnstt://$KEY@$d?kind=$kind")!!

    @Test fun dnsttFirstThenXdns() {
        val eps = listOf(ep("xdns", "x1.example.com"), ep("dnstt", "d1.example.com"), ep("xdns", "x2.example.com"), ep("dnstt", "d2.example.com"))
        assertEquals(
            listOf("d1.example.com", "d2.example.com", "x1.example.com", "x2.example.com"),
            DnsTunnel.orderEndpoints(eps, true).map { it.domain },
        )
    }

    @Test fun dnsttDroppedWhenUnavailable() {
        val eps = listOf(ep("dnstt", "d1.example.com"), ep("xdns", "x1.example.com"))
        assertEquals(listOf("x1.example.com"), DnsTunnel.orderEndpoints(eps, false).map { it.domain })
    }
}

class DnsttProcessBackendTest {
    private fun binary(): File = File.createTempFile("libdnstt", ".so").apply { setExecutable(true); deleteOnExit() }
    private val plan = DnsTunnel.DnsttPlan("t.example.com", KEY, "1.1.1.1", 17999)

    @Test fun missingBinaryIsUnavailable() {
        val b = DnsttProcessBackend(File("/nonexistent/libdnstt.so"))
        assertFalse(b.available)
        assertFalse(b.start(plan))
    }

    @Test fun badPubKeyNotLaunched() {
        val n = AtomicInteger()
        val b = DnsttProcessBackend(binary(), launcher = { n.incrementAndGet(); FakeProc(false) }, health = { true })
        assertFalse(b.start(plan.copy(pubKey = "PUB")))
        assertEquals(0, n.get())
    }

    @Test fun startPassesArgvAndStopKills() {
        var argv: List<String>? = null
        var proc: FakeProc? = null
        val f = binary()
        val b = DnsttProcessBackend(f, launcher = { argv = it; FakeProc(false).also { p -> proc = p } }, health = { true })
        assertTrue(b.start(plan))
        assertEquals(f.absolutePath, argv!![0]); assertEquals("127.0.0.1:17999", argv!!.last())
        assertTrue(b.running)
        b.stop()
        assertFalse(b.running)
        assertEquals(0, proc!!.exitValue()) // stop() destroyed the child
    }

    @Test fun unhealthyStartFails() {
        val b = DnsttProcessBackend(binary(), launcher = { FakeProc(false) }, health = { false }, startupMs = 300, pollMs = 50)
        assertFalse(b.start(plan))
        assertFalse(b.running)
    }

    @Test fun deadChildrenRestartCapped() {
        val n = AtomicInteger()
        var firstProc: FakeProc? = null
        val b = DnsttProcessBackend(
            binary(),
            launcher = {
                val k = n.incrementAndGet()
                // children that exit immediately; the very first stays up until we kill it
                if (k == 1) FakeProc(false).also { firstProc = it } else FakeProc(true)
            },
            health = { true },
            restartDelayMs = 0, startupMs = 500, pollMs = 10,
        )
        assertTrue(b.start(plan))
        firstProc!!.destroy() // simulate a crash of the running child
        val end = System.currentTimeMillis() + 3000
        while (System.currentTimeMillis() < end && b.restarts < DnsttProcessBackend.MAX_RESTARTS) Thread.sleep(20)
        Thread.sleep(300) // would show a 3rd restart if the cap were broken
        assertEquals(DnsttProcessBackend.MAX_RESTARTS, b.restarts)
        assertTrue(n.get() <= 1 + DnsttProcessBackend.MAX_RESTARTS)
        b.stop()
    }
}
