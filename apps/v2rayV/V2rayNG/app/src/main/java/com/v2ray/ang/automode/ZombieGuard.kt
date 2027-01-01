package com.v2ray.ang.automode

import com.tencent.mmkv.MMKV
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.store.BookBackend
import com.v2ray.ang.automode.store.MmkvBook
import com.v2ray.ang.handler.MmkvManager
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

enum class ZombieReason { TLS_HANDSHAKE_FAILURE, CONN_REFUSED, NOT_TLS, BAD_CERT, TIMEOUT, HTTP_FAIL, FLAKY, DEAD_AFTER_CONNECT, DNS_FAIL, WHITELIST }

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

/**
 * Pure, clock-injected state so the sibling rules are unit-testable without Android.
 *
 * v3 (P2) policy, [v3] = true:
 *  - TIMEOUT / TLS failures are scoped to the network they happened on and escalate 2 h, 12 h, 48 h.
 *  - A SLOW config (FLAKY) is only demoted on the first sample; the second sample inside
 *    [SLOW_WINDOW_MS] trashes it for 12 h.
 *  - A uuid/password is blocked only when [UUID_MIN_HOSTS] distinct hosts with it failed (TLS).
 * [v3] = false keeps the old global behaviour.
 */
class ZombieBook(private val v3: Boolean = true, private val now: () -> Long = { System.currentTimeMillis() }) {
    data class Entry(
        val fp: String, val sniPort: String, val secret: String, val net24: String,
        val reason: ZombieReason, var until: Long, var strikes: Int, var tls: Boolean,
        val scope: String = "", val slow: Boolean = false, val host: String = "",
    )

    private val byFp = LinkedHashMap<String, Entry>()
    private val blockedSniPort = HashMap<String, Long>()
    private val blockedSecret = HashMap<String, Long>()
    private val blockedNet = HashMap<String, Long>()
    /** WHITELIST siblings: same IPv4:port, and the same /24 on that port. */
    private val blockedHostPort = HashMap<String, Long>()

    class Keys(val fp: String, val sniPort: String, val secret: String, val net24: String, val host: String = "")

    fun keysOf(host: String?, port: String?, sni: String?, secret: String?): Keys {
        val h = host.orEmpty().lowercase()
        val n24 = net24(h)
        val sp = "${sni.orEmpty().lowercase()}:${port.orEmpty()}"
        val sec = if (secret.isNullOrBlank()) "" else sha1(secret)
        val fp = sha1("$h:${port.orEmpty()}|${sni.orEmpty().lowercase()}|$sec|$n24")
        return Keys(fp, sp, sec, n24, h)
    }

    private fun keyOf(fp: String, scope: String) = if (scope.isEmpty()) fp else "$fp@$scope"
    private fun scopes(net: String) = if (net.isEmpty()) listOf("") else listOf("", net)
    private fun sniOk(sniPort: String) = sniPort.length > 1 && !sniPort.startsWith(":")

    /** [net] = current network key; "" when unknown. */
    fun isBlocked(k: Keys, net: String = ""): Boolean {
        val t = now()
        for (s in scopes(net)) {
            val e = byFp[keyOf(k.fp, s)]
            if (e != null && !e.slow && e.until > t) return true
            if (sniOk(k.sniPort) && (blockedSniPort["$s|${k.sniPort}"] ?: 0) > t) return true
            if (k.secret.isNotEmpty() && (blockedSecret["$s|${k.secret}"] ?: 0) > t) return true
            if (k.net24.isNotEmpty() && (blockedNet["$s|${k.net24}"] ?: 0) > t) return true
            if (blockedHostPort.isNotEmpty() && k.host.isNotEmpty()) {
                val port = k.sniPort.substringAfterLast(':')
                if ((blockedHostPort["$s|${k.host}:$port"] ?: 0) > t) return true
                if (k.net24.isNotEmpty() && (blockedHostPort["$s|n:${k.net24}:$port"] ?: 0) > t) return true
            }
        }
        return false
    }

    /**
     * Strikes of [k] when timeouts on this network are all that speaks against it, else 0. On a line that drops one
     * connection in four a timeout is weak evidence: such a server is tried last, not left out.
     */
    fun timeouts(k: Keys, net: String = ""): Int {
        val t = now()
        val e = scopes(net).mapNotNull { byFp[keyOf(k.fp, it)] }.filter { !it.slow && it.until > t }
        if (e.isEmpty() || e.any { it.reason != ZombieReason.TIMEOUT }) return 0
        if (isBlocked(Keys("", k.sniPort, k.secret, k.net24, k.host), net)) return 0
        return e.maxOf { it.strikes }
    }

    /** True while one slow sample is on record: rank it last, do not trash it yet. */
    fun isDemoted(k: Keys): Boolean {
        val e = byFp[k.fp] ?: return false
        return e.slow && e.until > now()
    }

