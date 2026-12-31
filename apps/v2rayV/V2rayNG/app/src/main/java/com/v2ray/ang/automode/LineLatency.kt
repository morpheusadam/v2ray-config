package com.v2ray.ang.automode

import com.v2ray.ang.automode.brain.Quantiles

/**
 * How much slower than a normal line this one is, from the TCP handshakes seen in the last minutes.
 * 1.0 on a normal line, so every budget keeps its tuned value; up to 3.0 on a crawling one, where fixed
 * budgets would time out servers that work. Same idea as Psiphon's NetworkLatencyMultiplier.
 */
object LineLatency {
    private const val NORMAL_MS = 250.0
    private const val MAX_FACTOR = 3.0
    private const val MIN_SAMPLES = 4
    private const val WINDOW = 16
    private const val FRESH_MS = 5 * 60_000L

    private var net = ""
    private val seen = ArrayDeque<Pair<Long, Long>>()

    @Synchronized
    fun record(network: String, connectMs: Long, now: Long = System.currentTimeMillis()) {
        if (network != net) { net = network; seen.clear() }
        seen.addLast(now to connectMs)
        while (seen.size > WINDOW) seen.removeFirst()
    }

    @Synchronized
    fun factor(now: Long = System.currentTimeMillis()): Double {
        val fresh = seen.filter { now - it.first <= FRESH_MS }.map { it.second }
        if (fresh.size < MIN_SAMPLES) return 1.0
        return ((Quantiles.of(fresh, 0.5) ?: return 1.0) / NORMAL_MS).coerceIn(1.0, MAX_FACTOR)
    }

    fun scale(ms: Long): Long = (ms * factor()).toLong()
}
