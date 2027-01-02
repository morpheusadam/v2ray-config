package com.v2ray.ang.automode.smart

import java.io.DataInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLSocketFactory

/** One server behind the line, reached through the core's own local SOCKS port for it. */
class SmartServer(val name: String, val port: Int) {
    @Volatile var okAt = 0L; private set
    @Volatile var fails = 0; private set
    /** Usual time to the first answer. */
    @Volatile var ms = 3_000.0; private set
    /** User traffic got no answer: the site or the server? A probe decides. */
    @Volatile var doubt = false
    @Volatile internal var probedAt = 0L
    @Volatile internal var probing = false
    internal val open: MutableSet<SmartLine.Conn> = ConcurrentHashMap.newKeySet()

    val alive get() = fails == 0 && okAt > 0

    @Synchronized fun good(took: Long, now: Long = System.currentTimeMillis()) {
        okAt = now; fails = 0; doubt = false; ms = ms * 0.7 + took * 0.3
    }

    @Synchronized fun bad() { fails++; doubt = false }

    /** Lower is better: alive ones by speed, then the dead by how lately they worked. */
    internal fun rank(): Double = when {
        alive -> ms
        fails <= 3 -> 1e9 - okAt / 1e6
        else -> 1e10 - okAt / 1e6
    }
}

/**
 * The stable line for an internet cut. There, a server's way abroad comes and goes within seconds to minutes while its
 * door stays open, so no choice of one "best" server holds. Every new connection is offered to the best server, and
 * moments later to the next one too; the first that brings an answer carries it. A server that died a second ago costs
 * a moment, not the connection. Measured 2 Jan 2027, same servers and minutes: 29 of 31 pages against 15 of 31.
 *
 * A local SOCKS5 server for the core's "proxy" outbound. Only opening bytes that are harmless to repeat (a TLS hello,
 * HTTP GET/HEAD, a DNS question) are offered more than once.
 */
