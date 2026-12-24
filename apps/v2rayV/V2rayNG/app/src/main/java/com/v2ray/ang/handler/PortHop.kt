package com.v2ray.ang.handler

/** Pure helpers for Hysteria2 port hopping (the "mport" and "hop-interval" share-link params). */
object PortHop {
    /** Query keys different clients use for the hop interval. */
    val INTERVAL_KEYS = listOf("hop-interval", "hopInterval", "hop_interval", "hop-interval-sec")

    /**
     * "20000:30000, 40000" -> "20000-30000,40000". Invalid tokens (non numeric, out of 1..65535,
     * reversed ranges) are dropped; null when nothing valid is left.
     */
    fun normalize(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val out = raw.split(',', ';').mapNotNull { tok ->
            val t = tok.trim().replace(':', '-').replace(" ", "")
            val parts = t.split('-')
            val nums = parts.map { it.toIntOrNull() }
            when {
                t.isEmpty() -> null
                parts.size == 1 && nums[0] != null && nums[0]!! in 1..65535 -> t
                parts.size == 2 && nums[0] != null && nums[1] != null &&
                    nums[0]!! in 1..65535 && nums[1]!! in 1..65535 && nums[0]!! <= nums[1]!! -> "${nums[0]}-${nums[1]}"
                else -> null
            }
        }
        return out.joinToString(",").ifEmpty { null }
    }

    /** "30", "30s", " 30 s " -> "30" (seconds). Anything else -> null. The core clamps the minimum. */
    fun interval(raw: String?): String? {
        val m = Regex("^\\s*(\\d{1,5})\\s*s?\\s*$", RegexOption.IGNORE_CASE).find(raw.orEmpty()) ?: return null
        return m.groupValues[1].toIntOrNull()?.takeIf { it > 0 }?.toString()
    }

    /** First non-blank interval among [INTERVAL_KEYS] in [query]. */
    fun intervalFrom(query: Map<String, String?>): String? =
        INTERVAL_KEYS.firstNotNullOfOrNull { interval(query[it]) }
}
