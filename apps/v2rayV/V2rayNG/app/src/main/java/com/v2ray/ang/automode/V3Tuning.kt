package com.v2ray.ang.automode

import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.MmkvManager

/** Auto v3 tuning: every number the go-live gate uses, in one place (spec algorithm-v3.md 2.4). */
object V3Tuning {
    /** Hard cap for one gate run, throwaway core start included. */
    const val GATE_CAP_MS = 6_000L
    /** Budget of one small step (G1, G2, G3). */
    const val STEP_MS = 3_000
    /** Budget of the G4 download. */
    const val DOWNLOAD_MS = 5_000L
    /** Bytes G4 pulls (cut here even when the target would send more). */
    const val GATE_BYTES = 256 * 1024
    /** A gate download that ends below this is SLOW, not a pass. */
    const val GATE_MIN_BYTES = 256 * 1024L
    /** Stall abort: fewer than STALL_MIN_BYTES in any STALL_WINDOW_MS after the first byte. */
    const val STALL_MIN_BYTES = 16 * 1024L
    const val STALL_WINDOW_MS = 1_500L
    /** A delay above this goes last in the verify order. */
    const val D1_DEPRIORITIZE_MS = 2_500L
    /** Late (slow-delay) configs are verified anyway once the race is this old and nothing is live. */
    const val LATE_VERIFY_AFTER_MS = 8_000L
    /** Gates running at once in the race; each opens several connections (see FastConnect.WORKERS). */
    const val GATE_PARALLEL = 2
    /** A stored line baseline older than this is combined with the fresh sample by max(). */
    const val BASELINE_FRESH_MS = 10 * 60 * 1000L
    /** A DoH answer from the fallback resolver counts as a pass only once P5 makes the user path use it. */
    const val DNS_FALLBACK_PASS = true

    val DOH_PRIMARY = "https://cloudflare-dns.com/dns-query?name=www.google.com&type=A"
    val DOH_FALLBACK = "https://dns.google/resolve?name=www.google.com&type=A"
    val DOWNLOADS = listOf(
        "https://speed.cloudflare.com/__down?bytes=262144",
        "http://cachefly.cachefly.net/1mb.test",
    )

    /** Rollback switch (spec section 6): off = the old verify() path. Default ON. */
    fun gateEnabled(): Boolean = try {
        MmkvManager.decodeSettingsBool(AppConfig.PREF_AUTO_V3_GATE, true)
    } catch (_: Throwable) { true }

    /** P3: live switches go through the Supervisor (core-only restart, debounce). Default on. */
    fun supervisorEnabled(): Boolean = try {
        MmkvManager.decodeSettingsBool(AppConfig.PREF_AUTO_V3_SUPERVISOR, true)
    } catch (_: Throwable) { true }

    /** P4: keep one pre-verified hot standby while connected. Default on. */
    fun standbyEnabled(): Boolean = try {
        MmkvManager.decodeSettingsBool(AppConfig.PREF_AUTO_V3_STANDBY, true)
    } catch (_: Throwable) { true }
}
