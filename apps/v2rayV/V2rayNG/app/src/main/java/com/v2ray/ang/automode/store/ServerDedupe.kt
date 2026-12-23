package com.v2ray.ang.automode.store

import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.AutoModeHistory
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.LogUtil

/** Android-side dedupe over the saved server list, built on [ConfigKey]. */
object ServerDedupe {
    private const val DONE_KEY = "pref_dedupe_cleanup_done_v1"

    /** Keys of saved servers, optionally ignoring every server of [excludeSubid]. */
    fun savedKeys(excludeSubid: String? = null): Map<String, String> {
        val m = LinkedHashMap<String, String>()
        for (g in MmkvManager.decodeAllServerList()) {
            val p = MmkvManager.decodeServerConfig(g) ?: continue
            if (excludeSubid != null && p.subscriptionId == excludeSubid) continue
            if (!ConfigKey.dedupable(p)) continue
            m.putIfAbsent(ConfigKey.of(p), g)
        }
        return m
    }

    /**
     * Drops from [incoming] every config that already exists in the batch earlier or among the
     * saved servers (outside [excludeSubid], which is being replaced).
     */
    fun filterIncoming(incoming: List<ProfileItem>, excludeSubid: String?): List<ProfileItem> {
        val seen = HashSet<String>(savedKeys(excludeSubid).keys)
        return incoming.filter { !ConfigKey.dedupable(it) || seen.add(ConfigKey.of(it)) }
    }

    /**
     * One-time cleanup on upgrade: for every duplicate group keeps the selected server, else the
     * one with the best history, else the oldest; removes the others. Returns how many were removed.
     */
    fun cleanupOnce(): Int {
        if (MmkvManager.decodeSettingsBool(DONE_KEY, false)) return 0
        val removed = runCatching { cleanupNow() }.onFailure { LogUtil.e(AppConfig.TAG, "dedupe cleanup failed", it) }.getOrDefault(0)
        MmkvManager.encodeSettings(DONE_KEY, true)
        return removed
    }

    fun cleanupNow(): Int {
        val selected = MmkvManager.getSelectServer()
        val rows = ArrayList<Pair<String, ProfileItem>>()
        for (g in MmkvManager.decodeAllServerList()) {
            val p = MmkvManager.decodeServerConfig(g) ?: continue
            if (ConfigKey.dedupable(p)) rows.add(g to p)
        }
        val keep = ConfigKey.collapse(
            rows,
            keyOf = { ConfigKey.of(it.second) },
            history = { (g, _) -> (if (g == selected) 10.0 else 0.0) + (if (AutoModeHistory.has(g)) AutoModeHistory.mean(g) else 0.0) },
            added = { it.second.addedTime },
        ).map { it.first }.toSet()
        var n = 0
        for ((g, _) in rows) if (g !in keep) { MmkvManager.removeServer(g); n++ }
        LogUtil.i(AppConfig.TAG, "dedupe cleanup removed $n duplicate servers")
        return n
    }
}
