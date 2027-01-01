package com.v2ray.ang.automode

import android.content.Context
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.national.NationalFeed
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.util.LogUtil
import java.util.concurrent.ConcurrentHashMap

/**
 * The published `app/feed.json` (v = 1): a small, ranked, already-verified list from the
 * Actions check. Pure parsing and arithmetic here, so it is unit-testable; the engine does the
 * fetching ([refresh]) and [FastPlan] / [ZombieGuard] consumers do the ranking and eviction.
 *
 * It is a prior and a hint, never a verdict: GitHub tests from outside Iran, so own probes on
 * this network outweigh it as soon as they exist. Absent, stale or broken = today's behaviour.
 */
object RemoteFeed {
    const val CACHE_NAME = "feed.json"
    private const val ASSET = "automode_feed.json"
    /** Nothing waits for this download: the race is already running on what the phone has. */
    const val FETCH_TIMEOUT_MS = 12_000L

    /** Largest share of the pre-probe probability the feed may take (config with zero local tests). */
    const val FEED_CAP = 0.6
    /** Same for the family rate, a weaker prior for configs the feed does not list. */
    const val FAMILY_CAP = 0.2
    /** A stale feed only counts this much of what it would have. */
    const val STALE_FACTOR = 0.3
    /** A `dead` key stays usable if the app itself connected through it this recently. */
    const val RECENT_OK_MS = 3_600_000L

    data class Entry(val uri: String, val key: String, val score: Double, val tier: Int)

    class Parsed(
        val updatedMs: Long,
        val nextMs: Long,
        val ttlMs: Long,
        val top: List<Entry>,
        val families: Map<String, Double>,
        val dead: Set<String>,
    ) {
        private val byKey = top.associateBy { it.key }
        fun isStale(nowMs: Long) = nowMs - updatedMs > ttlMs
        fun entry(key: String): Entry? = byKey[key]
    }

    @Volatile
    var current: Parsed? = null

    private val recentOk = ConcurrentHashMap<String, Long>()

