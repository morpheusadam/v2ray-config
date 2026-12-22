package com.v2ray.ang.automode

import com.tencent.mmkv.MMKV
import com.v2ray.ang.util.JsonUtil
import java.text.Normalizer
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Reads a config's display name as evidence. Names generated in bulk collapse to a few
 * templates ("W #", "@H"); a hand-written or rare name is more likely to belong to a
 * server somebody still looks after. All of it is a learned feature, not a rule.
 */
object NameScore {
    val BLANK = setOf("", "W", "#", "W #", "URL", "@H")
    private val GENERIC = setOf("W", "#", "@H", "URL", "IP", "DOM", "HEX", "CJK")

    private val WORDS = setOf(
        "vless", "vmess", "trojan", "ss", "shadowsocks", "hysteria", "hysteria2", "hy2", "tuic",
        "reality", "tcp", "ws", "grpc", "udp", "tls", "xtls", "vision", "free", "server", "proxy", "config",
        "us", "usa", "uk", "de", "germany", "fr", "france", "nl", "netherlands", "ca", "canada", "sg",
        "singapore", "jp", "japan", "ir", "iran", "tr", "turkey", "ru", "russia", "fi", "finland",
        "se", "sweden", "hk", "kr", "in", "ae", "pl", "cn", "unitedstates", "kingdom",
    )

    private val reUrl = Regex("https?://\\S+")
    private val reHandle = Regex("@[A-Za-z0-9_]+")
    private val reIp = Regex("\\b\\d{1,3}(\\.\\d{1,3}){3}\\b")
    private val reDom = Regex("\\b[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+\\b")
    private val reHex = Regex("\\b[0-9a-fA-F]{6,}\\b")
    private val reDigits = Regex("\\d+")
    private val reSplit = Regex("[\\s\\-_|:,./\\\\()\\[\\]{}]+")

    private fun isEmojiCp(cp: Int): Boolean =
        cp in 0x1F1E6..0x1F1FF || cp in 0x1F300..0x1FAFF || cp in 0x2600..0x27BF ||
            cp == 0xFE0F || cp == 0x200D || cp in 0x2190..0x21FF || cp in 0x2B00..0x2BFF

    private fun isCjk(cp: Int): Boolean =
        cp in 0x4E00..0x9FFF || cp in 0x3040..0x30FF || cp in 0xAC00..0xD7AF

    fun hasPersian(name: String?): Boolean {
        if (name == null) return false
        // letters only: a bare @handle in Latin does not count
        return name.any { it.code in 0x0600..0x06FF && it.isLetter() }
    }

    fun template(name: String?): String {
        if (name.isNullOrBlank()) return ""
        var s = Normalizer.normalize(name, Normalizer.Form.NFKC)
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val cp = s.codePointAt(i)
            i += Character.charCount(cp)
            if (isEmojiCp(cp)) { sb.append(' '); continue }
            if (isCjk(cp)) {
                if (!sb.endsWith(" CJK ")) sb.append(" CJK ")
                continue
            }
            sb.appendCodePoint(cp)
        }
        s = sb.toString()
        s = reUrl.replace(s, " URL ")
        s = reHandle.replace(s, " @H ")
        s = reIp.replace(s, " IP ")
        s = reDom.replace(s, " DOM ")
        s = reHex.replace(s, " HEX ")
        s = reDigits.replace(s, " # ")
        val out = ArrayList<String>()
        for (t in s.split(reSplit)) {
            if (t.isEmpty()) continue
            val tok = if (t.lowercase() in WORDS) "W" else t
            if (out.isNotEmpty() && out.last() == tok && (tok == "W" || tok == "#" || tok == "@H")) continue
            out.add(tok)
        }
        return out.joinToString(" ")
    }

    fun hash64(s: String): Long {
        var h = -3750763034362895579L
        for (c in s) { h = h xor c.code.toLong(); h *= 1099511628211L }
        return h
    }

    fun onlyGeneric(template: String): Boolean = template.split(' ').all { it in GENERIC }

    /** Pure formula so it can be unit tested without a pool. */
    fun d(template: String, n: Int, subsHolding: Int, nearestJaccard: Double): Double {
        if (template in BLANK) return 0.0
        val rarity = (1.0 - ln(1.0 + n) / ln(1001.0)).coerceIn(0.0, 1.0)
        val spread = 1.0 - min(1.0, (maxOf(subsHolding, 1) - 1) / 9.0)
        val novelty = 1.0 - nearestJaccard.coerceIn(0.0, 1.0)
        var v = 0.45 * rarity + 0.30 * spread + 0.25 * novelty
        if (template.length < 4 || onlyGeneric(template)) v *= 0.4
        return v
    }
}

/** Learned usefulness of one template. */
data class TemplateStats(var alpha: Double = 1.0, var beta: Double = 1.0, var lastMillis: Long = 0)

