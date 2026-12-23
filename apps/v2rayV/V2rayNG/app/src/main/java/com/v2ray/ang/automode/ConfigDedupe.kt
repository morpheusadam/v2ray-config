package com.v2ray.ang.automode

import com.v2ray.ang.dto.entities.ProfileItem

/**
 * Removes configs that are the same server in different clothes.
 *
 * Two entries on the same host and port are one server for testing purposes whatever
 * their ids or remarks say, and one host with many ports is capped, so a single machine
 * cannot fill the candidate list.
 */
object ConfigDedupe {
    const val HOST_CAP = 3

    fun <T> dedupe(items: List<T>, hostCap: Int = HOST_CAP, keyOf: (T) -> Triple<String, String, String>): List<T> {
        val seenKey = HashSet<String>()
        val perHost = HashMap<String, Int>()
        val out = ArrayList<T>(items.size)
        for (it in items) {
            val (host, port, ident) = keyOf(it)
            val h = host.trim().lowercase()
            if (h.isEmpty()) continue
            if (!seenKey.add("$h:$port")) continue
            seenKey.add("$h:$port|$ident")
            val n = perHost.getOrDefault(h, 0)
            if (n >= hostCap) continue
            perHost[h] = n + 1
            out.add(it)
        }
        return out
    }

    fun <T> dedupeProfiles(items: List<T>, profileOf: (T) -> ProfileItem): List<T> =
        dedupe(com.v2ray.ang.automode.store.ConfigKey.collapse(items, {
            val p = profileOf(it)
            if (com.v2ray.ang.automode.store.ConfigKey.dedupable(p)) com.v2ray.ang.automode.store.ConfigKey.of(p) else "u${System.identityHashCode(it)}"
        })) {
            val p = profileOf(it)
            Triple(p.server.orEmpty(), p.serverPort.orEmpty(), p.password.orEmpty())
        }
}
