package com.v2ray.ang.automode

import com.tencent.mmkv.MMKV
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.util.LogUtil
import java.security.MessageDigest

/**
 * Zombies: configs that pass a real ping and sometimes a download but open no website
 * (lab round 1: 48 of 64 ping-passers). They are fingerprinted by the SERVER, never by the
 * name, blocked across every subscription, and not scanned again until the block expires.
 */
const val ZOMBIE_TAG = "V2rayV-Zombie"

enum class ZombieReason { TLS_HANDSHAKE_FAILURE, CONN_REFUSED, NOT_TLS, BAD_CERT, TIMEOUT, HTTP_FAIL, FLAKY, DEAD_AFTER_CONNECT, DNS_FAIL }

/** Every static deny rule in one tunable list. A rule returns a label when it rejects. */
object StaticDeny {
    private val CLOUDFLARE_V4 = listOf(
        "173.245.48.0/20", "103.21.244.0/22", "103.22.200.0/22", "103.31.4.0/22", "141.101.64.0/18",
        "108.162.192.0/18", "190.93.240.0/20", "188.114.96.0/20", "197.234.240.0/22", "198.41.128.0/17",
        "162.158.0.0/15", "104.16.0.0/13", "104.24.0.0/14", "172.64.0.0/13", "131.0.72.0/22",
    ).map { parse(it) }

    private val SS_CIPHERS = setOf(
        "aes-128-gcm", "aes-256-gcm", "chacha20-ietf-poly1305", "xchacha20-ietf-poly1305",
        "2022-blake3-aes-128-gcm", "2022-blake3-aes-256-gcm", "2022-blake3-chacha20-poly1305",
    )

    private fun parse(c: String): Pair<Long, Int> {
        val (ip, bits) = c.split("/")
        return ipv4(ip)!! to bits.toInt()
    }

    fun ipv4(h: String?): Long? {
        val m = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$").find(h.orEmpty()) ?: return null
        val o = m.groupValues.drop(1).map { it.toInt() }
        if (o.any { it > 255 }) return null
        return (o[0].toLong() shl 24) or (o[1].toLong() shl 16) or (o[2].toLong() shl 8) or o[3].toLong()
    }

    fun isCloudflare(host: String?): Boolean {
        val ip = ipv4(host) ?: return false
        return CLOUDFLARE_V4.any { (base, bits) ->
            val mask = if (bits == 0) 0L else (0xFFFFFFFFL shl (32 - bits)) and 0xFFFFFFFFL
            (ip and mask) == (base and mask)
        }
    }

    private fun tls(p: ProfileItem) = p.security?.lowercase().let { it == "tls" || it == "reality" || it == "xtls" }

    class Rule(val name: String, val rejects: (ProfileItem) -> Boolean)

    /** Tune here. Order does not matter. */
    val RULES: List<Rule> = listOf(
        // Xray 26 refuses plain vless/trojan (no TLS/REALITY).
        Rule("plain_no_tls") { p ->
            (p.configType == EConfigType.VLESS || p.configType == EConfigType.TROJAN) && !tls(p)
        },
        Rule("bad_ss_cipher") { p ->
            p.configType == EConfigType.SHADOWSOCKS && p.method?.lowercase() !in SS_CIPHERS
        },
        // Lab: 0% works, and the phone failure case (trojan+ws, Cloudflare IPs, ports 443/2096).
        Rule("trojan_noflow_ws_cf") { p ->
            p.configType == EConfigType.TROJAN && p.network?.lowercase() == "ws" &&
                p.flow.isNullOrBlank() && isCloudflare(p.server)
        },
        Rule("tls_ip_or_empty_sni_on_cf") { p ->
            tls(p) && p.security?.lowercase() == "tls" && isCloudflare(p.server) &&
                (p.sni.isNullOrBlank() || ipv4(p.sni) != null)
        },
    )

    fun reason(p: ProfileItem): String? = RULES.firstOrNull { it.rejects(p) }?.name
}

/** Pure, clock-injected state so the sibling rules are unit-testable without Android. */
class ZombieBook(private val now: () -> Long = { System.currentTimeMillis() }) {
    data class Entry(
        val fp: String, val sniPort: String, val secret: String, val net24: String,
        val reason: ZombieReason, var until: Long, var strikes: Int, var tls: Boolean,
    )

    private val byFp = LinkedHashMap<String, Entry>()
    private val blockedSniPort = HashMap<String, Long>()
    private val blockedSecret = HashMap<String, Long>()
    private val blockedNet = HashMap<String, Long>()

    class Keys(val fp: String, val sniPort: String, val secret: String, val net24: String)