    fun parse(json: String?): Parsed? {
        val root = try {
            JsonParser.parseString(json.orEmpty().trim()).takeIf { it.isJsonObject }?.asJsonObject
        } catch (_: Exception) { null } ?: return null
        if (root.get("v")?.takeIf { it.isJsonPrimitive }?.asInt != 1) return null
        val updated = time(root, "updatedAt") ?: return null
        val ttlH = root.get("ttlHours")?.takeIf { it.isJsonPrimitive }?.asDouble?.takeIf { it.isFinite() && it > 0 } ?: 12.0
        val top = ArrayList<Entry>()
        root.get("top")?.takeIf { it.isJsonArray }?.asJsonArray?.forEach { e ->
            val o = e.takeIf { it.isJsonObject }?.asJsonObject ?: return@forEach
            val uri = str(o, "u") ?: return@forEach
            val key = str(o, "k")?.lowercase() ?: return@forEach
            val s = o.get("s")?.takeIf { it.isJsonPrimitive }?.asDouble?.takeIf { it.isFinite() } ?: 0.0
            val tier = o.get("tier")?.takeIf { it.isJsonPrimitive }?.asInt ?: 3
            top.add(Entry(uri, key, s.coerceIn(0.0, 100.0), tier))
        }
        val fam = HashMap<String, Double>()
        root.get("families")?.takeIf { it.isJsonObject }?.asJsonObject?.entrySet()?.forEach { (k, v) ->
            val r = v.takeIf { it.isJsonObject }?.asJsonObject?.get("rate")?.takeIf { it.isJsonPrimitive }?.asDouble?.takeIf { it.isFinite() }
            if (r != null) fam[k] = r.coerceIn(0.0, 1.0)
        }
        val dead = HashSet<String>()
        root.get("dead")?.takeIf { it.isJsonArray }?.asJsonArray?.forEach { d ->
            d.takeIf { it.isJsonPrimitive }?.asString?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }?.let { dead.add(it) }
        }
        return Parsed(updated, time(root, "nextAt") ?: updated, (ttlH * 3_600_000).toLong(), top, fam, dead)
    }

    private fun str(o: JsonObject, name: String): String? =
        o.get(name)?.takeIf { it.isJsonPrimitive }?.asString?.trim()?.takeIf { it.isNotEmpty() }

    private fun time(o: JsonObject, name: String): Long? = str(o, name)?.let { RemoteBlocklist.parseExpiry(it) }

    /** Refetch when there is no cached copy, its planned next run has passed, or it has gone stale. */
    fun shouldRefetch(cached: Parsed?, nowMs: Long): Boolean =
        cached == null || nowMs >= cached.nextMs || cached.isStale(nowMs)

    /** host:port, the key the feed uses. */
    fun keyOf(p: ProfileItem): String = "${p.server.orEmpty().lowercase()}:${p.serverPort.orEmpty()}"

    fun familyKey(proto: String, sec: String?, net: String?): String {
        val n = net?.lowercase().orEmpty().ifBlank { "tcp" }
        val s = sec?.lowercase().orEmpty()
        return proto.lowercase() + "/" + when (s) { "reality" -> "reality"; "tls" -> "$n-tls"; else -> n }
    }

    fun familyKey(p: ProfileItem): String = familyKey(
        when (p.configType) { EConfigType.SHADOWSOCKS -> "ss"; null -> ""; else -> p.configType.name.lowercase() },
        p.security, p.network,
    )

    /**
     * Pre-probe probability with the feed folded in. Weight = cap / (1 + localTests), so one or two
     * own probes already halve it and a handful make it negligible.
     */
    fun blend(p: Double, key: String, family: String, localTests: Double, nowMs: Long, feed: Parsed? = current): Double {
        feed ?: return p
        val stale = if (feed.isStale(nowMs)) STALE_FACTOR else 1.0
        val entry = feed.entry(key)
        val prior: Double
        val cap: Double
        if (entry != null) { prior = entry.score / 100.0; cap = FEED_CAP } else {
            prior = feed.families[family] ?: return p
            cap = FAMILY_CAP
        }
        val w = cap * stale / (1.0 + localTests.coerceAtLeast(0.0))
        return (1 - w) * p + w * prior
    }

    fun noteOk(key: String, nowMs: Long = System.currentTimeMillis()) { recentOk[key] = nowMs }

    /**
     * Listed dead by the last fresh feed and not connected through by this app in the last hour.
     * A stale feed does not evict anything.
     */
    fun isDead(key: String, nowMs: Long, lastOkMs: Long = 0L, feed: Parsed? = current): Boolean {
        feed ?: return false
        if (feed.isStale(nowMs) || key !in feed.dead) return false
        return nowMs - maxOf(lastOkMs, recentOk[key] ?: 0L) > RECENT_OK_MS
    }

    fun isDead(p: ProfileItem, nowMs: Long = System.currentTimeMillis(), lastOkMs: Long = 0L): Boolean =
        isDead(keyOf(p), nowMs, lastOkMs)

    /** The newest copy on the phone: the last download (also one made by the other process), or the one shipped in the APK. */
    private fun load(context: Context): Parsed? = listOfNotNull(
        current,
        parse(AutoModeCache.get(context, CACHE_NAME)),
        parse(runCatching { context.assets.open(ASSET).bufferedReader().use { it.readText() } }.getOrNull()),
    ).maxByOrNull { it.updatedMs }

    /** Puts the copy on the phone in place; true when it is fresh enough to race on without waiting for a download. */
    fun useCached(context: Context, nowMs: Long = System.currentTimeMillis()): Boolean {
        current = load(context)
        return current?.let { it.top.isNotEmpty() && !it.isStale(nowMs) } == true
    }

    /** Loads the cached copy and refetches (hard timeout, never throws) once its next run is due. */
    suspend fun refresh(context: Context, proxy: AutoModeProxy?, nowMs: Long = System.currentTimeMillis()): Parsed? {
        val cached = load(context)
        current = cached
        if (!shouldRefetch(cached, nowMs)) return cached
        return try {
            val body = kotlinx.coroutines.withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                NationalFeed.fetch(CACHE_NAME, proxy) { parse(it)?.isStale(nowMs) == false }
            }
            val fresh = parse(body)
            if (fresh != null) {
                AutoModeCache.put(context, CACHE_NAME, body)
                current = fresh
                LogUtil.i(AppConfig.TAG, "AutoMode: feed ${fresh.top.size} top, ${fresh.dead.size} dead")
                fresh
            } else cached
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            LogUtil.w(AppConfig.TAG, "AutoMode: feed skipped: ${e.message}")
            cached
        }
    }
}
