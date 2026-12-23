package com.v2ray.ang.automode.store

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import java.security.MessageDigest

/**
 * The ONE canonical identity of a config, used by every dedupe in the app (imports, group
 * merges, auto-mode pools, golden book, national archive).
 *
 * Two configs that connect to the same place the same way get the same key, whatever their
 * remark, subscription, add time or query-parameter order. A different port, uuid/password,
 * transport, path, host header, sni or security gives a different key.
 */
object ConfigKey {
    private val UUID_RE = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

    private fun s(v: String?): String = v?.trim().orEmpty()

    /** Lowercased host; IPv6 literals always bracketed; a trailing dot dropped. */
    fun normHost(h: String?): String {
        var x = s(h).lowercase().trimEnd('.')
        if (x.startsWith("[") && x.endsWith("]")) x = x.substring(1, x.length - 1)
        return if (x.contains(':')) "[$x]" else x
    }

    private fun normPort(p: String?): String = s(p).toIntOrNull()?.toString() ?: s(p)

    private fun normSecret(v: String?): String {
        val x = s(v)
        return if (UUID_RE.matches(x)) x.lowercase() else x
    }

    private fun low(v: String?, default: String = ""): String = s(v).lowercase().ifEmpty { default }

    /** Raw/custom/group configs carry their own JSON and have no comparable endpoint: never merged. */
    fun dedupable(p: ProfileItem): Boolean =
        p.configType != EConfigType.CUSTOM && p.configType != EConfigType.POLICYGROUP &&
            p.configType != EConfigType.PROXYCHAIN && s(p.server).isNotEmpty()

    /** The readable canonical string (what gets hashed). */
    fun canonical(p: ProfileItem): String = (if (dedupable(p)) "" else "#${p.remarks}#${p.addedTime}#") + listOf(
        p.configType.name.lowercase(),
        normHost(p.server),
        normPort(p.serverPort),
        normSecret(p.password),
        low(p.method),
        low(p.username),
        low(p.network, "tcp"),
        low(p.headerType, "none"),
        s(p.path),
        normHost(p.host),
        normHost(p.sni),
        low(p.security, "none"),
        low(p.flow),
        s(p.serviceName),
        s(p.authority),
        low(p.xhttpMode),
        low(p.mode),
        s(p.publicKey),
        s(p.shortId),
        s(p.obfsPassword),
        s(p.portHopping),
    ).joinToString("|")

    /** Compact stable key (20 hex chars of SHA-256). */
    fun of(p: ProfileItem): String {
        val d = MessageDigest.getInstance("SHA-256").digest(canonical(p).toByteArray(Charsets.UTF_8))
        return d.take(10).joinToString("") { "%02x".format(it) }
    }

    /**
     * Collapses duplicates: for each key keeps the item with the best [history] (higher wins),
     * and among equals the oldest ([added] lower wins; ties keep the first). Output keeps the
     * input order of the survivors.
     */
    fun <T> collapse(
        items: List<T>,
        keyOf: (T) -> String,
        history: (T) -> Double = { 0.0 },
        added: (T) -> Long = { 0L },
    ): List<T> {
        val best = LinkedHashMap<String, T>()
        for (it in items) {
            val k = keyOf(it)
            val cur = best[k]
            if (cur == null || better(it, cur, history, added)) best[k] = it
        }
        val emitted = HashSet<String>()
        return items.filter { x ->
            val k = keyOf(x)
            best[k] === x && emitted.add(k)
        }
    }

    private fun <T> better(a: T, b: T, history: (T) -> Double, added: (T) -> Long): Boolean {
        val ha = history(a)
        val hb = history(b)
        if (ha != hb) return ha > hb
        return added(a) < added(b)
    }
}