    fun keysOf(host: String?, port: String?, sni: String?, secret: String?): Keys {
        val h = host.orEmpty().lowercase()
        val n24 = net24(h)
        val sp = "${sni.orEmpty().lowercase()}:${port.orEmpty()}"
        val sec = if (secret.isNullOrBlank()) "" else sha1(secret)
        val fp = sha1("$h:${port.orEmpty()}|${sni.orEmpty().lowercase()}|$sec|$n24")
        return Keys(fp, sp, sec, n24)
    }

    fun isBlocked(k: Keys): Boolean {
        val t = now()
        if ((byFp[k.fp]?.until ?: 0) > t) return true
        if (k.sniPort.length > 1 && !k.sniPort.startsWith(":") && (blockedSniPort[k.sniPort] ?: 0) > t) return true
        if (k.secret.isNotEmpty() && (blockedSecret[k.secret] ?: 0) > t) return true
        if (k.net24.isNotEmpty() && (blockedNet[k.net24] ?: 0) > t) return true
        return false
    }

    fun mark(k: Keys, reason: ZombieReason) {
        val t = now()
        val old = byFp[k.fp]
        val flaky = reason == ZombieReason.FLAKY
        val strikes = if (old != null && old.until + REPEAT_WINDOW_MS > t && !flaky) old.strikes + 1 else 1
        val ttl = when {
            strikes >= 2 -> TTL_LONG
            flaky -> TTL_FLAKY
            else -> TTL_ZOMBIE
        }
        val tlsFail = reason == ZombieReason.TLS_HANDSHAKE_FAILURE || reason == ZombieReason.NOT_TLS || reason == ZombieReason.BAD_CERT
        val e = Entry(k.fp, k.sniPort, k.secret, k.net24, reason, t + ttl, strikes, tlsFail)
        byFp[k.fp] = e
        if (byFp.size > MAX_ENTRIES) byFp.remove(byFp.keys.first())
        if (tlsFail) {
            if (k.sniPort.length > 1 && !k.sniPort.startsWith(":")) blockedSniPort[k.sniPort] = t + ttl
            if (k.secret.isNotEmpty()) blockedSecret[k.secret] = t + ttl
        }
        // 3+ live zombies in one /24 block the whole /24 for 6 h.
        if (k.net24.isNotEmpty() && byFp.values.count { it.net24 == k.net24 && it.until > t } >= 3) {
            blockedNet[k.net24] = maxOf(blockedNet[k.net24] ?: 0, t + TTL_NET)
        }
    }

    fun entries(): List<Entry> = byFp.values.filter { it.until > now() }.sortedBy { it.until }

    fun restore(fp: String) {
        val e = byFp.remove(fp) ?: return
        if (e.sniPort.length > 1) blockedSniPort.remove(e.sniPort)
        if (e.secret.isNotEmpty()) blockedSecret.remove(e.secret)
        blockedNet.remove(e.net24)
    }

    fun clear() { byFp.clear(); blockedSniPort.clear(); blockedSecret.clear(); blockedNet.clear() }

    /** Removes expired entries and their sibling blocks. Returns how many went. */
    fun purgeExpired(): Int {
        val t = now()
        val before = byFp.size
        byFp.values.removeAll { it.until <= t }
        blockedSniPort.values.removeAll { it <= t }
        blockedSecret.values.removeAll { it <= t }
        blockedNet.values.removeAll { it <= t }
        return before - byFp.size
    }

    fun count(): Int = byFp.values.count { it.until > now() }
    fun countByReason(): Map<ZombieReason, Int> =
        byFp.values.filter { it.until > now() }.groupingBy { it.reason }.eachCount()

    fun serialize(): String = byFp.values.joinToString("\n") {
        listOf(it.fp, it.sniPort, it.secret, it.net24, it.reason.name, it.until, it.strikes, it.tls).joinToString("\t")
    }

    fun load(s: String) {
        byFp.clear(); blockedSniPort.clear(); blockedSecret.clear(); blockedNet.clear()
        for (line in s.lineSequence()) {
            val f = line.split("\t")
            if (f.size < 8) continue
            val reason = runCatching { ZombieReason.valueOf(f[4]) }.getOrNull() ?: continue
            val e = Entry(f[0], f[1], f[2], f[3], reason, f[5].toLongOrNull() ?: continue, f[6].toIntOrNull() ?: 1, f[7].toBoolean())
            if (e.until <= now()) continue
            byFp[e.fp] = e
            if (e.tls) {
                if (e.sniPort.length > 1 && !e.sniPort.startsWith(":")) blockedSniPort[e.sniPort] = e.until
                if (e.secret.isNotEmpty()) blockedSecret[e.secret] = e.until
            }
            if (e.net24.isNotEmpty() && byFp.values.count { it.net24 == e.net24 } >= 3) blockedNet[e.net24] = e.until.coerceAtMost(now() + TTL_NET)
        }
    }

