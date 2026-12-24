package com.v2ray.ang.automode

import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * The published `subs/verify/blocklist.json`:
 * `{"hosts": {"host:port": "<ISO expiry>"}, "nets": {"a.b.c:port": "<ISO expiry>"}}`.
 * Pure parsing, so it is unit-testable; [ZombieBook.applyRemote] does the blocking.
 */
object RemoteBlocklist {
    const val HOST_CAP_MS = 7L * 24 * 3_600_000
    const val NET_CAP_MS = 48L * 3_600_000

    data class Item(val key: String, val untilMs: Long)
    class Parsed(val hosts: List<Item>, val nets: List<Item>)

    private val NET_RE = Regex("^(\\d{1,3}\\.\\d{1,3}\\.\\d{1,3})(?:\\.0)?(?:/24)?:(\\d{1,5})$")
    private val HOST_RE = Regex("^([^\\s:/]+):(\\d{1,5})$")

    fun parse(json: String?, nowMs: Long): Parsed {
        val root = try {
            JsonParser.parseString(json.orEmpty().trim()).takeIf { it.isJsonObject }?.asJsonObject
        } catch (_: Exception) { null } ?: return Parsed(emptyList(), emptyList())
        val hosts = section(root, "hosts", nowMs, HOST_CAP_MS) { k ->
            HOST_RE.find(k)?.let { "${it.groupValues[1].lowercase()}:${it.groupValues[2]}" }
        }
        val nets = section(root, "nets", nowMs, NET_CAP_MS) { k ->
            NET_RE.find(k)?.let { "${it.groupValues[1]}:${it.groupValues[2]}" }
        }
        return Parsed(hosts, nets)
    }

    private fun section(root: JsonObject, name: String, nowMs: Long, capMs: Long, norm: (String) -> String?): List<Item> {
        val o = root.get(name)?.takeIf { it.isJsonObject }?.asJsonObject ?: return emptyList()
        val out = ArrayList<Item>()
        for ((k, v) in o.entrySet()) {
            val key = norm(k.trim()) ?: continue
            val declared = v.takeIf { it.isJsonPrimitive }?.asString?.let { parseExpiry(it) }
            // An unreadable expiry still blocks, for the cap, rather than silently vanishing.
            val until = minOf(declared ?: (nowMs + capMs), nowMs + capMs)
            if (until > nowMs) out.add(Item(key, until))
        }
        return out
    }

    /** ISO-8601 (Z, offset or none = UTC) or epoch seconds/millis, as epoch millis; null if unreadable. */
    fun parseExpiry(raw: String): Long? {
        val s = raw.trim()
        if (s.isEmpty()) return null
        s.toLongOrNull()?.let { n -> return if (n < 100_000_000_000L) n * 1000 else n }
        return try { java.time.Instant.parse(s).toEpochMilli() } catch (_: Exception) {
            try { java.time.OffsetDateTime.parse(s).toInstant().toEpochMilli() } catch (_: Exception) {
                try {
                    java.time.LocalDateTime.parse(s.replace(' ', 'T')).toInstant(java.time.ZoneOffset.UTC).toEpochMilli()
                } catch (_: Exception) { null }
            }
        }
    }
}