    fun mark(k: Keys, reason: ZombieReason, net: String = "") {
        val t = now()
        val flaky = reason == ZombieReason.FLAKY
        val laddered = v3 && netScoped(reason)
        val scope = if (laddered) net else ""
        val key = keyOf(k.fp, scope)
        val old = byFp[key]
        if (v3 && flaky) {
            if (old != null && !old.slow && old.until > t) return // already trashed
            val second = old != null && old.slow && old.until > t
            byFp[key] = Entry(
                k.fp, k.sniPort, k.secret, k.net24, reason,
                t + if (second) TTL_FLAKY else SLOW_WINDOW_MS, if (second) 2 else 1, false, "", !second, k.host,
            )
            trim()
            rebuild()
            return
        }
        val strikes = if (old != null && !old.slow && old.until + REPEAT_WINDOW_MS > t && !flaky) old.strikes + 1 else 1
        val ttl = when {
            reason == ZombieReason.WHITELIST -> if (strikes >= 2) TTL_LONG else TTL_FLAKY // one look at a lossy line
            laddered -> NET_STEPS[minOf(strikes, NET_STEPS.size) - 1]
            strikes >= 2 -> TTL_LONG
            flaky -> TTL_FLAKY
            else -> TTL_ZOMBIE
        }
        val tlsFail = reason == ZombieReason.TLS_HANDSHAKE_FAILURE || reason == ZombieReason.NOT_TLS || reason == ZombieReason.BAD_CERT
        byFp[key] = Entry(k.fp, k.sniPort, k.secret, k.net24, reason, t + ttl, strikes, tlsFail, scope, false, k.host)
        trim()
        rebuild()
    }

    private fun trim() {
        if (byFp.size > MAX_ENTRIES) byFp.remove(byFp.keys.first())
    }

    /** Recomputes the sibling blocks (sni:port, uuid, /24) from the entries. Deterministic. */
    private fun rebuild() {
        blockedSniPort.clear(); blockedSecret.clear(); blockedNet.clear(); blockedHostPort.clear()
        val t = now()
        val live = byFp.values.filter { it.until > t && !it.slow }
        val minHosts = if (v3) UUID_MIN_HOSTS else 1
        for (e in live) if (e.tls && sniOk(e.sniPort)) {
            val key = "${e.scope}|${e.sniPort}"
            blockedSniPort[key] = maxOf(blockedSniPort[key] ?: 0, e.until)
        }
        live.filter { it.tls && it.secret.isNotEmpty() }.groupBy { it.scope to it.secret }.forEach { (g, es) ->
            if (es.map { it.host.ifEmpty { it.fp } }.toSet().size >= minHosts) blockedSecret["${g.first}|${g.second}"] = es.maxOf { it.until }
        }
        // A whitelist-only server (check URLs pass, real sites reset) is an operator policy, not a
        // network accident: its other copies on the same IP:port (other subs, other sni/uuid) and its
        // /24 neighbours on that port are the same box or the same operator. IPv4 outside Cloudflare only.
        for (e in live) if (e.reason == ZombieReason.WHITELIST && StaticDeny.ipv4(e.host) != null && !StaticDeny.isCloudflare(e.host)) {
            val port = e.sniPort.substringAfterLast(':')
            val hk = "${e.scope}|${e.host}:$port"
            blockedHostPort[hk] = maxOf(blockedHostPort[hk] ?: 0, e.until)
            if (e.net24.isNotEmpty()) {
                val nk = "${e.scope}|n:${e.net24}:$port"
                blockedHostPort[nk] = maxOf(blockedHostPort[nk] ?: 0, minOf(e.until, t + TTL_ZOMBIE))
            }
        }
        // 3+ live zombies in one /24 block the whole /24 for 6 h; a first timeout is no proof.
        live.filter { it.net24.isNotEmpty() && !(it.reason == ZombieReason.TIMEOUT && it.strikes < 2) && !StaticDeny.isCloudflare(it.host) }.groupBy { it.scope to it.net24 }.forEach { (g, es) ->
            if (es.map { it.fp }.toSet().size >= 3) blockedNet["${g.first}|${g.second}"] = minOf(es.maxOf { it.until }, t + TTL_NET)
        }
    }

    fun entries(): List<Entry> = byFp.values.filter { it.until > now() && !it.slow }.sortedBy { it.until }

    fun restore(fp: String) {
        if (!byFp.values.removeAll { it.fp == fp }) return
        rebuild()
    }

    fun clear() { byFp.clear(); blockedSniPort.clear(); blockedSecret.clear(); blockedNet.clear(); blockedHostPort.clear() }

    /** Removes expired entries and their sibling blocks. Returns how many went. */
    fun purgeExpired(): Int {
        val t = now()
        val before = byFp.size
        byFp.values.removeAll { it.until <= t }
        rebuild()
        return before - byFp.size
    }

