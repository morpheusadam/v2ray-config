package com.v2ray.ang.automode.ai

import com.tencent.mmkv.MMKV
import com.v2ray.ang.automode.BetaSampler
import kotlin.math.pow

/**
 * Learns which configs STAY up, not only which are fast. Per fingerprint a Beta posterior
 * (alpha = 1 + survived checks, beta = 1 + drops) decays toward the prior with a 6 h half-life.
 * The same posterior is kept per sub URL and per feature bucket so a new config inherits a prior.
 */
class StabilityLearner(private val kv: KeyValue? = null) {

    interface KeyValue {
        fun get(key: String): String?
        fun put(key: String, value: String)
    }

    data class Post(var a: Double = 1.0, var b: Double = 1.0, var last: Long = 0, var sessions: Int = 0, var secs: Long = 0)

    private val map = HashMap<String, Post>()

    init {
        kv?.get(KEY)?.let { raw ->
            raw.split('\n').forEach { line ->
                val p = line.split('\t')
                if (p.size == 6) map[p[0]] = Post(p[1].toDouble(), p[2].toDouble(), p[3].toLong(), p[4].toInt(), p[5].toLong())
            }
        }
    }

    private fun decayed(k: String, now: Long): Post {
        val p = map[k] ?: return Post()
        val f = if (p.last == 0L) 1.0 else 0.5.pow((now - p.last).coerceAtLeast(0) / HALF_LIFE_MS)
        return Post(1 + (p.a - 1) * f, 1 + (p.b - 1) * f, p.last, p.sessions, p.secs)
    }

    private fun bump(k: String, dA: Double, dB: Double, now: Long) {
        val p = decayed(k, now)
        p.a += dA; p.b += dB; p.last = now
        map[k] = p
    }

    /** One check passed (+1 h, +6 h, +24 h or a periodic good check) for a config in [sub] and [bucket]. */
    @Synchronized
    fun survived(fp: String, sub: String, bucket: String, now: Long = System.currentTimeMillis()) {
        bump("c:$fp", 1.0, 0.0, now); bump("s:$sub", 1.0, 0.0, now); bump("b:$bucket", 1.0, 0.0, now)
        log("survive", fp)
    }

    @Synchronized
    fun dropped(fp: String, sub: String, bucket: String, now: Long = System.currentTimeMillis()) {
        bump("c:$fp", 0.0, 1.0, now); bump("s:$sub", 0.0, 1.0, now); bump("b:$bucket", 0.0, 1.0, now)
        log("drop", fp)
    }

    @Synchronized
    fun session(fp: String, seconds: Long, now: Long = System.currentTimeMillis()) {
        val p = decayed("c:$fp", now)
        p.sessions += 1; p.secs += seconds; p.last = now
        map["c:$fp"] = p
    }

    @Synchronized
    fun mean(key: String, now: Long = System.currentTimeMillis()): Double {
        val p = decayed(key, now); return p.a / (p.a + p.b)
    }

    /** Posterior for the config, with sub/bucket means as pseudo-observations while it has little data. */
    @Synchronized
    fun posterior(fp: String, sub: String, bucket: String, now: Long = System.currentTimeMillis()): Pair<Double, Double> {
        val c = decayed("c:$fp", now)
        val prior = (mean("s:$sub", now) + mean("b:$bucket", now)) / 2.0
        return Pair(c.a + PRIOR_K * (prior - 0.5), c.b + PRIOR_K * (0.5 - prior)).let { (a, b) -> Pair(a.coerceAtLeast(0.5), b.coerceAtLeast(0.5)) }
    }

    /** True when this exact config has real observations (not just the sub/bucket prior). */
    @Synchronized
    fun hasObservations(fp: String, now: Long = System.currentTimeMillis()): Boolean {
        val c = decayed("c:$fp", now); return c.a + c.b - 2.0 >= 0.5
    }

    /** Checks seen for this exact config (stable across re-imports: keyed by fingerprint). */
    @Synchronized
    fun observations(fp: String, now: Long = System.currentTimeMillis()): Double {
        val c = decayed("c:$fp", now); return (c.a + c.b - 2.0).coerceAtLeast(0.0)
    }

    fun score(fp: String, sub: String, bucket: String, now: Long = System.currentTimeMillis()): Double {
        val (a, b) = posterior(fp, sub, bucket, now); return a / (a + b)
    }

    fun draw(fp: String, sub: String, bucket: String, now: Long = System.currentTimeMillis()): Double {
        val (a, b) = posterior(fp, sub, bucket, now); return BetaSampler.sample(a, b)
    }

    /** final = logistic * (0.5 + 0.5 * stability). */
    fun finalScore(logistic: Double, stability: Double): Double = logistic * (0.5 + 0.5 * stability)

    /** Drops config entries older than [maxAgeMs], then keeps only the [maxFp] most recent. Returns how many went. */
    @Synchronized
    fun prune(maxFp: Int = MAX_FP, maxAgeMs: Long = MAX_AGE_MS, now: Long = System.currentTimeMillis()): Int {
        val before = map.size
        map.entries.removeAll { it.key.startsWith("c:") && it.value.last > 0 && now - it.value.last > maxAgeMs }
        val cfg = map.entries.filter { it.key.startsWith("c:") }
        if (cfg.size > maxFp) cfg.sortedBy { it.value.last }.take(cfg.size - maxFp).forEach { map.remove(it.key) }
        return before - map.size
    }

    @Synchronized
    fun save() {
        val n = prune()
        if (n > 0) try { android.util.Log.i("V2rayV-Purge", "stability evicted=$n") } catch (_: Throwable) {}
        kv?.put(KEY, map.entries.sortedByDescending { it.value.last }.take(CAP)
            .joinToString("\n") { (k, p) -> "$k\t${p.a}\t${p.b}\t${p.last}\t${p.sessions}\t${p.secs}" })
    }

    @Synchronized
    fun reset() { map.clear(); save() }

    @Synchronized
    fun stats(prefix: String): Map<String, Double> =
        map.keys.filter { it.startsWith(prefix) }.associate { it.substring(prefix.length) to mean(it) }

    private fun log(what: String, fp: String) {
        try { android.util.Log.i("V2rayV-AI", "stability $what ${fp.take(8)}") } catch (_: Throwable) {}
    }

    companion object {
        const val KEY = "STAB"
        const val MAX_FP = 2000
        const val MAX_AGE_MS = 14L * 24 * 3600_000
        const val HALF_LIFE_MS = 6 * 3600_000.0
        const val PRIOR_K = 4.0
        const val CAP = 600

        val global: StabilityLearner by lazy {
            val mm = MMKV.mmkvWithID("AUTO_MODE_STABILITY", MMKV.MULTI_PROCESS_MODE)
            StabilityLearner(object : KeyValue {
                override fun get(key: String) = mm.decodeString(key)
                override fun put(key: String, value: String) { mm.encode(key, value) }
            })
        }

        fun compact() {
            try {
                val mm = MMKV.mmkvWithID("AUTO_MODE_STABILITY", MMKV.MULTI_PROCESS_MODE)
                mm.trim(); mm.clearMemoryCache()
            } catch (_: Throwable) {}
        }

        fun bucket(protocol: String?, transport: String?, security: String?, port: String?): String =
            "${protocol.orEmpty()}|${transport.orEmpty()}|${security.orEmpty()}|${port.orEmpty()}"
    }
}
