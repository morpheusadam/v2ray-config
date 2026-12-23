package com.v2ray.ang.automode.golden

import kotlin.math.exp
import kotlin.math.ln

/**
 * One config the golden basket is watching. [golden] flips to true once it has passed the
 * go-live gate in >= [GoldenLogic.MIN_SESSIONS] separate sessions spanning >= 24 h.
 * [config] is the full ProfileItem JSON, so the entry survives its subscription disappearing.
 */
data class GoldenEntry(
    val key: String,
    val label: String,
    val config: String,
    val firstSeen: Long,
    val lastOk: Long,
    val lastCheck: Long,
    val lastSession: Long,
    val sessions: Int = 1,
    val alpha: Double = 2.0,
    val beta: Double = 1.0,
    val speeds: List<Double> = emptyList(),
    val golden: Boolean = false,
    val failDays: Int = 0,
    val lastFailDay: Long = -1,
    val zombies: Int = 0,
)

/** Pure policy of the golden basket; storage is a thin layer on top ([GoldenBook]). */
object GoldenLogic {
    const val DAY_MS = 24L * 3600 * 1000
    const val MIN_SESSIONS = 3
    const val MIN_SPAN_MS = DAY_MS
    /** Two passes closer than this are the same session (one connection attempt burst). */
    const val SESSION_GAP_MS = 30L * 60 * 1000
    const val CAP = 20
    const val CANDIDATE_CAP = 60
    const val CANDIDATE_TTL_MS = 14L * DAY_MS
    const val REVERIFY_MS = DAY_MS
    const val DROP_FAIL_DAYS = 3
    const val DROP_ZOMBIES = 2
    const val SPEED_KEEP = 7

    fun posteriorMean(e: GoldenEntry) = e.alpha / (e.alpha + e.beta)

    fun medianSpeed(e: GoldenEntry): Double {
        if (e.speeds.isEmpty()) return 0.0
        val s = e.speeds.sorted()
        return if (s.size % 2 == 1) s[s.size / 2] else (s[s.size / 2 - 1] + s[s.size / 2]) / 2.0
    }

    fun qualifies(e: GoldenEntry) = e.sessions >= MIN_SESSIONS && e.lastSession - e.firstSeen >= MIN_SPAN_MS

    /** posterior mean x speed (saturating) x recency (half-life 14 days). */
    fun rank(e: GoldenEntry, now: Long): Double {
        val m = medianSpeed(e)
        val speed = (m / (m + 500.0)).coerceAtLeast(0.05)
        val ageDays = ((now - e.lastOk).coerceAtLeast(0)) / DAY_MS.toDouble()
        val recency = exp(-ln(2.0) * ageDays / 14.0)
        return posteriorMean(e) * speed * recency
    }

    fun day(now: Long) = now / DAY_MS

    /** A gate PASS with [kbps] measured. Creates the entry on first sight. */
    fun onPass(list: List<GoldenEntry>, key: String, label: String, config: String, kbps: Double, now: Long): List<GoldenEntry> {
        val old = list.firstOrNull { it.key == key }
        val speeds = ((old?.speeds ?: emptyList()) + kbps).takeLast(SPEED_KEEP)
        val merged = if (old == null) {
            GoldenEntry(key, label, config, now, now, now, now, 1, 2.0, 1.0, speeds)
        } else {
            val newSession = now - old.lastSession >= SESSION_GAP_MS
            old.copy(
                label = label.ifBlank { old.label }, config = config, lastOk = now, lastCheck = now,
                lastSession = if (newSession) now else old.lastSession,
                sessions = if (newSession) old.sessions + 1 else old.sessions,
                alpha = old.alpha + 1, speeds = speeds, failDays = 0, zombies = 0,
            )
        }
        val q = merged.copy(golden = merged.golden || qualifies(merged))
        return prune(list.filter { it.key != key } + q, now)
    }

    /** A gate FAIL. Removes the entry after [DROP_FAIL_DAYS] consecutive failures on different days. */
    fun onFail(list: List<GoldenEntry>, key: String, now: Long): List<GoldenEntry> {
        val old = list.firstOrNull { it.key == key } ?: return list
        val d = day(now)
        val days = if (d != old.lastFailDay) old.failDays + 1 else old.failDays
        if (days >= DROP_FAIL_DAYS) return list.filter { it.key != key }
        return list.map { if (it.key == key) it.copy(beta = it.beta + 1, failDays = days, lastFailDay = d, lastCheck = now) else it }
    }

    /** A zombie verdict (dead after connect / flaky). Removes after [DROP_ZOMBIES]. */
    fun onZombie(list: List<GoldenEntry>, key: String): List<GoldenEntry> {
        val old = list.firstOrNull { it.key == key } ?: return list
        if (old.zombies + 1 >= DROP_ZOMBIES) return list.filter { it.key != key }
        return list.map { if (it.key == key) it.copy(zombies = it.zombies + 1) else it }
    }

    /** Drops stale candidates; caps golden at [CAP] and candidates at [CANDIDATE_CAP] by rank. */
    fun prune(list: List<GoldenEntry>, now: Long): List<GoldenEntry> {
        val gold = list.filter { it.golden }.sortedByDescending { rank(it, now) }.take(CAP)
        val cand = list.filter { !it.golden && now - it.lastOk <= CANDIDATE_TTL_MS }
            .sortedByDescending { rank(it, now) }.take(CANDIDATE_CAP)
        return gold + cand
    }

    fun ranked(list: List<GoldenEntry>, now: Long): List<GoldenEntry> =
        list.filter { it.golden }.sortedByDescending { rank(it, now) }

    /** Golden entries not re-verified for 24 h, oldest check first. */
    fun dueForReverify(list: List<GoldenEntry>, now: Long): List<GoldenEntry> =
        list.filter { it.golden && now - it.lastCheck >= REVERIFY_MS }.sortedBy { it.lastCheck }

    // ---- storage text (one entry per line, tab separated, escaped) ------------------

    private fun esc(s: String) = s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r")

    private fun unesc(s: String): String {
        val b = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (s[i + 1]) { 't' -> b.append('\t'); 'n' -> b.append('\n'); 'r' -> b.append('\r'); else -> b.append(s[i + 1]) }
                i += 2
            } else { b.append(c); i++ }
        }
        return b.toString()
    }

    fun serialize(list: List<GoldenEntry>): String = list.joinToString("\n") { e ->
        listOf(
            e.key, if (e.golden) "1" else "0", e.firstSeen, e.lastOk, e.lastCheck, e.lastSession, e.sessions,
            e.alpha, e.beta, e.speeds.joinToString(","), e.failDays, e.lastFailDay, e.zombies, esc(e.label), esc(e.config),
        ).joinToString("\t")
    }

    fun parse(text: String): List<GoldenEntry> = text.lineSequence().mapNotNull { line ->
        val f = line.split("\t")
        if (f.size < 15) return@mapNotNull null
        try {
            GoldenEntry(
                key = f[0], golden = f[1] == "1", firstSeen = f[2].toLong(), lastOk = f[3].toLong(),
                lastCheck = f[4].toLong(), lastSession = f[5].toLong(), sessions = f[6].toInt(),
                alpha = f[7].toDouble(), beta = f[8].toDouble(),
                speeds = f[9].split(",").mapNotNull { it.toDoubleOrNull() },
                failDays = f[10].toInt(), lastFailDay = f[11].toLong(), zombies = f[12].toInt(),
                label = unesc(f[13]), config = unesc(f[14]),
            )
        } catch (_: Throwable) { null }
    }.toList()
}
