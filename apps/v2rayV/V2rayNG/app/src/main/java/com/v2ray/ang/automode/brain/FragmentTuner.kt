package com.v2ray.ang.automode.brain

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.v2ray.ang.dto.entities.ProfileItem
import java.util.concurrent.ConcurrentHashMap

/**
 * R&D #4 / #34 P6: automatic anti-DPI variant per network.
 *
 * When a TLS/Reality config fails the handshake in the race although its server is reachable over TCP,
 * the race may try the SAME config with an xray fragment variant (at most [MAX_EXTRA] extra probes per
 * config, never delaying the normal probe). The variant that won is remembered per network and config for
 * [TTL_MS]; the next build of that config on that network then uses it. A config that works plain is
 * never touched (no variant is tried, nothing is cached).
 *
 * Variants:
 *  FRAG  : TCP fragment, packets tlshello (reality "1-3"), length 10-30, interval 10-20.
 *  NOISE : finer TCP fragment (length 1-5, interval 5-10) plus the UDP noise mask used by the app's own
 *          fragment setting. xray noise only acts on UDP; for the TCP/TLS handshake the effect is the finer fragment.
 */
object FragmentTuner {
    const val MAX_EXTRA = 2
    const val TTL_MS = 24L * 3600_000
    const val MAX_ENTRIES = 60
    private const val IDX = "fidx"

    enum class Variant(val packets: String, val length: String, val delay: String, val maxSplit: String, val noise: Boolean) {
        NONE("", "", "", "", false),
        FRAG("tlshello", "10-30", "10-20", "10", false),
        NOISE("tlshello", "1-5", "5-10", "10", true),
    }

    val EXTRA: List<Variant> = listOf(Variant.FRAG, Variant.NOISE)

    /** In-process trial: set while one config is being gated/verified with a variant, so the real build matches the probe. */
    private val trial = ConcurrentHashMap<String, Variant>()

    /**
     * Cache key of a profile: endpoint + SNI + security, so a variant learned for one profile never leaks to another
     * profile that merely shares the same host:port (shared CDN/IP, different SNI or security).
     */
    fun profileKey(server: String?, port: String?, sni: String? = null, security: String? = null): String =
        "${server.orEmpty()}:${port.orEmpty()}|${sni.orEmpty().lowercase()}|${security.orEmpty().lowercase()}"

    fun profileKey(p: ProfileItem): String = profileKey(p.server, p.serverPort, p.sni, p.security)

    /** Trial key: the cache key plus what tells two profiles of the same endpoint apart, so a trial only matches its own probe. */
    fun trialKey(p: ProfileItem): String =
        profileKey(p) + "|" + p.network.orEmpty() + "|" + p.path.orEmpty() + "|" + (p.password.orEmpty() + p.username.orEmpty()).hashCode()

    fun beginTrial(tk: String, v: Variant) { if (v != Variant.NONE) trial[tk] = v }
    fun endTrial(tk: String) { trial.remove(tk) }

    private fun key(net: String, pk: String) = "f|$net|$pk"

    /** Cached winner for [pk] on [net], or null (none, expired, or unreadable). */
    fun winner(net: String, pk: String, now: Long = System.currentTimeMillis(), kv: KV = Brain.store): Variant? = try {
        val raw = kv.get(key(net, pk))
        val f = raw?.split('|')
        val v = f?.getOrNull(0)?.let { n -> Variant.values().firstOrNull { it.name == n } }
        val at = f?.getOrNull(1)?.toLongOrNull()
        if (v == null || v == Variant.NONE || at == null || now - at > TTL_MS || now < at - 60_000) null else v
    } catch (_: Throwable) { null }

    fun remember(net: String, pk: String, v: Variant, now: Long = System.currentTimeMillis(), kv: KV = Brain.store) {
        if (v == Variant.NONE) return
        try {
            kv.put(key(net, pk), "${v.name}|$now")
            val idx = (kv.get(IDX) ?: "").split('\n').filter { it.isNotEmpty() && it != key(net, pk) }.toMutableList()
            idx.add(key(net, pk))
            while (idx.size > MAX_ENTRIES) kv.remove(idx.removeAt(0))
            kv.put(IDX, idx.joinToString("\n"))
        } catch (_: Throwable) {}
    }

