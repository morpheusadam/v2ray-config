package com.v2ray.ang.automode

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType

/**
 * Pure rules that keep the last-good pool varied: when it must drop a member it never removes the
 * only Reality/CDN one or the only TCP one (when such members exist), and UDP-based members that
 * connected and then died within seconds, twice, are demoted. No Android, unit tested.
 */
object PoolDiversity {
    const val DROP_WINDOW_MS = 30_000L
    const val DEMOTE_AFTER = 2
    const val DROP_TTL_MS = 24L * 3600_000
    const val MAX_DROP_KEYS = 64

    /** wireguard / hysteria* (and mKCP-style transports) ride on UDP. */
    fun isUdp(p: ProfileItem): Boolean = when (p.configType) {
        EConfigType.WIREGUARD, EConfigType.HYSTERIA2, EConfigType.HYSTERIA -> true
        else -> p.network?.lowercase() in setOf("kcp", "mkcp", "quic")
    }

    /** Reality, or ws / xhttp / grpc / httpupgrade carried over TLS (CDN-style). */
    fun isRealityOrCdn(p: ProfileItem): Boolean {
        val sec = p.security?.lowercase()
        if (sec == "reality") return true
        return sec == "tls" && p.network?.lowercase() in setOf("ws", "xhttp", "splithttp", "grpc", "httpupgrade") && !isUdp(p)
    }

    /**
     * Index to evict from [items] (oldest first; the last one is the newest and is never evicted).
     * Demoted members go first, then the oldest; a candidate is skipped when it is the only
     * Reality/CDN member or the only TCP member. Falls back to the oldest (0).
     */
    fun evictIndex(items: List<ProfileItem?>, demoted: (ProfileItem) -> Boolean): Int {
        if (items.size < 2) return 0
        val last = items.size - 1
        val rc = items.count { it != null && isRealityOrCdn(it) }
        val tcp = items.count { it != null && !isUdp(it) }
        val order = (0 until last).sortedBy { i -> if (items[i]?.let(demoted) == true) 0 else 1 }
        for (i in order) {
            val p = items[i]
            if (p != null) {
                if (isRealityOrCdn(p) && rc <= 1) continue
                if (!isUdp(p) && tcp <= 1) continue
            }
            return i
        }
        return 0
    }
}