class SmartLine(
    private val servers: List<SmartServer>,
    private val probe: (SmartServer) -> Boolean = ::probe204,
) : AutoCloseable {
    internal class Conn(private val up: Socket, private val down: Socket) {
        @Volatile var sentAt = 0L
        @Volatile var gotAt = System.currentTimeMillis()
        fun close() { up.quiet(); down.quiet() }
    }

    private class Offer(val server: SmartServer) {
        @Volatile var socket: Socket? = null
        @Volatile var cancelled = false
        var answer: ByteArray? = null
        fun cancel() { cancelled = true; socket?.quiet() }
    }

    private val listener = ServerSocket(0, 256, InetAddress.getByName("127.0.0.1"))
    val port: Int get() = listener.localPort
    private val pending = AtomicInteger()
    private val probes = Semaphore(PROBES_AT_ONCE)
    private val clients: MutableSet<Socket> = ConcurrentHashMap.newKeySet()
    @Volatile private var usedAt = System.currentTimeMillis()
    @Volatile private var closed = false
    val answered = AtomicInteger()
    val lost = AtomicInteger()

    fun start() = apply {
        spawn("accept") { while (!closed) { val s = listener.accept(); spawn("conn") { serve(s) } } }
        spawn("watch") { while (!closed) { watch(System.currentTimeMillis()); Thread.sleep(1_000) } }
    }

    override fun close() {
        closed = true
        runCatching { listener.close() }
        clients.forEach { it.quiet() }
        servers.forEach { s -> s.open.forEach { it.close() } }
    }

    // shortcut: two threads per open connection; move the pumping to one selector if phones show thread trouble.
    private fun spawn(what: String, body: () -> Unit) =
        Thread(null, { try { body() } catch (_: Exception) {} }, "smart-$what", 128 * 1024).apply { isDaemon = true; start() }

    private fun serve(client: Socket) {
        clients += client
        try {
            client.tcpNoDelay = true
            client.soTimeout = 30_000
            val inp = DataInputStream(client.getInputStream())
            val out = client.getOutputStream()
            val (host, port) = acceptSocks(inp, out) ?: return
            usedAt = System.currentTimeMillis()
            val first = opening(client, inp) ?: return
            val won = if (repeatable(first, port)) race(host, port, first) else only(host, port, first)
            if (won == null) { lost.incrementAndGet(); return }
            answered.incrementAndGet()
            carry(client, inp, out, won)
        } finally {
            clients -= client
            client.quiet()
        }
    }

    /** The bytes the app opens with; empty when it waits for the far side to speak first, null when it left. */
    private fun opening(client: Socket, inp: InputStream): ByteArray? {
        val buf = ByteArray(BUF)
        client.soTimeout = 600
        var n = try { inp.read(buf) } catch (_: SocketTimeoutException) { return ByteArray(0) }
        if (n < 0) return null
        if (isTls(buf, n)) {    // the whole hello, or the other servers would get half of it
            client.soTimeout = 10_000
            val need = minOf(5 + ((buf[3].toInt() and 0xff) shl 8) + (buf[4].toInt() and 0xff), buf.size)
            while (n < need) { val k = inp.read(buf, n, buf.size - n); if (k < 0) return null; n += k }
        }
        return buf.copyOf(n)
    }

    private fun race(host: String, port: Int, first: ByteArray): Offer? {
        val end = System.currentTimeMillis() + GIVE_UP_MS
        val answers = LinkedBlockingQueue<Offer>()
        val running = ArrayList<Offer>()
        val asked = HashSet<SmartServer>()
        var turn = 0
        try {
            while (!closed) {
                val left = end - System.currentTimeMillis()
                if (left <= 0) break
                val free = ranked().filter { s -> running.none { it.server === s } }
                var wait = 1_000L
                if (free.isNotEmpty() && running.size < offersAtOnce()) {
                    val fresh = free.firstOrNull { it !in asked }
                    val s = fresh ?: free[turn++ % free.size]
                    asked += s
                    running += Offer(s).also { o -> spawn("offer") { offer(o, host, port, first); answers.put(o) } }
                    wait = when {
                        fresh == null -> 1_500L                       // everybody was asked once: now calmly
                        s.alive -> (1.3 * s.ms).toLong().coerceIn(350L, 1_500L)
                        else -> 250L
                    }
                }
                val done = answers.poll(minOf(wait, left), TimeUnit.MILLISECONDS) ?: continue
                running -= done
                if (done.answer != null) {
                    running.forEach { it.server.doubt = true }        // asked earlier, still silent
                    return done
                }
                if (running.isEmpty() && asked.size >= servers.size) Thread.sleep(1_000)
            }
            return null
        } finally {
            running.forEach { it.cancel() }
        }
    }

    /** Not safe to send twice: the best server gets it, alone. */
    private fun only(host: String, port: Int, first: ByteArray): Offer? {
        val o = Offer(ranked().first())
        offer(o, host, port, first, 30_000)
        return o.takeIf { it.answer != null }
    }

    private fun ranked() = servers.map { it.rank() to it }.sortedBy { it.first }.map { it.second }

    /** Many unanswered connections at once choke a home modem. */
    private fun offersAtOnce() = pending.get().let { if (it < 24) 4 else if (it < 60) 2 else 1 }

    private fun offer(o: Offer, host: String, port: Int, first: ByteArray, timeoutMs: Int = 12_000) {
        pending.incrementAndGet()
        val t = System.currentTimeMillis()
        try {
            val s = Socket()
            o.socket = s
            if (o.cancelled) throw IOException("cancelled")
            connectThrough(s, o.server.port, host, port, timeoutMs)
            s.getOutputStream().write(first)
            val buf = ByteArray(BUF)
            val n = s.getInputStream().read(buf)
            if (n < 0) throw IOException("closed")
            s.soTimeout = 0
            o.server.good(System.currentTimeMillis() - t)
            o.answer = buf.copyOf(n)
        } catch (_: Exception) {
            o.socket?.quiet()
            if (!o.cancelled) o.server.doubt = true
        } finally {
            pending.decrementAndGet()
        }
    }

    private fun carry(client: Socket, inp: InputStream, out: OutputStream, won: Offer) {
        val far = won.socket!!
        val conn = Conn(client, far)
        won.server.open += conn
        try {
            if (won.cancelled || closed) return
            client.soTimeout = 0
            out.write(won.answer!!)
            val down = spawn("down") {
                try {
                    pump(far.getInputStream(), out) { conn.gotAt = it }
                    client.shutdownOutput()
                } catch (_: Exception) { conn.close() }
            }
            try {
                pump(inp, far.getOutputStream()) { conn.sentAt = it }
                far.shutdownOutput()
            } catch (_: Exception) { conn.close() }
            down.join()
        } finally {
            won.server.open -= conn
            conn.close()
        }
    }

    private inline fun pump(from: InputStream, to: OutputStream, seen: (Long) -> Unit) {
        val buf = ByteArray(BUF)
        while (true) {
            val n = from.read(buf)
            if (n < 0) return
            to.write(buf, 0, n)
            seen(System.currentTimeMillis().also { usedAt = it })
        }
    }

    /** Asks the servers how they are, only while somebody uses the line: on a phone every question costs data. */
    private fun watch(now: Long) {
        val order = ranked()
        val inUse = now - usedAt < IN_USE_MS
        order.forEachIndexed { i, s ->
            val every = when {
                s.alive -> if (i < 3) 20_000L else 60_000L
                s.okAt > now - 7_200_000L || s.fails == 0 -> 30_000L
                else -> 120_000L
            }
            // Traffic that just worked is proof enough.
            val due = now - maxOf(s.probedAt, s.okAt) > every || (s.doubt && s.fails == 0 && now - s.probedAt > 3_000)
            if (inUse && due && !s.probing && probes.tryAcquire()) {
                s.probing = true
                s.probedAt = now
                spawn("probe") {
                    try { if (probe(s)) s.good((System.currentTimeMillis() - now) / 2) else s.bad() }
                    finally { s.probing = false; probes.release() }
                }
            }
            // Waiting for an answer from a dead server: closed, so the app asks again and gets a live one.
            if (s.fails >= 2) s.open.forEach { c -> if (c.sentAt >= c.gotAt && now - c.sentAt > 8_000) c.close() }
        }
    }

    companion object {
        private const val BUF = 32 * 1024
        private const val GIVE_UP_MS = 28_000L
        private const val IN_USE_MS = 60_000L
        private const val PROBES_AT_ONCE = 3

        private fun Socket.quiet() { runCatching { close() } }

        private fun isTls(b: ByteArray, n: Int) = n >= 5 && b[0].toInt() == 0x16 && b[1].toInt() == 3

        internal fun repeatable(first: ByteArray, port: Int): Boolean =
            first.isEmpty() || isTls(first, first.size) || port == 53 ||
                String(first, 0, minOf(5, first.size), Charsets.ISO_8859_1).let { it.startsWith("GET ") || it == "HEAD " }

        /** SOCKS5 from the core: TCP only, UDP is refused and browsers fall back to TCP. */
        private fun acceptSocks(inp: DataInputStream, out: OutputStream): Pair<String, Int>? {
            if (inp.readUnsignedByte() != 5) return null
            inp.skipFully(inp.readUnsignedByte())
            out.write(byteArrayOf(5, 0))
            inp.readUnsignedByte()
            val command = inp.readUnsignedByte()
            inp.readUnsignedByte()
            val host = when (inp.readUnsignedByte()) {
                1 -> InetAddress.getByAddress(ByteArray(4).also(inp::readFully)).hostAddress
                3 -> String(ByteArray(inp.readUnsignedByte()).also(inp::readFully), Charsets.US_ASCII)
                4 -> InetAddress.getByAddress(ByteArray(16).also(inp::readFully)).hostAddress
                else -> return null
            }
            val port = inp.readUnsignedShort()
            out.write(byteArrayOf(5, if (command == 1) 0 else 7, 0, 1, 0, 0, 0, 0, 0, 0))
            return if (command == 1) host!! to port else null
        }

        private fun DataInputStream.skipFully(n: Int) = readFully(ByteArray(n))

        /** Through the core's local port of one server; leaves [s] with [timeoutMs] as its read limit. */
        internal fun connectThrough(s: Socket, localPort: Int, host: String, port: Int, timeoutMs: Int) {
            s.tcpNoDelay = true
            s.connect(InetSocketAddress("127.0.0.1", localPort), 3_000)
            s.soTimeout = timeoutMs
            val name = host.toByteArray(Charsets.US_ASCII)
            s.getOutputStream().write(
                byteArrayOf(5, 1, 0, 5, 1, 0, 3, name.size.toByte()) + name + byteArrayOf((port shr 8).toByte(), port.toByte())
            )
            val inp = DataInputStream(s.getInputStream())
            inp.skipFully(2)
            inp.readUnsignedByte()
            if (inp.readUnsignedByte() != 0) throw IOException("refused")
            inp.readUnsignedByte()
            when (inp.readUnsignedByte()) { 1 -> inp.skipFully(6); 4 -> inp.skipFully(18); else -> inp.skipFully(inp.readUnsignedByte() + 2) }
        }

        /** A real HTTPS answer from abroad through [s], on its own connection. */
        internal fun probe204(s: SmartServer): Boolean = Socket().use { raw ->
            runCatching {
                connectThrough(raw, s.port, PROBE_HOST, 443, 12_000)
                val tls = (SSLSocketFactory.getDefault() as SSLSocketFactory).createSocket(raw, PROBE_HOST, 443, true)
                tls.getOutputStream().write("GET /generate_204 HTTP/1.1\r\nHost: $PROBE_HOST\r\nConnection: close\r\n\r\n".toByteArray())
                val head = ByteArray(12).also { DataInputStream(tls.getInputStream()).readFully(it) }
                String(head, Charsets.US_ASCII).endsWith(" 204")
            }.getOrDefault(false)
        }

        private const val PROBE_HOST = "www.youtube.com"
    }
}