    fun forget(net: String, pk: String, kv: KV = Brain.store) {
        try { kv.remove(key(net, pk)) } catch (_: Throwable) {}
    }

    /** What the core builder should force for this server right now: an active trial, else the cached winner. Never throws. */
    fun forcedFor(p: ProfileItem, net: String): Variant? = try {
        if (!Brain.fragmentOn()) null else {
            trial[trialKey(p)] ?: winner(net, profileKey(p))
        }
    } catch (_: Throwable) { null }

    /**
     * Pure: [contentJson] (a full xray config) with the variant's finalmask on the first TLS/Reality outbound.
     * Null when the config cannot take it: no TLS/Reality outbound, a dialerProxy chain, or a user-set
     * finalmask.tcp that is not a fragment. An existing fragment entry is replaced; the rest is left as is.
     */
    fun applyVariant(contentJson: String, v: Variant): String? {
        if (v == Variant.NONE) return null
        return try {
            val root = JsonParser.parseString(contentJson).asJsonObject
            val outs = root.getAsJsonArray("outbounds") ?: return null
            val ob = outs.map { it.asJsonObject }.firstOrNull { o ->
                val sec = o.getAsJsonObject("streamSettings")?.get("security")?.takeIf { it.isJsonPrimitive }?.asString
                sec == "tls" || sec == "reality"
            } ?: return null
            val ss = ob.getAsJsonObject("streamSettings")
            val dp = ss.getAsJsonObject("sockopt")?.get("dialerProxy")?.takeIf { it.isJsonPrimitive }?.asString
            if (!dp.isNullOrEmpty()) return null
            val fm = ss.getAsJsonObject("finalmask") ?: JsonObject()
            val tcpOld = fm.get("tcp")?.takeIf { it.isJsonArray }?.asJsonArray
            if (tcpOld != null && tcpOld.size() > 0) {
                val t = tcpOld[0].asJsonObject.get("type")?.asString
                if (t != "fragment") return null
            }
            val reality = ss.get("security").asString == "reality"
            val packets = if (reality && v.packets == "tlshello") "1-3" else v.packets
            val frag = JsonObject().apply {
                addProperty("type", "fragment")
                add("settings", JsonObject().apply {
                    addProperty("packets", packets)
                    addProperty("length", v.length)
                    addProperty("delay", v.delay)
                    addProperty("maxSplit", v.maxSplit)
                })
            }
            val tcpNew = JsonArray().apply {
                add(frag)
                if (tcpOld != null) for (i in 1 until tcpOld.size()) add(tcpOld[i])
            }
            fm.add("tcp", tcpNew)
            if (v.noise) {
                val udpOld = fm.get("udp")?.takeIf { it.isJsonArray }?.asJsonArray
                if (udpOld == null || udpOld.size() == 0) {
                    val noise = JsonObject().apply {
                        addProperty("type", "noise")
                        add("settings", JsonObject().apply {
                            add("noise", JsonArray().apply {
                                add(JsonObject().apply { addProperty("rand", "10-20"); addProperty("delay", "10-16") })
                            })
                        })
                    }
                    fm.add("udp", JsonArray().apply { add(noise) })
                }
            }
            ss.add("finalmask", fm)
            root.toString()
        } catch (_: Throwable) { null }
    }

    /** Whether a failed plain probe may be rescued: feature on, TCP reachable, a variant-capable config, budget left. */
    fun mayRescue(on: Boolean, tcpReachable: Boolean, usedBudget: Int, budget: Int = RESCUE_BUDGET): Boolean =
        on && tcpReachable && usedBudget < budget

    /** Most configs per FastConnect that may get the extra variant probes (each costs <= 2 short probes, run in parallel). */
    const val RESCUE_BUDGET = 6

    /** Time box for one variant probe. */
    const val RESCUE_PROBE_MS = 3_000L

    /**
     * Failure reasons that look like DPI interference with an otherwise reachable server (handshake dropped, reset
     * or silently black-holed). Certificate, DNS, whitelist, HTTP and plain-flaky failures are NOT rescued.
     */
    fun rescuable(reasonName: String): Boolean = reasonName in RESCUABLE
    private val RESCUABLE = setOf("TLS_HANDSHAKE_FAILURE", "CONN_REFUSED", "DEAD_AFTER_CONNECT")
}
