package com.v2ray.ang.automode.brain

import kotlin.math.pow

/**
 * #26 contextual features. The existing per-network posterior ([com.v2ray.ang.automode.AutoModeHistory])
 * stays the GLOBAL stat. This book keeps a second, narrower posterior per
 * (network type + carrier/SSID hash + 6 h hour bucket, config). When a context has fewer than [MIN_N]
 * observations of a config the answer is exactly the global posterior; above it the context posterior
 * is blended in with a weight that starts at 0 and never exceeds [MAX_W]. Pure on-device counts.
 */
class ContextBook(private val kv: KV) {
    /** One config's evidence in one context. */
    data class Rec(val guid: String, val alpha: Double, val beta: Double, val at: Long)

    companion object {
        const val MIN_N = 6.0
        const val MAX_W = 0.5
        const val HALF_LIFE_MS = 72.0 * 3600_000
        const val KEEP = 40
        const val MAX_CTX = 24
        private const val IDX = "cidx"

        /** Evidence count of a posterior (alpha + beta - 2 for the Beta(1,1) prior). */
        fun evidence(alpha: Double, beta: Double): Double = (alpha + beta - 2.0).coerceAtLeast(0.0)

        /** Pure blend weight: 0 below [MIN_N] evidence, rising to [MAX_W] at 3 x [MIN_N]. */
        fun weight(n: Double): Double = if (n < MIN_N) 0.0 else ((n - MIN_N) / (2 * MIN_N)).coerceIn(0.0, 1.0) * MAX_W

        /** Pure blend of the global (a,b) with the context (ca,cb); returns the global one when w = 0. */
        fun blend(a: Double, b: Double, ca: Double, cb: Double): Pair<Double, Double> {
            val w = weight(evidence(ca, cb))
            if (w <= 0.0) return a to b
            return ((1 - w) * a + w * ca) to ((1 - w) * b + w * cb)
        }

        private fun decay(at: Long, now: Long): Double =
            if (at <= 0L) 1.0 else 0.5.pow((now - at).coerceAtLeast(0) / HALF_LIFE_MS)

        private fun encode(rs: List<Rec>) = rs.joinToString(";") { "${it.guid},${"%.3f".format(java.util.Locale.ROOT, it.alpha)},${"%.3f".format(java.util.Locale.ROOT, it.beta)},${it.at}" }

        private fun decode(s: String?): MutableList<Rec> {
            if (s.isNullOrEmpty()) return mutableListOf()
            val out = mutableListOf<Rec>()
            for (p in s.split(';')) {
                val f = p.split(',')
                if (f.size != 4) continue
                val a = f[1].toDoubleOrNull() ?: continue
                val b = f[2].toDoubleOrNull() ?: continue
                val t = f[3].toLongOrNull() ?: continue
                out.add(Rec(f[0], a, b, t))
            }
            return out
        }

        val shared: ContextBook by lazy { ContextBook(MmkvKV) }
    }

    private fun key(ctx: String) = "x|$ctx"

    @Synchronized
    fun get(ctx: String, guid: String): Rec? = decode(kv.get(key(ctx))).firstOrNull { it.guid == guid }

    /** Posterior of [guid] in [ctx] decayed to [now], or null when nothing is stored. */
    @Synchronized
    fun posterior(ctx: String, guid: String, now: Long = System.currentTimeMillis()): Pair<Double, Double>? {
        val r = get(ctx, guid) ?: return null
        val d = decay(r.at, now)
        return (1 + (r.alpha - 1) * d) to (1 + (r.beta - 1) * d)
    }

    @Synchronized
    fun record(ctx: String, guid: String, ok: Boolean, now: Long = System.currentTimeMillis()) {
        if (ctx.startsWith("unknown")) return
        val rs = decode(kv.get(key(ctx)))
        val i = rs.indexOfFirst { it.guid == guid }
        val old = if (i >= 0) rs.removeAt(i) else Rec(guid, 1.0, 1.0, 0L)
        val d = decay(old.at, now)
        var a = 1 + (old.alpha - 1) * d
        var b = 1 + (old.beta - 1) * d
        if (ok) a += 1.0 else b += 1.0
        rs.add(Rec(guid, a, b, now))
        if (rs.size > KEEP) {
            rs.sortByDescending { it.alpha / (it.alpha + it.beta) }
            while (rs.size > KEEP) rs.removeAt(rs.size - 1)
        }
        kv.put(key(ctx), encode(rs))
        val idx = (kv.get(IDX) ?: "").split('\n').filter { it.isNotEmpty() && it != ctx }.toMutableList()
        idx.add(ctx)
        while (idx.size > MAX_CTX) kv.remove(key(idx.removeAt(0)))
        kv.put(IDX, idx.joinToString("\n"))
    }

    /** Global (a,b) blended with the context posterior of [guid]; the global pair unchanged without enough context data. */
    fun adjust(ctx: String, guid: String, a: Double, b: Double, now: Long = System.currentTimeMillis()): Pair<Double, Double> {
        val c = posterior(ctx, guid, now) ?: return a to b
        return blend(a, b, c.first, c.second)
    }
}

/** Call-site helpers: never throw; off or failure = the global posterior untouched. */
object Contextual {
    fun record(networkKey: String, guid: String, ok: Boolean) {
        try { if (Brain.contextOn()) ContextBook.shared.record(NetCtx.contextKey(networkKey), guid, ok) } catch (_: Throwable) {}
    }

    fun adjust(networkKey: String, guid: String, a: Double, b: Double): Pair<Double, Double> = try {
        if (!Brain.contextOn()) a to b else ContextBook.shared.adjust(NetCtx.contextKey(networkKey), guid, a, b)
    } catch (_: Throwable) { a to b }
}