    companion object {
        const val H = 3_600_000L
        const val TTL_ZOMBIE = 48 * H
        const val TTL_FLAKY = 12 * H
        const val TTL_LONG = 7 * 24 * H
        const val TTL_NET = 6 * H
        const val REPEAT_WINDOW_MS = 14 * 24 * H
        const val MAX_ENTRIES = 4000
        private val NET24_RE = Regex("^(\\d{1,3}\\.\\d{1,3}\\.\\d{1,3})\\.\\d{1,3}$")

        fun sha1(s: String): String =
            MessageDigest.getInstance("SHA-1").digest(s.toByteArray()).let { d ->
                val hex = "0123456789abcdef"
                val sb = StringBuilder(d.size * 2)
                for (x in d) { val v = x.toInt() and 0xff; sb.append(hex[v ushr 4]).append(hex[v and 15]) }
                sb.toString()
            }

        fun net24(host: String?): String {
            val m = NET24_RE.find(host.orEmpty())
            return m?.groupValues?.get(1) ?: ""
        }

        /** Best-effort reason from the probe instance's Xray log text. */
        fun reasonFromLog(log: String?): ZombieReason? {
            val l = log?.lowercase() ?: return null
            return when {
                "first record does not look like a tls handshake" in l -> ZombieReason.NOT_TLS
                "x509" in l || "certificate" in l -> ZombieReason.BAD_CERT
                "tls: handshake failure" in l || "handshake failure" in l -> ZombieReason.TLS_HANDSHAKE_FAILURE
                "i/o timeout" in l || "timeout" in l -> ZombieReason.TIMEOUT
                else -> null
            }
        }
    }
}

object ZombieGuard {
    private val storage by lazy { MMKV.mmkvWithID("AUTO_MODE_ZOMBIE", MMKV.MULTI_PROCESS_MODE) }
    private val book = ZombieBook()
    private var loaded = false

    @Synchronized
    private fun ensure() {
        if (loaded) return
        loaded = true
        runCatching { storage.decodeString("B")?.let { book.load(it) } }
    }

    private fun secretOf(p: ProfileItem): String? = p.password

    fun keys(p: ProfileItem): ZombieBook.Keys {
        val sni = p.sni?.takeIf { it.isNotBlank() } ?: p.host
        return book.keysOf(p.server, p.serverPort, sni, secretOf(p))
    }

    fun fingerprint(p: ProfileItem): String = keys(p).fp

    @Synchronized
    fun isBlocked(p: ProfileItem): Boolean { ensure(); return book.isBlocked(keys(p)) }

    @Synchronized
    fun markZombie(p: ProfileItem, reason: ZombieReason) {
        ensure()
        book.purgeExpired()
        book.mark(keys(p), reason)
        runCatching { storage.encode("B", book.serialize()) }
        LogUtil.i(ZOMBIE_TAG, "zombie ${reason.name} ${p.server}:${p.serverPort} total=${book.count()}")
    }

    data class TrashItem(val fp: String, val label: String, val reason: ZombieReason, val msLeft: Long)

    @Synchronized
    fun trash(): List<TrashItem> {
        ensure()
        val t = System.currentTimeMillis()
        return book.entries().map { TrashItem(it.fp, "${it.net24}", it.reason, it.until - t) }
    }

    @Synchronized
    fun restore(fp: String) {
        ensure(); book.restore(fp)
        runCatching { storage.encode("B", book.serialize()) }
    }

    @Synchronized
    fun emptyTrash() {
        ensure(); book.clear()
        runCatching { storage.encode("B", book.serialize()) }
    }

    fun trashSummary(): String {
        ensure()
        return book.entries().groupingBy { it.reason }.eachCount().entries
            .joinToString("\n") { "${it.key}: ${it.value}" }.ifEmpty { "Trash is empty" }
    }

    /** Drops static-deny and blocklisted configs before any probe, across all subs. */
    fun <T> prefilter(items: List<T>, profileOf: (T) -> ProfileItem): List<T> {
        ensure()
        var stat = 0
        var blocked = 0
        val kept = items.filter {
            val p = profileOf(it)
            when {
                StaticDeny.reason(p) != null -> { stat++; false }
                book.isBlocked(keys(p)) -> { blocked++; false }
                else -> true
            }
        }
        LogUtil.i(ZOMBIE_TAG, "prefilter: ${items.size} in, static=$stat blocked=$blocked kept=${kept.size}; blocklist=${book.count()} ${book.countByReason()}")
        return kept
    }
}
