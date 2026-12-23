package com.v2ray.ang.automode.golden

import com.tencent.mmkv.MMKV
import com.v2ray.ang.automode.AutoModeEngine
import com.v2ray.ang.automode.store.BookBackend
import com.v2ray.ang.automode.store.ConfigKey
import com.v2ray.ang.automode.store.MmkvBook
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.JsonUtil

/**
 * Persistent basket of the best configs by history («گلدن کانفیگ»). A config enters after a
 * go-live gate PASS and becomes golden after >= 3 sessions over >= 24 h. The full config is
 * stored, so a golden entry survives its subscription being updated or deleted.
 * Golden is only a PRIORITY: every config still passes the go-live gate before it is live.
 */
object GoldenBook {
    private val mm by lazy { MMKV.mmkvWithID("AUTO_MODE_GOLDEN", MMKV.MULTI_PROCESS_MODE) }
    private val store by lazy {
        MmkvBook(object : BookBackend {
            override fun lock() = mm.lock()
            override fun unlock() = mm.unlock()
            override fun get(): String? = mm.decodeString("B")
            override fun put(s: String) { mm.encode("B", s) }
        })
    }

    private fun now() = System.currentTimeMillis()

    fun all(): List<GoldenEntry> = GoldenLogic.parse(store.read())

    fun golden(): List<GoldenEntry> = GoldenLogic.ranked(all(), now())

    fun count(): Int = golden().size

    private fun write(f: (List<GoldenEntry>) -> List<GoldenEntry>) {
        store.update { raw -> GoldenLogic.serialize(f(GoldenLogic.parse(raw))) }
    }

    /** Gate PASS with measured [kbps]. */
    fun recordPass(profile: ProfileItem, kbps: Double) = runCatching {
        val key = ConfigKey.of(profile)
        val cfg = JsonUtil.toJson(profile)
        val label = profile.remarks.orEmpty()
        write { GoldenLogic.onPass(it, key, label, cfg, kbps, now()) }
    }

    fun recordFail(profile: ProfileItem) = runCatching {
        val key = ConfigKey.of(profile)
        write { GoldenLogic.onFail(it, key, now()) }
    }

    /** Zombie verdict after connect (dead / flaky). */
    fun noteZombie(profile: ProfileItem) = runCatching {
        val key = ConfigKey.of(profile)
        write { GoldenLogic.onZombie(it, key) }
    }

    fun profileOf(e: GoldenEntry): ProfileItem? = JsonUtil.fromJsonSafe(e.config, ProfileItem::class.java)

    /** key -> guid of every saved server. */
    private fun savedIndex(): Map<String, String> {
        val m = HashMap<String, String>()
        for (g in MmkvManager.decodeAllServerList()) {
            val p = MmkvManager.decodeServerConfig(g) ?: continue
            m.putIfAbsent(ConfigKey.of(p), g)
        }
        return m
    }

    /**
     * Resolves a golden entry to a saved guid. When the server entry was deleted (or its
     * subscription retired) the stored config is re-imported on demand.
     */
    fun resolveGuid(e: GoldenEntry, index: Map<String, String> = savedIndex()): String? {
        index[e.key]?.let { return it }
        val p = profileOf(e) ?: return null
        p.subscriptionId = ""
        return runCatching { MmkvManager.encodeServerConfig("", p) }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    /** Golden configs as engine refs, best first (restoring deleted ones). */
    fun refs(): List<AutoModeEngine.ServerRef> {
        val index = savedIndex()
        return golden().mapNotNull { e ->
            val guid = resolveGuid(e, index) ?: return@mapNotNull null
            val p = MmkvManager.decodeServerConfig(guid) ?: profileOf(e) ?: return@mapNotNull null
            AutoModeEngine.ServerRef(guid, p)
        }
    }

    /** Entry point for the national ladder: the golden stage candidates, best first. */
    fun stageCandidates(): List<AutoModeEngine.ServerRef> = refs()

    /** Golden entries due for the once-per-24h re-verify. */
    fun due(): List<GoldenEntry> = GoldenLogic.dueForReverify(all(), now())

    /** The key of a saved guid (for UI tap lookups). */
    fun keyOfGuid(guid: String): String? = MmkvManager.decodeServerConfig(guid)?.let { ConfigKey.of(it) }
}
