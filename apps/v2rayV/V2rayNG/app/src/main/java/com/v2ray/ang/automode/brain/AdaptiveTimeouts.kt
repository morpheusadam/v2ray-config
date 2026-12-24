package com.v2ray.ang.automode.brain

/**
 * #27 adaptive timeouts. Per network key a small rolling window of SUCCESSFUL handshake times
 * (TCP connect, first-probe delay). The timeout for the next race is
 *
 *     clamp(p90 * 1.5,  0.6 * base,  1.5 * base)
 *
 * and exactly [base] while fewer than [MIN_SAMPLES] samples exist, the window is stale, or the
 * feature is off. The probes themselves are untouched: only how long they may wait moves.
 */
class AdaptiveTimeouts(private val kv: KV) {
    companion object {
        const val WINDOW = 30
        const val MIN_SAMPLES = 8
        const val STALE_MS = 3L * 24 * 3600_000
        const val LO = 0.6
        const val HI = 1.5
        const val P90_FACTOR = 1.5
        const val MAX_NETS = 12
        private const val IDX = "qidx"

        /** Pure rule. [samples] are successful times in ms. */
        fun timeout(base: Long, samples: List<Long>, lastRaceSuccesses: Int? = null): Long {
            // The previous race on this network found nothing: the line is bad, give the probes the full base time.
            if (lastRaceSuccesses == 0) return base
            if (samples.size < MIN_SAMPLES) return base
            val p90 = Quantiles.of(samples, 0.9) ?: return base
            val raw = (p90 * P90_FACTOR).toLong()
            return raw.coerceIn((base * LO).toLong(), (base * HI).toLong())
        }

        val shared: AdaptiveTimeouts by lazy { AdaptiveTimeouts(MmkvKV) }
    }

    private fun key(net: String, series: String) = "q|$net|$series"

    @Synchronized
    fun samples(net: String, series: String, now: Long = System.currentTimeMillis()): List<Long> {
        val raw = kv.get(key(net, series)) ?: return emptyList()
        val head = raw.substringBefore('|').toLongOrNull() ?: return emptyList()
        if (now - head > STALE_MS) return emptyList()
        return raw.substringAfter('|').split(',').mapNotNull { it.toLongOrNull() }
    }

    @Synchronized
    fun add(net: String, series: String, valueMs: Long, now: Long = System.currentTimeMillis()) {
        if (valueMs <= 0 || net == "unknown") return
        val cur = samples(net, series, now).toMutableList()
        cur.add(valueMs)
        while (cur.size > WINDOW) cur.removeAt(0)
        kv.put(key(net, series), "$now|" + cur.joinToString(","))
        touch(net)
    }

    /** Remembers which networks have data and drops the oldest beyond [MAX_NETS]. */
    private fun touch(net: String) {
        val idx = (kv.get(IDX) ?: "").split(';').filter { it.isNotEmpty() && it != net }.toMutableList()
        idx.add(net)
        while (idx.size > MAX_NETS) {
            val old = idx.removeAt(0)
            listOf("tcp", "probe", "race").forEach { kv.remove(key(old, it)) }
        }
        kv.put(IDX, idx.joinToString(";"))
    }

    /** Remembers how many configs the last race on [net] verified (0 = a bad line: the next race uses base timeouts). */
    @Synchronized
    fun recordRace(net: String, successes: Int, now: Long = System.currentTimeMillis()) {
        if (net == "unknown") return
        kv.put(key(net, "race"), "$now|${successes.coerceAtLeast(0)}")
        touch(net)
    }

    /** Successes of the last race on [net], or null when unknown or stale. */
    @Synchronized
    fun lastRaceSuccesses(net: String, now: Long = System.currentTimeMillis()): Int? {
        val raw = kv.get(key(net, "race")) ?: return null
        val at = raw.substringBefore('|').toLongOrNull() ?: return null
        if (now - at > STALE_MS) return null
        return raw.substringAfter('|').toIntOrNull()
    }

    fun timeoutFor(net: String, series: String, base: Long, now: Long = System.currentTimeMillis()): Long =
        timeout(base, samples(net, series, now), lastRaceSuccesses(net, now))
}

/** Call-site helpers: never throw, and "off" or "failure" means the base constant. */
object Timeouts {
    fun tcpMs(net: String, base: Int): Int = try {
        if (!Brain.timeoutsOn()) base else AdaptiveTimeouts.shared.timeoutFor(net, "tcp", base.toLong()).toInt()
    } catch (_: Throwable) { base }

    fun probeMs(net: String, base: Long): Long = try {
        if (!Brain.timeoutsOn()) base else AdaptiveTimeouts.shared.timeoutFor(net, "probe", base)
    } catch (_: Throwable) { base }

    fun recordRace(net: String, successes: Int) { try { if (Brain.timeoutsOn()) AdaptiveTimeouts.shared.recordRace(net, successes) } catch (_: Throwable) {} }
    fun recordTcp(net: String, ms: Long) { try { if (Brain.timeoutsOn()) AdaptiveTimeouts.shared.add(net, "tcp", ms) } catch (_: Throwable) {} }
    fun recordProbe(net: String, ms: Long) { try { if (Brain.timeoutsOn()) AdaptiveTimeouts.shared.add(net, "probe", ms) } catch (_: Throwable) {} }
}
