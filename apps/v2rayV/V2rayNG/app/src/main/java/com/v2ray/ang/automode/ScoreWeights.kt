package com.v2ray.ang.automode

import com.tencent.mmkv.MMKV
import kotlin.math.exp
import kotlin.math.ln

/**
 * Every tunable number of the candidate-ordering model lives here and nowhere else, so the
 * whole thing can be refit from logged outcomes by editing one object.
 *
 *   z = w0 + w1*logit(mu_s) + w2*logit(mu_t) + w3*D + w4*f_fa + w5*f_div
 *         + w6*f_fresh + w7*f_proto + w8*f_seen + w9*f_host
 *   P(works) = sigmoid(z)
 */
object ScoreWeights {
    /** Index order matches [ConfigFeatures.toArray]. */
    // Lab round 1 (964 configs, Iranian line): sub posterior, protocol tier and position in
    // the sub carry signal; Persian names, name diversity, CDN-vs-IP and duplicate count do
    // not, so their weights sit near zero (0.02) until phone data says otherwise.
    val DEFAULT = doubleArrayOf(-3.0, 1.2, 0.5, 0.02, 0.02, 0.02, 0.3, 1.0, 0.02, 0.02, 0.6)

    /** Weight of the inverse real delay among non-suspect passers (lower delay works more). */
    const val DELAY_WEIGHT = 0.25

    /** Pseudo-observations behind the Beta built from P(works). */
    const val PRIOR_K = 6.0

    /** Share of slots handed out uniformly at random so the model keeps meeting new things. */
    const val EXPLORE_SHARE = 0.20

    /** Online-learning step; small because one connect result is one noisy bit. */
    const val LEARNING_RATE = 0.05
    const val L2 = 0.01

    /** Retirement of subscriptions whose content stopped changing. */
    const val RETIRE_AFTER_H = 42L
    const val GRANT_H = 24L
    const val RETIRED_RECHECK_H = 6L
    const val FRESH_FLOOR = 0.3

    /** Ping is a tiebreak only for suspect/implausible values; see DELAY_WEIGHT for passers. */
    const val PING_TIEBREAK = 0.03

    private const val KEY = "W"
    private val storage by lazy { MMKV.mmkvWithID("AUTO_MODE_SCORE", MMKV.MULTI_PROCESS_MODE) }

    @Volatile
    private var live: DoubleArray? = null

    fun current(): DoubleArray {
        live?.let { return it }
        synchronized(this) {
            live?.let { return it }
            val loaded = try {
                storage.decodeString(KEY)?.split(",")?.map { it.toDouble() }?.toDoubleArray()
            } catch (_: Exception) {
                null
            }
            val w = if (loaded != null && loaded.size == DEFAULT.size) loaded else DEFAULT.copyOf()
            live = w
            return w
        }
    }

    @Synchronized
    fun reset() = update(DEFAULT.copyOf())

    @Synchronized
    fun update(w: DoubleArray) {
        live = w
        try {
            storage.encode(KEY, w.joinToString(","))
        } catch (_: Exception) {
        }
    }
}

data class ConfigFeatures(
    val muSource: Double,
    val muTemplate: Double,
    val nameD: Double,
    val persian: Double,
    val subDiversity: Double,
    val fresh: Double,
    val proto: Double,
    val seen: Double,
    val host: Double,
    val subPosition: Double = 0.5,
) {
    fun toArray(): DoubleArray = doubleArrayOf(
        1.0, logit(muSource), logit(muTemplate), nameD, persian, subDiversity, fresh, proto, seen, host, subPosition,
    )

    companion object {
        /** 1.0 for the first config of a sub, 0.0 for the last (first third works 3.4%, last 0.6%). */
        fun subPositionScore(index: Int, size: Int): Double =
            if (size <= 1) 0.5 else 1.0 - index.toDouble() / (size - 1)

        /** Protocol tier from lab round 1: ss > grpc-any > vless > vmess > trojan. */
        fun protoTier(type: com.v2ray.ang.enums.EConfigType?, network: String?): Double {
            if (type == com.v2ray.ang.enums.EConfigType.SHADOWSOCKS) return 1.0
            if (network?.lowercase() == "grpc") return 0.8
            return when (type) {
                com.v2ray.ang.enums.EConfigType.VLESS -> 0.4
                com.v2ray.ang.enums.EConfigType.VMESS -> 0.3
                com.v2ray.ang.enums.EConfigType.TROJAN -> 0.0
                else -> 0.35
            }
        }

        fun logit(p: Double): Double {
            val c = p.coerceIn(0.02, 0.98)
            return ln(c / (1 - c))
        }
    }
}

object ConfigScorer {
    fun sigmoid(z: Double): Double = 1.0 / (1.0 + exp(-z))

    fun pWorks(f: ConfigFeatures, w: DoubleArray = ScoreWeights.current()): Double {
        val x = f.toArray()
        var z = 0.0
        for (i in x.indices) z += w[i] * x[i]
        return sigmoid(z)
    }

    /**
     * Thompson draw from Beta(1+K*P, 1+K*(1-P)); [explore] in 0..1 is a uniform random
     * number, and the lowest [ScoreWeights.EXPLORE_SHARE] of it replaces the draw by a
     * coin so unseen shapes still get slots.
     */
    fun draw(p: Double, explore: Double): Double {
        if (explore < ScoreWeights.EXPLORE_SHARE) return java.util.concurrent.ThreadLocalRandom.current().nextDouble()
        val k = ScoreWeights.PRIOR_K
        return BetaSampler.sample(1 + k * p, 1 + k * (1 - p))
    }

    /** One logistic-regression step on a real outcome (verified = true). */
    fun learn(f: ConfigFeatures, success: Boolean) {
        val w = ScoreWeights.current().copyOf()
        val x = f.toArray()
        val p = pWorks(f, w)
        val err = (if (success) 1.0 else 0.0) - p
        for (i in w.indices) {
            w[i] = (w[i] + ScoreWeights.LEARNING_RATE * (err * x[i] - ScoreWeights.L2 * w[i])).coerceIn(-6.0, 6.0)
        }
        ScoreWeights.update(w)
        android.util.Log.i("V2rayV-AI", "weights update ok=$success p=${"%.2f".format(p)}")
    }
}
