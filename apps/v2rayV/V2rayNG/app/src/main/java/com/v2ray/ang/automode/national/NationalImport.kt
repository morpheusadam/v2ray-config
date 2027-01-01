package com.v2ray.ang.automode.national

import com.v2ray.ang.util.Utils

/**
 * Picks DNS-tunnel entries (a `dnstt://` link or a JSON profile) out of imported text and keeps
 * them in the national book. Normal share links pass through untouched and are not counted here.
 */
object NationalImport {
    /** Number of tunnel endpoints stored from [text] (raw or base64 subscription body). */
    fun absorb(text: String?): Int {
        if (text.isNullOrBlank()) return 0
        val raw = text.trim()
        // A list of links is not base64: decoding it only fills the log and burns the first second of a connect.
        val decoded = if (raw.contains("://")) "" else runCatching { Utils.decode(raw) }.getOrNull().orEmpty()
        val chunks = LinkedHashSet<String>()
        for (body in listOf(raw, decoded)) {
            if (body.isBlank()) continue
            if (body.trimStart().startsWith("{")) chunks.add(body.trim())
            else body.lineSequence().map { it.trim() }.filter { it.startsWith("dnstt://") }.forEach { chunks.add(it) }
        }
        var n = 0
        for (c in chunks) {
            if (DnsTunnel.parse(c) == null) continue
            val before = NationalEnv.store.data().tunnels.size
            NationalEnv.store.mutate { NationalTunnels.add(it, c) }
            if (NationalEnv.store.data().tunnels.size >= before) n++
        }
        return n
    }
}
