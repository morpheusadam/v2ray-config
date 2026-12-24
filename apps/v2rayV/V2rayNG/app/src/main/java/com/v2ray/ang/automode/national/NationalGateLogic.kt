package com.v2ray.ang.automode.national

enum class NVerdict { PASS, SOFT, FAIL }

/**
 * Relaxed go-live gate for national mode (pure verdict). Under national filtering a 64 KB download in 10 s is
 * already a win: first request must work, >= 64 KB passes, less than that but non-zero is SOFT (accepted at the
 * end of a stage when nothing better turned up), nothing is FAIL. The Cloudflare trace check (G3) is ignored.
 */
object NationalGateLogic {
    const val CAP_MS = 10_000L
    const val PASS_BYTES = 64 * 1024L
    const val UPLOAD_BYTES = 16 * 1024
    const val UPLOAD_MIN_OK = 8 * 1024L

    /** [needUpload]: white-SNI variants must also move upload bytes, otherwise a pass is only SOFT. */
    fun verdict(g1: Boolean, downBytes: Long, upBytes: Long, needUpload: Boolean, viaDnsFallback: Boolean = false): NVerdict {
        if (!g1) return NVerdict.FAIL
        val base = when {
            downBytes >= PASS_BYTES -> NVerdict.PASS
            downBytes > 0 -> NVerdict.SOFT
            else -> NVerdict.FAIL
        }
        if (base == NVerdict.PASS && needUpload && upBytes < UPLOAD_MIN_OK) return NVerdict.SOFT
        // The first request only worked after the DoH-by-IP retry: the config needs poisoned-DNS help, so it
        // ranks below a clean PASS (accepted as SOFT when nothing better turned up).
        if (base == NVerdict.PASS && viaDnsFallback) return NVerdict.SOFT
        return base
    }

    /** Parallel stage result: first PASS wins; otherwise best SOFT (most bytes); otherwise none. */
    fun pick(bytes: List<Long>, verdicts: List<NVerdict>): Int {
        val p = verdicts.indexOfFirst { it == NVerdict.PASS }
        if (p >= 0) return p
        var best = -1
        var bestBytes = -1L
        verdicts.forEachIndexed { i, v ->
            if (v == NVerdict.SOFT && bytes[i] > bestBytes) { best = i; bestBytes = bytes[i] }
        }
        return best
    }

    // ---- DNS fallback (audit row 34 P5), bounded: at most ONE DoH lookup and ONE retry per gate run ----

    const val DNS_RETRY_MIN_LEFT_MS = 2_500L

    /** Retry the first request once, by IP, only when it failed, no retry ran yet and enough budget is left. */
    fun shouldRetryViaDoh(g1Ok: Boolean, alreadyRetried: Boolean, leftMs: Long): Boolean =
        !g1Ok && !alreadyRetried && leftMs >= DNS_RETRY_MIN_LEFT_MS

    /** First plausible public IPv4 (poisoned answers such as 10.10.34.x, 0.0.0.0, RFC1918 are skipped) from a DoH JSON reply. */
    fun firstPublicA(dohJson: String): String? =
        Regex("\"data\"\\s*:\\s*\"(\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3})\"").findAll(dohJson)
            .map { it.groupValues[1] }.firstOrNull { DnsWire.isPlausiblePublicIp(it) }
}
