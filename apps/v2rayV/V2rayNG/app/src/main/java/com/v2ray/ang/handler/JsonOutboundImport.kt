package com.v2ray.ang.handler

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * Lets users paste a bare outbound (one object, an array of them, or {"outbounds":[...]})
 * instead of a whole Xray config. It is wrapped into a full custom config with a local socks
 * inbound, the first outbound tagged "proxy", a "direct" outbound and empty routing, so the
 * existing custom-config path takes it from there. Full configs and non-JSON return null.
 */
object JsonOutboundImport {
    private fun isOutbound(e: JsonElement): Boolean {
        if (!e.isJsonObject) return false
        val o = e.asJsonObject
        if (o.has("inbounds")) return false
        val p = o.get("protocol")
        return p != null && p.isJsonPrimitive && p.asString.isNotBlank() && (o.has("settings") || o.has("streamSettings"))
    }

    fun wrap(text: String, socksPort: Int = 10808): String? {
        val t = text.trim()
        if (!(t.startsWith("{") || t.startsWith("["))) return null
        val el = try { JsonParser.parseString(t) } catch (_: Throwable) { return null }
        val outs: JsonArray
        var base = JsonObject()
        when {
            el.isJsonArray -> {
                val a = el.asJsonArray
                if (a.size() == 0 || !a.all(::isOutbound)) return null
                outs = a
            }
            el.isJsonObject -> {
                val o = el.asJsonObject
                val ob = o.get("outbounds")
                when {
                    ob != null && ob.isJsonArray -> {
                        if (o.has("inbounds") && o.has("routing")) return null // already a full config
                        if (ob.asJsonArray.size() == 0 || !ob.asJsonArray.any(::isOutbound)) return null
                        outs = ob.asJsonArray
                        base = o.deepCopy()
                    }
                    isOutbound(o) -> { outs = JsonArray().also { it.add(o) } }
                    else -> return null
                }
            }
            else -> return null
        }
        val first = outs.firstOrNull { isOutbound(it) }?.asJsonObject ?: return null
        if (!first.has("tag") || first.get("tag").asString.isBlank()) first.addProperty("tag", "proxy")
        if (!base.has("log")) base.add("log", JsonObject().also { it.addProperty("loglevel", "warning") })
        if (!base.has("inbounds")) {
            val inb = JsonObject().apply {
                addProperty("tag", "socks"); addProperty("port", socksPort); addProperty("listen", "127.0.0.1"); addProperty("protocol", "socks")
                add("settings", JsonObject().also { it.addProperty("auth", "noauth"); it.addProperty("udp", true) })
            }
            base.add("inbounds", JsonArray().also { it.add(inb) })
        }
        val hasDirect = outs.any { it.isJsonObject && it.asJsonObject.get("protocol")?.asString == "freedom" }
        if (!hasDirect) outs.add(JsonObject().also { it.addProperty("protocol", "freedom"); it.addProperty("tag", "direct") })
        base.add("outbounds", outs)
        if (!base.has("routing")) base.add("routing", JsonObject().also { it.add("rules", JsonArray()) })
        return base.toString()
    }
}