/**
 * Template frequencies for the current run plus learned per-template outcomes.
 */
class NamePool {
    private val counts = HashMap<String, Int>()
    private val subsOf = HashMap<String, MutableSet<String>>()
    private val perSub = HashMap<String, Pair<MutableSet<String>, IntArray>>()
    private var sigCache = HashMap<String, IntArray>()

    fun add(subKey: String, name: String?) {
        val t = NameScore.template(name)
        counts[t] = (counts[t] ?: 0) + 1
        subsOf.getOrPut(t) { HashSet() }.add(subKey)
        val e = perSub.getOrPut(subKey) { Pair(HashSet(), IntArray(2)) }
        e.first.add(t)
        e.second[0]++
        if (NameScore.hasPersian(name)) e.second[1]++
    }

    fun count(t: String) = counts[t] ?: 0

    /** Distinct templates over configs in a sub, 0..1. */
    fun subDiversity(subKey: String): Double {
        val e = perSub[subKey] ?: return 0.0
        return if (e.second[0] == 0) 0.0 else e.first.size.toDouble() / e.second[0]
    }

    fun subPersianShare(subKey: String): Double {
        val e = perSub[subKey] ?: return 0.0
        return if (e.second[0] == 0) 0.0 else e.second[1].toDouble() / e.second[0]
    }

    fun nameD(name: String?): Double {
        val t = NameScore.template(name)
        if (t in NameScore.BLANK) return 0.0
        return NameScore.d(t, count(t), subsOf[t]?.size ?: 1, nearestJaccard(t))
    }

    private fun sig(t: String): IntArray = sigCache.getOrPut(t) { minHash(t) }

    private fun nearestJaccard(t: String): Double {
        val me = sig(t)
        var best = 0.0
        for ((other, n) in counts) {
            if (n < COMMON_N || other == t) continue
            val o = sig(other)
            var eq = 0
            for (i in me.indices) if (me[i] == o[i]) eq++
            best = maxOf(best, eq / me.size.toDouble())
        }
        return best
    }

    companion object {
        private const val COMMON_N = 20
        private const val PERMS = 64
        private val A = IntArray(PERMS) { (it * 2 + 1) * 40503 + 7 }
        private val B = IntArray(PERMS) { it * 2654435 + 11 }

        fun minHash(t: String): IntArray {
            val sig = IntArray(PERMS) { Int.MAX_VALUE }
            val g = if (t.length < 3) listOf(t) else (0..t.length - 3).map { t.substring(it, it + 3) }
            for (sh in g) {
                val x = sh.hashCode()
                for (i in 0 until PERMS) {
                    val v = (A[i] * x + B[i]) and Int.MAX_VALUE
                    if (v < sig[i]) sig[i] = v
                }
            }
            return sig
        }
    }
}

/** Persisted per-template outcomes: LRU 5000, 0.97 decay per run, credit 1/sqrt(n). */
object TemplateBook {
    private const val CAP = 5000
    private const val DECAY = 0.97
    private val storage by lazy { MMKV.mmkvWithID("AUTO_MODE_TEMPLATES", MMKV.MULTI_PROCESS_MODE) }

    private val map = object : LinkedHashMap<Long, TemplateStats>(1024, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, TemplateStats>?) = size > CAP
    }
    private var loaded = false

    @Synchronized
    private fun ensure() {
        if (loaded) return
        loaded = true
        try {
            storage.decodeString("T")?.let { json ->
                val arr = JsonUtil.fromJsonSafe(json, Array<Array<String>>::class.java) ?: return
                for (row in arr) if (row.size == 4) map[row[0].toLong()] = TemplateStats(row[1].toDouble(), row[2].toDouble(), row[3].toLong())
            }
        } catch (_: Throwable) {
        }
    }

    @Synchronized
    fun mean(template: String): Double {
        ensure()
        val s = map[NameScore.hash64(template)] ?: return 0.5
        return s.alpha / (s.alpha + s.beta)
    }

    @Synchronized
    fun credit(template: String, success: Boolean, nInSub: Int) {
        ensure()
        val w = 1.0 / sqrt(maxOf(nInSub, 1).toDouble())
        val s = map.getOrPut(NameScore.hash64(template)) { TemplateStats() }
        if (success) s.alpha += w else s.beta += w
        s.lastMillis = System.currentTimeMillis()
    }

    @Synchronized
    fun decayAll() {
        ensure()
        for (s in map.values) { s.alpha = 1 + (s.alpha - 1) * DECAY; s.beta = 1 + (s.beta - 1) * DECAY }
    }

    @Synchronized
    fun save() {
        ensure()
        try {
            val rows = map.map { arrayOf(it.key.toString(), it.value.alpha.toString(), it.value.beta.toString(), it.value.lastMillis.toString()) }
            storage.encode("T", JsonUtil.toJson(rows))
        } catch (_: Throwable) {
        }
    }
}
