package com.v2ray.ang.automode.telegram

import java.net.InetAddress
import java.net.URI
import java.net.URLDecoder
import java.util.Base64

/** One MTProto proxy, as published in `tg://proxy?server=…&port=…&secret=…`. */
class TgProxy private constructor(
    val host: String,
    val port: Int,
    private val secret: String,
    internal val key: ByteArray,
    /** Padded frames ("dd" and "ee" secrets). */
    internal val padded: Boolean,
    /** The site an "ee" proxy pretends to be; null for the others. */
    internal val domain: ByteArray?,
) {
    /** The https form: Telegram opens it as a proxy, and every messenger makes it tappable. */
    val link get() = "https://t.me/proxy?${query()}"

    /** Goes straight to the Telegram app. */
    val appLink get() = "tg://proxy?${query()}"

    private fun query() = "server=$host&port=$port&secret=$secret"

    override fun equals(other: Any?) = other is TgProxy && other.host == host && other.port == port
    override fun hashCode() = host.hashCode() * 31 + port

    companion object {
        private val HOST = Regex("[a-z0-9.-]{4,253}")
        private val HEX = Regex("([0-9a-fA-F]{2})+")
        private val SECRET = Regex("[A-Za-z0-9_=-]{22,512}")

        fun parse(link: String): TgProxy? = runCatching {
            val uri = URI(link.trim())
            val isProxy = (uri.scheme == "tg" && uri.host == "proxy") || (uri.host == "t.me" && uri.path == "/proxy")
            if (!isProxy) return null
            val q = uri.rawQuery.split('&').associate {
                it.substringBefore('=') to URLDecoder.decode(it.substringAfter('=', "").replace("+", "%2B"), "UTF-8")
            }
            val host = q.getValue("server").trim().trimEnd('.').lowercase()
            val port = q.getValue("port").toInt()
            val secret = q.getValue("secret").replace(' ', '+').replace('+', '-').replace('/', '_')
            if (!HOST.matches(host) || port !in 1..65535 || !SECRET.matches(secret)) return null
            val b = if (HEX.matches(secret)) secret.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            else Base64.getUrlDecoder().decode(secret.trimEnd('='))
            val first = b[0].toInt() and 0xff
            when {
                b.size == 16 -> TgProxy(host, port, secret, b, false, null)
                b.size == 17 && first == 0xdd -> TgProxy(host, port, secret, b.copyOfRange(1, 17), true, null)
                b.size in 18..199 && first == 0xee ->
                    TgProxy(host, port, secret, b.copyOfRange(1, 17), true, b.copyOfRange(17, b.size))
                else -> null
            }
        }.getOrNull()

        /** Filtered names resolve to addresses inside the operator's own network. */
        internal fun isPublic(a: InetAddress) =
            !(a.isSiteLocalAddress || a.isLoopbackAddress || a.isAnyLocalAddress || a.isLinkLocalAddress || a.isMulticastAddress)
    }
}
