package com.v2ray.ang.automode.telegram

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.InetAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Asks Telegram itself for an answer through an MTProto proxy. An open port proves nothing: on a cut, or behind a
 * filter, plenty of addresses accept a connection. Only a `resPQ` carrying our own nonce comes from Telegram.
 */
object TgProbe {
    private const val DC = 2
    private const val REQ_PQ_MULTI = 0xbe7e8ef1.toInt()
    private const val RES_PQ = 0x05162463
    private const val MAX_RECORD = 17_000
    private val random = SecureRandom()

    /** Milliseconds from the question to Telegram's answer, or null when none came within [timeoutMs]. Blocking. */
    fun ping(p: TgProxy, address: InetAddress, timeoutMs: Int): Int? = try {
        Socket().use { s ->
            val end = System.nanoTime() + timeoutMs * 1_000_000L
            s.tcpNoDelay = true
            s.connect(InetSocketAddress(address, p.port), timeoutMs)
            val raw = Reader(s, end)
            val nonce = ByteArray(16).also(random::nextBytes)
            val (header, enc, dec) = obfuscation(p)
            val question = header + enc.update(frame(reqPq(nonce), p.padded))
            val started: Long
            val read: (Int) -> ByteArray
            if (p.domain == null) {
                started = System.nanoTime()
                s.getOutputStream().write(question)
                read = { n -> dec.update(raw.read(n)) }
            } else {
                fakeTls(s, raw, p.key, p.domain)
                started = System.nanoTime()
                s.getOutputStream().write(CHANGE_CIPHER + byteArrayOf(0x17, 3, 3) + short(question.size) + question)
                read = tlsBody(raw, dec)
            }
            if (isAnswer(read, nonce)) ((System.nanoTime() - started) / 1_000_000).toInt().coerceAtLeast(1) else null
        }
    } catch (_: Exception) {
        null
    }

    private val CHANGE_CIPHER = byteArrayOf(0x14, 3, 3, 0, 1, 1)

    private class Reader(private val socket: Socket, private val end: Long) {
        private val input: InputStream = socket.getInputStream()

        fun read(n: Int): ByteArray {
            val out = ByteArray(n)
            var at = 0
            while (at < n) {
                val left = (end - System.nanoTime()) / 1_000_000
                if (left <= 0) throw SocketTimeoutException()
                socket.soTimeout = left.toInt()
                val got = input.read(out, at, n - at)
                if (got < 0) throw IOException("closed")
                at += got
            }
            return out
        }

        /** One whole TLS record, header included. */
        fun record(): ByteArray {
            val h = read(5)
            val n = ((h[3].toInt() and 0xff) shl 8) or (h[4].toInt() and 0xff)
            if (h[1].toInt() != 3 || n > MAX_RECORD) throw IOException("not TLS")
            return h + read(n)
        }
    }

    private fun tlsBody(raw: Reader, dec: Cipher): (Int) -> ByteArray {
        var buf = ByteArray(0)
        return { n ->
            while (buf.size < n) {
                val r = raw.record()
                when (r[0].toInt()) {
                    0x17 -> if (r.size > 5) buf += dec.update(r, 5, r.size - 5)
                    0x14 -> Unit
                    else -> throw IOException("unexpected record")
                }
            }
            buf.copyOfRange(0, n).also { buf = buf.copyOfRange(n, buf.size) }
        }
    }

    private fun isAnswer(read: (Int) -> ByteArray, nonce: ByteArray): Boolean {
        val n = little(read(4)).int and 0x7fffffff
        if (n !in 40..4096) return false
        val d = read(n)
        return little(d).getLong(0) == 0L && little(d).getInt(20) == RES_PQ && d.copyOfRange(24, 40).contentEquals(nonce)
    }

    private fun reqPq(nonce: ByteArray): ByteArray {
        val now = System.currentTimeMillis()
        val id = ((now / 1000 shl 32) or ((now % 1000 shl 32) / 1000)) and 3L.inv()
        return little(ByteArray(40)).putLong(0L).putLong(id).putInt(20).putInt(REQ_PQ_MULTI).put(nonce).array()
    }

    private fun frame(body: ByteArray, padded: Boolean): ByteArray {
        val all = if (padded) body + ByteArray(random.nextInt(4) * 4).also(random::nextBytes) else body
        return little(ByteArray(4)).putInt(all.size).array() + all
    }

