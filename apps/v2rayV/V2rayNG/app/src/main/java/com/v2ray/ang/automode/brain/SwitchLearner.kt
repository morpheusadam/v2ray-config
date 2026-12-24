package com.v2ray.ang.automode.brain

/**
 * #28 learned switch thresholds. From the speed samples the live guard already takes (one per 5 min)
 * it learns how much THIS line's speed naturally swings, per network key:
 *
 *  - a line that swings a lot gets looser "slow" thresholds and a bigger required advantage before a
 *    voluntary switch (less flapping);
 *  - a steady line gets tighter ones (a real drop is caught sooner).
 *
 * Bounds: every factor is within +-30 % of today's constant (the prefer ratio never below 1.05, so a
 * voluntary switch always needs a real gain). Fewer than [MIN_SAMPLES] samples = exactly today's
 * constants. The hysteresis itself (2 strikes, 30 s hold, 6/h cap, SwitchGovernor) is not touched.
 */
class SwitchLearner(private val kv: KV) {
    data class Factors(val gateFactor: Double, val slowFraction: Double, val preferRatio: Double) {
        companion object {
            val DEFAULT = Factors(1.0, BASE_SLOW_FRACTION, BASE_PREFER_RATIO)
        }
    }

    companion object {
        const val BASE_SLOW_FRACTION = 0.25
        const val BASE_PREFER_RATIO = 1.2
        const val WINDOW = 40
        const val MIN_SAMPLES = 12
        const val BAND = 0.30
        const val MIN_PREFER = 1.05
        const val STALE_MS = 7L * 24 * 3600_000
        const val MAX_NETS = 12
        private const val IDX = "sidx"

        /** Pure rule: spread of the samples -> factors. */
        fun factors(kbps: List<Double>): Factors {
            if (kbps.size < MIN_SAMPLES) return Factors.DEFAULT
            val p25 = Quantiles.ofD(kbps, 0.25) ?: return Factors.DEFAULT
            val p50 = Quantiles.ofD(kbps, 0.50) ?: return Factors.DEFAULT
            val p75 = Quantiles.ofD(kbps, 0.75) ?: return Factors.DEFAULT
            if (p50 <= 0.0) return Factors.DEFAULT
            val v = (p75 - p25) / p50 // relative spread: ~0.2 steady, ~1.0 very uneven
            val t = ((v - 0.5) / 0.5).coerceIn(-1.0, 1.0) // -1 steady .. +1 uneven
            // The speed gate may only be LOWERED (0.7..1.0 of today's value): a steady line never makes it stricter.
            val gate = (1.0 - BAND * t).coerceIn(1.0 - BAND, 1.0)
            val slow = (BASE_SLOW_FRACTION * (1.0 - BAND * t)).coerceIn(BASE_SLOW_FRACTION * (1.0 - BAND), BASE_SLOW_FRACTION * (1.0 + BAND))
            val prefer = (BASE_PREFER_RATIO * (1.0 + BAND * t)).coerceIn(MIN_PREFER, BASE_PREFER_RATIO * (1.0 + BAND))
            return Factors(gate, slow, prefer)
        }

        val shared: SwitchLearner by lazy { SwitchLearner(MmkvKV) }
    }

    private fun key(net: String) = "s|$net"

    @Synchronized
    fun samples(net: String, now: Long = System.currentTimeMillis()): List<Double> {
        val raw = kv.get(key(net)) ?: return emptyList()
        val head = raw.substringBefore('|').toLongOrNull() ?: return emptyList()
        if (now - head > STALE_MS) return emptyList()
        return raw.substringAfter('|').split(',').mapNotNull { it.toDoubleOrNull() }
    }

    @Synchronized
    fun add(net: String, kbps: Double, now: Long = System.currentTimeMillis()) {
        if (kbps <= 0.0 || net == "unknown") return
        val cur = samples(net, now).toMutableList()
        cur.add(Math.round(kbps).toDouble())
        while (cur.size > WINDOW) cur.removeAt(0)
        kv.put(key(net), "$now|" + cur.joinToString(",") { it.toLong().toString() })
        val idx = (kv.get(IDX) ?: "").split(';').filter { it.isNotEmpty() && it != net }.toMutableList()
        idx.add(net)
        while (idx.size > MAX_NETS) kv.remove(key(idx.removeAt(0)))
        kv.put(IDX, idx.joinToString(";"))
    }

    fun factorsFor(net: String, now: Long = System.currentTimeMillis()): Factors = factors(samples(net, now))
}

/** Call-site helpers: never throw; off or failure = today's constants. */
object LearnedSwitch {
    fun record(net: String, kbps: Double) {
        try { if (Brain.switchOn()) SwitchLearner.shared.add(net, kbps) } catch (_: Throwable) {}
    }

    fun factors(net: String): SwitchLearner.Factors = try {
        if (!Brain.switchOn()) SwitchLearner.Factors.DEFAULT else SwitchLearner.shared.factorsFor(net)
    } catch (_: Throwable) { SwitchLearner.Factors.DEFAULT }

    /** The live speed gate (KB/s), scaled within 0.7..1.0x of [base] (it may only lower the threshold). A gate of 0 stays 0. */
    fun gateKBps(base: Long, net: String): Long {
        if (base <= 0L) return base
        val f = factors(net).gateFactor
        return Math.round(base * f).coerceIn(Math.round(base * 0.7), base)
    }

    fun slowFraction(net: String): Double = factors(net).slowFraction
    fun preferRatio(net: String): Double = factors(net).preferRatio
}