    /** Keeps the better entry per key (non-slow, later expiry, more strikes). Commutative. */
    fun mergeFrom(o: ZombieBook) {
        for ((key, e) in o.byFp) {
            val m = byFp[key]
            if (m == null || RANK.compare(e, m) > 0) byFp[key] = e
        }
        rebuild()
    }

    /**
     * Replaces the entries that came from the published blocklist (WHITELIST, strikes 0) with
     * [list]. Host entries block that IP:port only (net24 left empty so no /24 spill-over);
     * net entries are carried as `<a.b.c>.0` with the /24 set, which [rebuild] turns into the
     * `n:` sibling key. Local marks are untouched. Capped so the book is not flooded.
     */
    fun applyRemote(list: RemoteBlocklist.Parsed) {
        byFp.values.removeAll { it.reason == ZombieReason.WHITELIST && it.strikes == 0 }
        val t = now()
        var n = 0
        for (it in list.hosts) {
            if (it.untilMs <= t || n >= REMOTE_MAX) continue
            val host = it.key.substringBeforeLast(':'); val port = it.key.substringAfterLast(':')
            val fp = sha1("remote|${it.key}")
            byFp[fp] = Entry(fp, ":$port", "", "", ZombieReason.WHITELIST, it.untilMs, 0, false, "", false, host)
            n++
        }
        for (it in list.nets) {
            if (it.untilMs <= t || n >= REMOTE_MAX) continue
            val net = it.key.substringBeforeLast(':'); val port = it.key.substringAfterLast(':')
            val fp = sha1("remote|net|${it.key}")
            byFp[fp] = Entry(fp, ":$port", "", net, ZombieReason.WHITELIST, it.untilMs, 0, false, "", false, "$net.0")
            n++
        }
        rebuild()
    }

    fun count(): Int = entries().size
    fun countByReason(): Map<ZombieReason, Int> = entries().groupingBy { it.reason }.eachCount()

    fun serialize(): String = byFp.values.joinToString("\n") {
        listOf(it.fp, it.sniPort, it.secret, it.net24, it.reason.name, it.until, it.strikes, it.tls, it.scope, it.slow, it.host).joinToString("\t")
    }

    fun load(s: String) {
        byFp.clear()
        for (line in s.lineSequence()) {
            val f = line.split("\t")
            if (f.size < 8) continue
            val reason = runCatching { ZombieReason.valueOf(f[4]) }.getOrNull() ?: continue
            val scope = f.getOrNull(8).orEmpty()
            val e = Entry(
                f[0], f[1], f[2], f[3], reason, f[5].toLongOrNull() ?: continue, f[6].toIntOrNull() ?: 1, f[7].toBoolean(),
                scope, f.getOrNull(9).toBoolean(), f.getOrNull(10).orEmpty(),
            )
            if (e.until <= now()) continue
            byFp[keyOf(e.fp, e.scope)] = e
        }
        rebuild()
    }

