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
    fun verdict(g1: Boolean, downBytes: Long, upBytes: Long, needUpload: Boolean): NVerdict {
        if (!g1) return NVerdict.FAIL
        val base = when {
            downBytes >= PASS_BYTES -> NVerdict.PASS
            downBytes > 0 -> NVerdict.SOFT
            else -> NVerdict.FAIL
        }
        if (base == NVerdict.PASS && needUpload && upBytes < UPLOAD_MIN_OK) return NVerdict.SOFT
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
}
