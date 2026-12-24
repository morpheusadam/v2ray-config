package com.v2ray.ang.automode.gate

import com.v2ray.ang.automode.V3Tuning
import java.util.PriorityQueue

enum class DnsResult { PRIMARY, FALLBACK, FAIL }
enum class GateVerdict { PASS, SOFT, FAIL }
enum class GateFail { HTTP, DNS, DEAD_AFTER_CONNECT, SLOW, WHITELIST }

/** What one gate run measured on its single throwaway core. */
data class GateSteps(
    val g1: Boolean,
    val dns: DnsResult,
    val g3: Boolean,
    val bytes: Long,
    val kbps: Double,
)

data class GateResult(val verdict: GateVerdict, val reason: GateFail?, val dnsFallback: Boolean = false)

/** Pure decisions of the go-live gate (no I/O, unit tested). */
object GateLogic {

    /**
     * PASS: G1 + G3 ok, DNS ok, the whole download arrived, speed at or above [thresholdKBps].
     * SOFT: everything alive but too slow or the download ended short (still a "slow" go-live
     * candidate at the hard stop). FAIL: dead on the way or no bytes at all.
     */
    fun verdict(
        s: GateSteps,
        thresholdKBps: Long,
        minBytes: Long = V3Tuning.GATE_MIN_BYTES,
        allowDnsFallback: Boolean = V3Tuning.DNS_FALLBACK_PASS,
    ): GateResult {
        if (!s.g1) return GateResult(GateVerdict.FAIL, GateFail.HTTP)
        // DoH unreachable but real pages and bytes came through: browsing works (DNS resolves remotely), keep it as a slow last resort.
        if (s.dns == DnsResult.FAIL) return if (s.g3 && s.bytes > 0) GateResult(GateVerdict.SOFT, GateFail.DNS)
            else GateResult(GateVerdict.FAIL, GateFail.DNS)
        if (s.dns == DnsResult.FALLBACK && !allowDnsFallback) return GateResult(GateVerdict.FAIL, GateFail.DNS, true)
        if (!s.g3) return GateResult(GateVerdict.FAIL, GateFail.HTTP)
        val fb = s.dns == DnsResult.FALLBACK
        if (s.bytes <= 0) return GateResult(GateVerdict.FAIL, GateFail.DEAD_AFTER_CONNECT, fb)
        if (s.bytes < minBytes) return GateResult(GateVerdict.SOFT, GateFail.SLOW, fb)
        if (s.kbps < thresholdKBps) return GateResult(GateVerdict.SOFT, GateFail.SLOW, fb)
        return GateResult(GateVerdict.PASS, null, fb)
    }

    /**
     * Speed gate in KB/s. A baseline up to [V3Tuning.BASELINE_FRESH_MS] old is used as stored;
     * an older (or missing) one is replaced by max(stored, this sample).
     */
    fun threshold(ratio: Double, floorKBps: Int, lineKBps: Long, ageMs: Long, sampleKBps: Double): Long {
        val line = if (lineKBps > 0 && ageMs in 0..V3Tuning.BASELINE_FRESH_MS) lineKBps
        else maxOf(lineKBps, sampleKBps.toLong())
        return maxOf((ratio * line).toLong(), floorKBps.toLong())
    }
}

/**
 * Early abort for the gate download: after the first byte, fewer than [minBytes] in any
 * [windowMs] window means a stall. Call [feed] with every read (0 bytes on an idle tick).
 */
class StallDetector(
    private val minBytes: Long = V3Tuning.STALL_MIN_BYTES,
    private val windowMs: Long = V3Tuning.STALL_WINDOW_MS,
) {
    private var started = false
    private var winStart = 0L
    private var winBytes = 0L

    /** True when the download must be aborted. */
    fun feed(bytes: Long, tMs: Long): Boolean {
        if (!started) {
            if (bytes <= 0) return false
            started = true
            winStart = tMs
            winBytes = bytes
            return false
        }
        winBytes += bytes
        if (tMs - winStart >= windowMs) {
            val stalled = winBytes < minBytes
            winStart = tMs
            winBytes = 0
            return stalled
        }
        return false
    }
}

/** Verify order: delay ascending, delays above the deprioritize band (and unknown ones) last. */
object VerifyOrder {
    fun isLate(d1: Long): Boolean = d1 <= 0 || d1 > V3Tuning.D1_DEPRIORITIZE_MS

    /** Stable sort. */
    fun <T> sort(items: List<T>, d1: (T) -> Long): List<T> =
        items.sortedWith(compareBy<T>({ if (isLate(d1(it))) 1 else 0 }, { d1(it) }))
}

/** Thread-safe queue handing out probed candidates in [VerifyOrder] (ties keep arrival order). */
class VerifyQueue<T> {
    private class E<T>(val v: T, val d1: Long, val seq: Long)
    private var seq = 0L
    private val q = PriorityQueue<E<T>>(compareBy<E<T>>({ if (VerifyOrder.isLate(it.d1)) 1 else 0 }, { it.d1 }, { it.seq }))

    @Synchronized fun add(v: T, d1: Long) { q.add(E(v, d1, seq++)) }
    @Synchronized fun isEmpty(): Boolean = q.isEmpty()
    @Synchronized fun size(): Int = q.size

    /** Best candidate; a late one is returned only when [allowLate]. */
    @Synchronized fun poll(allowLate: Boolean): T? {
        val top = q.peek() ?: return null
        if (VerifyOrder.isLate(top.d1) && !allowLate) return null
        return q.poll().v
    }
}