    /** MTProto "obfuscated2": the 64-byte opening plus the ciphers both directions use after it. */
    private fun obfuscation(p: TgProxy): Triple<ByteArray, Cipher, Cipher> {
        val b = ByteArray(64)
        do random.nextBytes(b) while (isReserved(b))
        b.fill((if (p.padded) 0xdd else 0xee).toByte(), 56, 60)
        b[60] = DC.toByte()
        b[61] = 0
        val back = b.copyOfRange(8, 56).reversedArray()
        val enc = ctr(sha256(b.copyOfRange(8, 40), p.key), b.copyOfRange(40, 56))
        val dec = ctr(sha256(back.copyOfRange(0, 32), p.key), back.copyOfRange(32, 48))
        return Triple(b.copyOfRange(0, 56) + enc.update(b).copyOfRange(56, 64), enc, dec)
    }

    /** Openings that would be read as another protocol. */
    private fun isReserved(b: ByteArray): Boolean {
        val first = ByteBuffer.wrap(b).int
        return b[0] == 0xef.toByte() || ByteBuffer.wrap(b).getInt(4) == 0 ||
            first in intArrayOf(0x48454144, 0x504f5354, 0x47455420, 0x4f505449, 0x16030102, -0x11111112, -0x22222223)
    }

    /** The TLS 1.3 handshake an "ee" proxy expects: both sides prove the secret inside their `random` field. */
    private fun fakeTls(s: Socket, raw: Reader, key: ByteArray, domain: ByteArray) {
        val hello = clientHello(domain)
        val mac = hmac(key, hello)
        val time = little(ByteArray(4)).putInt((System.currentTimeMillis() / 1000).toInt()).array()
        for (i in 0..3) mac[28 + i] = (mac[28 + i].toInt() xor time[i].toInt()).toByte()
        mac.copyInto(hello, 11)
        s.getOutputStream().write(hello)
        val reply = raw.record() + raw.record() + raw.record()
        if (reply[0].toInt() != 0x16 || reply.size < 43) throw IOException("no TLS reply")
        val theirs = reply.copyOfRange(11, 43)
        reply.fill(0, 11, 43)
        // The real site behind the name answered instead of the proxy.
        if (!hmac(key, mac + reply).contentEquals(theirs)) throw IOException("not the proxy")
    }

    private fun clientHello(domain: ByteArray): ByteArray {
        fun ext(type: Int, d: ByteArray) = short(type) + short(d.size) + d
        fun rnd(n: Int) = ByteArray(n).also(random::nextBytes)
        val ciphers = hex("130113021303c02bc02fc02cc030cca9cca8c013c014009c009d002f0035")
        val head = hex("0303") + ByteArray(32) + hex("20") + rnd(32) + short(ciphers.size) + ciphers + hex("0100")
        val exts = ByteArrayOutputStream().apply {
            write(ext(0, short(domain.size + 3) + hex("00") + short(domain.size) + domain))
            write(ext(23, ByteArray(0)))
            write(ext(0xff01, hex("00")))
            write(ext(10, hex("0006001d00170018")))
            write(ext(11, hex("0100")))
            write(ext(16, hex("000c02683208687474702f312e31")))
            write(ext(13, hex("001004030804040105030805050108060601")))
            write(ext(51, hex("0024001d0020") + rnd(32)))
            write(ext(45, hex("0101")))
            write(ext(43, hex("0403040303")))
            // The proxies take a 517-byte record only, the size browsers pad to.
            val pad = 508 - head.size - 2 - size() - 4
            if (pad >= 0) write(ext(21, ByteArray(pad)))
        }.toByteArray()
        val body = head + short(exts.size) + exts
        val hs = byteArrayOf(1, 0) + short(body.size) + body
        return hex("160301") + short(hs.size) + hs
    }

    private fun short(n: Int) = byteArrayOf((n shr 8).toByte(), n.toByte())
    private fun little(b: ByteArray): ByteBuffer = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN)
    private fun hex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    internal fun sha256(vararg parts: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").apply { parts.forEach(::update) }.digest()

    internal fun hmac(key: ByteArray, data: ByteArray): ByteArray =
        Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec(key, "HmacSHA256")) }.doFinal(data)

    internal fun ctr(key: ByteArray, iv: ByteArray): Cipher =
        Cipher.getInstance("AES/CTR/NoPadding").apply { init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(iv)) }
}
