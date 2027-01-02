package com.v2ray.ang.automode.smart

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.v2ray.ang.AppConfig

/**
 * Puts [SmartLine] into a finished core config: "proxy" becomes a SOCKS hop to it, and every server gets its own local
 * port that leads to that server only. Routing, DNS and the TUN side stay exactly as they were.
 */
internal object SmartConfig {
    /** [configs]: the live server's full config first, then one full config per other server; [ports]: a local port for each. */
    fun weave(configs: List<String>, ports: List<Int>, linePort: Int): String {
        val all = configs.map { JsonParser.parseString(it).asJsonObject }
        val main = all.first()
        val outs = main.getAsJsonArray("outbounds")
        val kept = JsonArray().apply { add(hop(linePort)) }
        val hosts = main.child("dns").child("hosts")
        val rules = JsonArray()
        val inbounds = main.getAsJsonArray("inbounds")
        val servers = JsonArray()
        all.forEachIndexed { i, cfg ->
            val byTag = cfg.getAsJsonArray("outbounds").map { it.asJsonObject }.associateBy { it.get("tag")?.asString.orEmpty() }
            var tag: String? = AppConfig.TAG_PROXY
            // The server and whatever it dials through (fragment, chain), under names of its own.
            while (tag != null) {
                val o = (byTag[tag] ?: error("no outbound $tag")).deepCopy()
                o.addProperty("tag", name(i, tag))
                val sock = o.getAsJsonObject("streamSettings")?.getAsJsonObject("sockopt")
                val next = sock?.get("dialerProxy")?.asString?.takeIf { it.isNotEmpty() }
                if (next != null) sock.addProperty("dialerProxy", name(i, next))
                servers.add(o)
                require(servers.size() < 100) { "outbounds dial through each other" }
                tag = next
            }
            cfg.getAsJsonObject("dns")?.getAsJsonObject("hosts")?.entrySet()?.forEach { (k, v) -> if (!hosts.has(k)) hosts.add(k, v) }
            inbounds.add(local(i, ports[i]))
            rules.add(JsonObject().apply {
                addProperty("type", "field")
                add("inboundTag", JsonArray().apply { add("smart-in-$i") })
                addProperty("outboundTag", name(i, AppConfig.TAG_PROXY))
            })
        }
        outs.filter { it.asJsonObject.get("tag")?.asString != AppConfig.TAG_PROXY }.forEach(kept::add)
        kept.addAll(servers)
        main.add("outbounds", kept)
        val routing = main.child("routing")
        routing.getAsJsonArray("rules")?.let(rules::addAll)
        routing.add("rules", rules)
        tcpDns(main)
        return main.toString()
    }

    private fun name(i: Int, tag: String) = "smart-out-$i-$tag"

    private fun JsonObject.child(key: String): JsonObject = getAsJsonObject(key) ?: JsonObject().also { add(key, it) }

    private fun hop(port: Int) = JsonParser.parseString(
        """{"tag":"${AppConfig.TAG_PROXY}","protocol":"socks","settings":{"servers":[{"address":"127.0.0.1","port":$port}]}}"""
    )

    private fun local(i: Int, port: Int) = JsonParser.parseString(
        """{"tag":"smart-in-$i","listen":"127.0.0.1","port":$port,"protocol":"socks","settings":{"auth":"noauth","udp":false}}"""
    )

    /** The line carries TCP only, so a foreign DNS server given as a bare address is asked over TCP. */
    private fun tcpDns(main: JsonObject) {
        val list = main.getAsJsonObject("dns")?.getAsJsonArray("servers") ?: return
        for (i in 0 until list.size()) {
            val s = list[i]
            if (s.isJsonPrimitive && IPV4.matches(s.asString)) list.set(i, JsonParser.parseString("\"tcp://${s.asString}\""))
        }
    }

    private val IPV4 = Regex("""\d{1,3}(\.\d{1,3}){3}""")
}
