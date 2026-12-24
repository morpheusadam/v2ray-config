package com.v2ray.ang.automode.ai

import com.v2ray.ang.dto.entities.ProfileItem

/**
 * Builds the opt-in weekly "stable data" payload. Allow-list only: a config contributes its
 * protocol, transport, security, flow, host:port and sub URL. Nothing else is ever copied, so
 * uuid, password, id, keys, shortId, SNI and path cannot leak by construction.
 */
object ShareData {
    /** Already-redacted view of a config: nothing but these fields can ever be serialised. */
    data class Entry(
        val proto: String, val net: String?, val sec: String?, val flow: String?,
        val host: String?, val port: String?, val subUrl: String, val stability: Double,
    )

    fun entryOf(p: ProfileItem, subUrl: String, stability: Double) =
        Entry(p.configType.name, p.network, p.security, p.flow, p.server, p.serverPort, subUrl, stability)

    fun esc(s: String?): String {
        val sb = StringBuilder("\"")
        for (c in s.orEmpty()) when {
            c == '"' -> sb.append("\\\"")
            c == '\\' -> sb.append("\\\\")
            c < ' ' -> sb.append(' ')
            else -> sb.append(c)
        }
        return sb.append('"').toString()
    }

    fun redactedConfig(e: Entry): String {
        return "{\"proto\":${esc(e.proto)},\"net\":${esc(e.net)},\"sec\":${esc(e.sec)}," +
            "\"flow\":${esc(e.flow)},\"host\":${esc(e.host)},\"port\":${esc(e.port)}," +
            "\"sub\":${esc(e.subUrl)},\"stability\":${"%.3f".format(java.util.Locale.US, e.stability)}}"
    }

    fun build(
        appVersion: String, coreVersion: String, networkType: String, mncName: String,
        lineKBps: Long, weights: DoubleArray,
        subStats: Map<String, Double>, bucketStats: Map<String, Double>, top: List<Entry>,
        keyStats: Map<String, Pair<Int, Int>> = emptyMap(),
    ): String {
        fun map(m: Map<String, Double>) = m.entries.joinToString(",", "{", "}") { "${esc(it.key)}:${"%.3f".format(java.util.Locale.US, it.value)}" }
        return "{\"v\":1,\"app\":${esc(appVersion)},\"core\":${esc(coreVersion)}," +
            "\"network\":${esc(networkType)},\"operator\":${esc(mncName)},\"lineKBps\":$lineKBps," +
            "\"weights\":[${weights.joinToString(",") { "%.4f".format(java.util.Locale.US, it) }}]," +
            "\"subStability\":${map(subStats)},\"bucketStability\":${map(bucketStats)}," +
            "\"top\":[${top.take(20).joinToString(",") { redactedConfig(it) }}]," +
            "\"keys\":${keysJson(keyStats)}}"
    }

    /**
     * Per config-key outcome counts: `{"<host:port>":{"ok":n,"fail":n}}`. The key is the same
     * lower-case host:port RemoteFeed uses; counts are plain integers. No IP of the user, no uuid.
     */
    fun keysJson(m: Map<String, Pair<Int, Int>>): String =
        m.entries.filter { it.value.first + it.value.second > 0 }
            .sortedByDescending { it.value.first + it.value.second }.take(MAX_KEYS)
            .joinToString(",", "{", "}") { "${esc(it.key)}:{\"ok\":${it.value.first.coerceAtLeast(0)},\"fail\":${it.value.second.coerceAtLeast(0)}}" }

    const val MAX_KEYS = 100
}

/** Small persistent list of configs that survived a check, already redacted (no credentials stored). */
object StableRoster {
    private val mm by lazy { com.tencent.mmkv.MMKV.mmkvWithID("AUTO_MODE_ROSTER", com.tencent.mmkv.MMKV.MULTI_PROCESS_MODE) }
    private const val SEP = "\u0001"

    fun add(fp: String, e: ShareData.Entry) {
        mm.encode(fp, listOf(e.proto, e.net, e.sec, e.flow, e.host, e.port, e.subUrl).joinToString(SEP) { it.orEmpty() })
        val keys = mm.allKeys() ?: return
        if (keys.size > 200) keys.take(keys.size - 200).forEach { mm.removeValueForKey(it) }
    }

    fun top(n: Int, stability: (String) -> Double): List<ShareData.Entry> =
        (mm.allKeys() ?: emptyArray()).mapNotNull { fp ->
            val p = mm.decodeString(fp)?.split(SEP) ?: return@mapNotNull null
            if (p.size < 7) null else ShareData.Entry(p[0], p[1], p[2], p[3], p[4], p[5], p[6], stability(fp))
        }.sortedByDescending { it.stability }.take(n)

    fun clear() { mm.clearAll() }
}

/** Per config-key (host:port, as RemoteFeed.keyOf) success / failure counters for the opt-in share. */
object KeyOutcomes {
    private val mm by lazy { com.tencent.mmkv.MMKV.mmkvWithID("AUTO_MODE_KEYSTATS", com.tencent.mmkv.MMKV.MULTI_PROCESS_MODE) }
    private const val MAX = 200

    /** The keys to drop so at most [max] remain: the ones with the OLDEST stored timestamp (MMKV key order is not age order). */
    fun evictable(stamps: Map<String, Long>, max: Int): List<String> =
        if (stamps.size <= max) emptyList() else stamps.entries.sortedBy { it.value }.take(stamps.size - max).map { it.key }

    private fun bump(p: ProfileItem, okInc: Int, failInc: Int) { try {
        val k = com.v2ray.ang.automode.RemoteFeed.keyOf(p)
        val cur = mm.decodeString(k)?.split(",")
        val ok = (cur?.getOrNull(0)?.toIntOrNull() ?: 0) + okInc
        val fail = (cur?.getOrNull(1)?.toIntOrNull() ?: 0) + failInc
        mm.encode(k, "$ok,$fail,${System.currentTimeMillis()}")
        val keys = mm.allKeys()
        if (keys != null && keys.size > MAX) {
            val stamps = keys.associateWith { key -> mm.decodeString(key)?.split(",")?.getOrNull(2)?.toLongOrNull() ?: 0L }
            evictable(stamps, MAX).forEach { mm.removeValueForKey(it) }
        }
    } catch (_: Throwable) {} }

    fun ok(p: ProfileItem) = bump(p, 1, 0)
    fun fail(p: ProfileItem) = bump(p, 0, 1)

    fun snapshot(): Map<String, Pair<Int, Int>> = try {
        (mm.allKeys() ?: emptyArray()).mapNotNull { k ->
            val c = mm.decodeString(k)?.split(",") ?: return@mapNotNull null
            k to ((c.getOrNull(0)?.toIntOrNull() ?: 0) to (c.getOrNull(1)?.toIntOrNull() ?: 0))
        }.toMap()
    } catch (_: Throwable) { emptyMap() }

    fun clear() { try { mm.clearAll() } catch (_: Throwable) {} }
}
