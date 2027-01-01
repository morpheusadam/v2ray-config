package com.v2ray.ang.automode

import com.tencent.mmkv.MMKV
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.JsonUtil
import com.v2ray.ang.util.LogUtil

/**
 * The one allowed use of an old config: up to [MAX] configs that passed full verification in
 * the last [TTL_MS]. They are tried first even when their subscription could not be fetched
 * (in Iran the sub hosts are often unreachable). One failure drops a config.
 */
object LastGoodPool {
    /** Default pool size; the real size is [max] (the 3-10 user setting). */
    const val MAX = 6
    const val TTL_MS = 6L * 3600_000

    data class Item(var guid: String = "", var profile: ProfileItem? = null, var at: Long = 0, var missed: Boolean = false)
    /** UDP "handshake then drop" counter for one host:port key. */
    data class Drop(var n: Int = 0, var at: Long = 0)
    private data class Book(var items: MutableList<Item> = mutableListOf(), var drops: MutableMap<String, Drop> = mutableMapOf())

    /** Tests only: replaces the pool-size setting (null = read [FastSettings.poolTarget]). */
    @Volatile internal var maxOverride: Int? = null

    /** Pool size: the user's setting, clamped to 3..10 (default 6). */
    fun max(): Int = (maxOverride ?: runCatching { FastSettings.poolTarget }.getOrDefault(MAX)).coerceIn(3, 10)

    /** Minimal key-value seam so the pool can be tested without MMKV. */
    interface Store {
        fun read(): String?
        fun write(json: String)
    }

    private object MmkvStore : Store {
        private val mm by lazy { MMKV.mmkvWithID("AUTO_MODE_LASTGOOD", MMKV.MULTI_PROCESS_MODE) }
        override fun read(): String? = mm.decodeString("L")
        override fun write(json: String) { mm.encode("L", json) }
    }

    @Volatile private var storage: Store = MmkvStore

    /** Tests only: swap the backing store (null restores MMKV). */
    internal fun useStore(s: Store?) { storage = s ?: MmkvStore }

    private fun load(): Book = try {
        storage.read()?.let { JsonUtil.fromJsonSafe(it, Book::class.java) } ?: Book()
    } catch (_: Throwable) { Book() }

    private fun save(b: Book) { try { storage.write(JsonUtil.toJson(b)) } catch (_: Throwable) {} }

    /** Pure part of [refs]: fresh, not blocked; prunes the stored book. Testable. */
    @Synchronized
    internal fun freshItems(now: Long, blocked: (ProfileItem) -> Boolean): List<Item> {
        val b = load()
        val fresh = b.items.filter { it.profile != null && it.at + TTL_MS >= now && !blocked(it.profile!!) }
        if (fresh.size != b.items.size) { b.items = fresh.toMutableList(); save(b) }
        return fresh
    }

    /** Read-only view for the dashboard: fresh members, newest first. Never prunes or saves. */
    @Synchronized
    fun snapshot(now: Long = System.currentTimeMillis()): List<Item> =
        load().items.filter { it.profile != null && it.at + TTL_MS >= now }.sortedByDescending { it.at }

    @Synchronized
    fun record(guid: String, p: ProfileItem, now: Long = System.currentTimeMillis()) {
        val b = load()
        b.items.removeAll { it.guid == guid || it.at + TTL_MS < now }
        b.items.add(Item(guid, p, now))
        try { com.v2ray.ang.automode.ai.KeyOutcomes.ok(p) } catch (_: Throwable) {}
        val demoted = demotedKeys(b, now)
        while (b.items.size > max()) b.items.removeAt(PoolDiversity.evictIndex(b.items.map { it.profile }) { demoted.contains(RemoteFeed.keyOf(it)) })
        save(b)
    }

    private fun demotedKeys(b: Book, now: Long): Set<String> =
        b.drops.filter { (_, d) -> d.n >= PoolDiversity.DEMOTE_AFTER && now - d.at <= PoolDiversity.DROP_TTL_MS }.keys

    /**
     * LiveGuard saw [p] fail [connectedMs] after it connected. A UDP-based config (wireguard, hysteria*)
     * that fails within [PoolDiversity.DROP_WINDOW_MS] counts as a handshake-then-drop; two of them
     * demote it (last in [refs], first to be evicted). Other configs are never touched.
     */
    @Synchronized
    fun noteEarlyDrop(p: ProfileItem, connectedMs: Long, now: Long = System.currentTimeMillis()) {
        if (!PoolDiversity.isUdp(p) || connectedMs > PoolDiversity.DROP_WINDOW_MS) return
        val b = load()
        b.drops.entries.removeAll { now - it.value.at > PoolDiversity.DROP_TTL_MS }
        val k = RemoteFeed.keyOf(p)
        val d = b.drops.getOrPut(k) { Drop() }
        d.n++; d.at = now
        while (b.drops.size > PoolDiversity.MAX_DROP_KEYS) b.drops.remove(b.drops.keys.first())
        save(b)
    }

    @Synchronized
    fun isDemoted(p: ProfileItem, now: Long = System.currentTimeMillis()): Boolean = demotedKeys(load(), now).contains(RemoteFeed.keyOf(p))

    /** Last verified time per host:port key (guids change on every re-import, keys do not). */
    @Synchronized
    fun lastOkByKey(): Map<String, Long> {
        val m = HashMap<String, Long>()
        load().items.forEach { i -> i.profile?.let { p -> m.merge(RemoteFeed.keyOf(p), i.at) { a, b -> maxOf(a, b) } } }
        return m
    }

    /** One failed test may be the line's fault; the second in a row drops it. */
    @Synchronized
    fun miss(guid: String) {
        val b = load()
        val i = b.items.firstOrNull { it.guid == guid } ?: return
        if (i.missed) b.items.remove(i) else i.missed = true
        save(b)
    }

    @Synchronized
    fun drop(guid: String) {
        val b = load()
        if (b.items.removeAll { it.guid == guid }) save(b)
    }

    /** Stable reorder: demoted configs go last, everything else keeps its order. Testable. */
    @Synchronized
    internal fun demotedLast(l: List<Item>, now: Long): List<Item> {
        val d = demotedKeys(load(), now)
        return l.sortedBy { i -> if (d.contains(RemoteFeed.keyOf(i.profile!!))) 1 else 0 }
    }

    /** Fresh entries as refs; re-registers each profile so the probe can find it by guid. */
    @Synchronized
    fun refs(now: Long = System.currentTimeMillis()): List<AutoModeEngine.ServerRef> =
        freshItems(now) { ZombieGuard.isBad(it) }
            .filter { !RemoteFeed.isDead(it.profile!!, now, it.at) }
            .let { demotedLast(it, now) }
            .map { MmkvManager.encodeServerConfig(it.guid, it.profile!!); AutoModeEngine.ServerRef(it.guid, it.profile!!) }
            .also { if (it.isNotEmpty()) LogUtil.i("V2rayV-Purge", "last-good pool tried first: ${it.size}") }
}
