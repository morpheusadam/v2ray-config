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
    const val MAX = 6
    const val TTL_MS = 6L * 3600_000

    data class Item(var guid: String = "", var profile: ProfileItem? = null, var at: Long = 0)
    private data class Book(var items: MutableList<Item> = mutableListOf())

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

    @Synchronized
    fun record(guid: String, p: ProfileItem, now: Long = System.currentTimeMillis()) {
        val b = load()
        b.items.removeAll { it.guid == guid || it.at + TTL_MS < now }
        b.items.add(Item(guid, p, now))
        while (b.items.size > MAX) b.items.removeAt(0)
        save(b)
    }

    /** Last verified time per host:port key (guids change on every re-import, keys do not). */
    @Synchronized
    fun lastOkByKey(): Map<String, Long> {
        val m = HashMap<String, Long>()
        load().items.forEach { i -> i.profile?.let { p -> m.merge(RemoteFeed.keyOf(p), i.at) { a, b -> maxOf(a, b) } } }
        return m
    }

    @Synchronized
    fun drop(guid: String) {
        val b = load()
        if (b.items.removeAll { it.guid == guid }) save(b)
    }

    /** Fresh entries as refs; re-registers each profile so the probe can find it by guid. */
    @Synchronized
    fun refs(now: Long = System.currentTimeMillis()): List<AutoModeEngine.ServerRef> =
        freshItems(now) { ZombieGuard.isBlocked(it) }
            .filter { !RemoteFeed.isDead(it.profile!!, now, it.at) }
            .map { MmkvManager.encodeServerConfig(it.guid, it.profile!!); AutoModeEngine.ServerRef(it.guid, it.profile!!) }
            .also { if (it.isNotEmpty()) LogUtil.i("V2rayV-Purge", "last-good pool tried first: ${it.size}") }
}