    companion object {
        const val H = 3_600_000L
        const val TTL_ZOMBIE = 48 * H
        const val TTL_FLAKY = 12 * H
        const val TTL_LONG = 7 * 24 * H
        const val TTL_NET = 6 * H
        const val SLOW_WINDOW_MS = 24 * H
        const val UUID_MIN_HOSTS = 3
        val NET_STEPS = longArrayOf(2 * H, 12 * H, 48 * H)
        const val REPEAT_WINDOW_MS = 14 * 24 * H
        const val MAX_ENTRIES = 4000
        const val REMOTE_MAX = 1500
        private val NET24_RE = Regex("^(\\d{1,3}\\.\\d{1,3}\\.\\d{1,3})\\.\\d{1,3}$")
        private val RANK = compareBy<Entry>({ !it.slow }, { it.until }, { it.strikes }, { it.reason.ordinal }, { it.tls })

        fun netScoped(r: ZombieReason) =
            r == ZombieReason.TIMEOUT || r == ZombieReason.TLS_HANDSHAKE_FAILURE || r == ZombieReason.NOT_TLS || r == ZombieReason.BAD_CERT

        fun merge(a: ZombieBook, b: ZombieBook, now: () -> Long = { System.currentTimeMillis() }, v3: Boolean = true): ZombieBook =
            ZombieBook(v3, now).also { it.mergeFrom(a); it.mergeFrom(b) }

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
    private val mm by lazy { MMKV.mmkvWithID("AUTO_MODE_ZOMBIE", MMKV.MULTI_PROCESS_MODE) }

    /** Every write is a locked read-merge-write on the shared MMKV file, so no process clobbers another. */
    private val store by lazy {
        MmkvBook(object : BookBackend {
            override fun lock() = mm.lock()
            override fun unlock() = mm.unlock()
            override fun get(): String? = mm.decodeString("B")
            override fun put(s: String) { mm.encode("B", s) }
        })
    }
    private val keyer = ZombieBook()

    @Volatile private var parsed: Triple<String, Boolean, ZombieBook>? = null

    private fun v3(): Boolean = runCatching { MmkvManager.decodeSettingsBool(AppConfig.PREF_AUTO_V3_BOOK, true) }.getOrDefault(true)

    private fun net(): String = runCatching { AutoModeHistory.networkKey }.getOrDefault("").let { if (it == "unknown") "" else it }

    /** Read-only view, at most 5 s stale. Never mutate it: writers go through [store].update. */
    private fun view(): ZombieBook {
        val raw = store.read()
        val v = v3()
        parsed?.let { if (it.first == raw && it.second == v) return it.third }
        val b = ZombieBook(v3 = v).also { it.load(raw) }
        parsed = Triple(raw, v, b)
        return b
    }

    private fun write(f: (ZombieBook) -> Unit) {
        val v = v3()
        store.update { raw -> ZombieBook(v3 = v).also { it.load(raw); f(it) }.serialize() }
    }

    private fun secretOf(p: ProfileItem): String? = p.password

    fun keys(p: ProfileItem): ZombieBook.Keys {
        val sni = p.sni?.takeIf { it.isNotBlank() } ?: p.host
        return keyer.keysOf(p.server, p.serverPort, sni, secretOf(p))
    }

    fun fingerprint(p: ProfileItem): String = keys(p).fp

    fun isBlocked(p: ProfileItem): Boolean = view().isBlocked(keys(p), net())

    /** Blocked for more than timeouts on this network. */
    fun isBad(p: ProfileItem): Boolean = keys(p).let { k -> net().let { n -> view().isBlocked(k, n) && view().timeouts(k, n) == 0 } }

    /** [p] works: what was held against it is void. */
    fun forgive(p: ProfileItem) { if (isBlocked(p)) restore(fingerprint(p)) }

    /** One slow sample on record: sort it after the clean candidates. */
    fun isDemoted(p: ProfileItem): Boolean = view().isDemoted(keys(p))

    fun markZombie(p: ProfileItem, reason: ZombieReason) {
        val k = keys(p)
        val n = net()
        write { it.purgeExpired(); it.mark(k, reason, n) }
        if (reason == ZombieReason.DEAD_AFTER_CONNECT || reason == ZombieReason.FLAKY || reason == ZombieReason.WHITELIST) {
            com.v2ray.ang.automode.golden.GoldenBook.noteZombie(p)
        }
        LogUtil.i(ZOMBIE_TAG, "zombie ${reason.name} ${p.server}:${p.serverPort} net=$n total=${view().count()}")
    }

    data class TrashItem(val fp: String, val label: String, val reason: ZombieReason, val msLeft: Long)

    fun trash(): List<TrashItem> {
        val t = System.currentTimeMillis()
        return view().entries().map { TrashItem(it.fp, it.net24, it.reason, it.until - t) }
    }

    fun restore(fp: String) = write { it.restore(fp) }

    /** Feeds the published blocklist in as WHITELIST marks, replacing the previous remote ones. */
    fun applyRemoteBlocklist(list: RemoteBlocklist.Parsed) = write { it.purgeExpired(); it.applyRemote(list) }

    fun emptyTrash() = write { it.clear() }

    fun trashSummary(): String =
        view().entries().groupingBy { it.reason }.eachCount().entries
            .joinToString("\n") { "${it.key}: ${it.value}" }.ifEmpty { "Trash is empty" }

    /** Drops static-deny and blocklisted configs before any probe, across all subs; timed-out ones go last.
     *  With [keepAll] blocked ones stay too, at the very end: the list was opened from Iran hours ago, our own look may be older. */
    fun <T> prefilter(items: List<T>, keepAll: Boolean = false, profileOf: (T) -> ProfileItem): List<T> {
        val book = view()
        val n = net()
        var stat = 0
        var blocked = 0
        val late = ArrayList<Pair<Int, T>>()
        val kept = items.filter {
            val p = profileOf(it)
            when {
                StaticDeny.reason(p) != null -> { stat++; false }
                book.isBlocked(keys(p), n) -> {
                    val timeouts = book.timeouts(keys(p), n)
                    if (timeouts > 0) late.add(timeouts to it) else if (keepAll) late.add(Int.MAX_VALUE to it) else blocked++
                    false
                }
                else -> true
            }
        } + late.sortedBy { it.first }.map { it.second }
        LogUtil.i(ZOMBIE_TAG, "prefilter: ${items.size} in, static=$stat blocked=$blocked late=${late.size} kept=${kept.size}; blocklist=${book.count()} ${book.countByReason()}")
        return kept
    }
}
