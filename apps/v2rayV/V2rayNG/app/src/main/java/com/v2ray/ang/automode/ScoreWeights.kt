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
    // Lab rounds 1-7 refit (23 Dec; logistic on WORKS, ridge, base protocol hysteria2 = 0).
    // Order: bias, logit(sub post), logit(template), nameD, persian, subDiv, fresh,
    //        ss, vless, vmess, trojan, grpc, seen, host, subPosition, stability.
    // The lab z-scored the numeric features: sub posterior is already a logit; position in the
    // sub (1.0 = first, SD 0.289 when uniform) is rescaled as lab_w_late / 0.289 with the sign
    // flipped; stability is (score - 0.5) / 0.25. Bias, template, name and fresh terms were not
    // refit and keep their old values. Inverse TCP delay is only known after a probe, so it
    // stays in the post-probe score (DELAY_WEIGHT), not here.
    /** Configs with stability observations: lab "with history" fit. */
    val DEFAULT_HISTORY = doubleArrayOf(
        -3.0, 0.43, 0.5, 0.02, 0.02, 0.02, 0.3,
        1.20, 0.00, -0.02, -1.16, 0.82, 0.02, 0.02, 1.39, 1.22,
    )

    /** Configs never seen by the stability learner: lab "cold start" fit (no stability term). */
    val DEFAULT_COLD = doubleArrayOf(
        -3.0, 0.56, 0.5, 0.02, 0.02, 0.02, 0.3,
        1.48, 0.01, -0.11, -1.31, 1.00, 0.02, 0.02, 3.19, 0.0,
    )

    val DEFAULT get() = DEFAULT_HISTORY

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

    private const val KEY_HISTORY = "WH2"
    private const val KEY_COLD = "WC2"
    private val storage by lazy { MMKV.mmkvWithID("AUTO_MODE_SCORE", MMKV.MULTI_PROCESS_MODE) }

    @Volatile
    private var liveHistory: DoubleArray? = null
    @Volatile
    private var liveCold: DoubleArray? = null

    /** Weight set for a config: [cold] = it has no stability observations. */
    fun current(cold: Boolean = false): DoubleArray {
        (if (cold) liveCold else liveHistory)?.let { return it }
        synchronized(this) {
            (if (cold) liveCold else liveHistory)?.let { return it }
            val def = if (cold) DEFAULT_COLD else DEFAULT_HISTORY
            val loaded = try {
                storage.decodeString(if (cold) KEY_COLD else KEY_HISTORY)?.split(",")?.map { it.toDouble() }?.toDoubleArray()
            } catch (_: Exception) {
                null
            }
            val w = if (loaded != null && loaded.size == def.size) loaded else def.copyOf()
            if (cold) liveCold = w else liveHistory = w
            return w
        }
    }

    @Synchronized
    fun reset() {
        update(DEFAULT_HISTORY.copyOf(), false)
        update(DEFAULT_COLD.copyOf(), true)
    }

    @Synchronized
    fun update(w: DoubleArray, cold: Boolean = false) {
        if (cold) liveCold = w else liveHistory = w
        try {
            storage.encode(if (cold) KEY_COLD else KEY_HISTORY, w.joinToString(","))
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
    /** See [protoCode]. */
    val protoCode: Int,
    val seen: Double,
    val host: Double,
    val subPosition: Double = 0.5,
    val grpc: Boolean = false,
    /** Stability score (0..1) of this exact config; meaningful only when [hasHistory]. */
    val stability: Double = 0.5,
    /** True when the stability learner has observations for this config: picks the weight set. */
    val hasHistory: Boolean = false,
) {
    fun toArray(): DoubleArray = doubleArrayOf(
        1.0, logit(muSource), logit(muTemplate), nameD, persian, subDiversity, fresh,
        if (protoCode == PROTO_SS) 1.0 else 0.0,
        if (protoCode == PROTO_VLESS) 1.0 else 0.0,
        if (protoCode == PROTO_VMESS) 1.0 else 0.0,
        if (protoCode == PROTO_TROJAN) 1.0 else 0.0,
        if (grpc) 1.0 else 0.0,
        seen, host, subPosition,
        if (hasHistory) ((stability - 0.5) / 0.25).coerceIn(-2.0, 2.0) else 0.0,
    )

    companion object {
        /** 1.0 for the first config of a sub, 0.0 for the last (first third works 3.4%, last 0.6%). */
        fun subPositionScore(index: Int, size: Int): Double =
            if (size <= 1) 0.5 else 1.0 - index.toDouble() / (size - 1)

        const val PROTO_OTHER = 0 // hysteria2 and the rest: the refit's base level
        const val PROTO_SS = 1
        const val PROTO_VLESS = 2
        const val PROTO_VMESS = 3
        const val PROTO_TROJAN = 4

        fun protoCode(type: com.v2ray.ang.enums.EConfigType?): Int = when (type) {
            com.v2ray.ang.enums.EConfigType.SHADOWSOCKS -> PROTO_SS
            com.v2ray.ang.enums.EConfigType.VLESS -> PROTO_VLESS
            com.v2ray.ang.enums.EConfigType.VMESS -> PROTO_VMESS
            com.v2ray.ang.enums.EConfigType.TROJAN -> PROTO_TROJAN
            else -> PROTO_OTHER
        }

        fun isGrpc(network: String?): Boolean = network?.lowercase() == "grpc"

        fun logit(p: Double): Double {
            val c = p.coerceIn(0.02, 0.98)
            return ln(c / (1 - c))
        }
    }
}

object ConfigScorer {
    fun sigmoid(z: Double): Double = 1.0 / (1.0 + exp(-z))

    fun pWorks(f: ConfigFeatures, w: DoubleArray = ScoreWeights.current(!f.hasHistory)): Double {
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
        val cold = !f.hasHistory
        val w = ScoreWeights.current(cold).copyOf()
        val x = f.toArray()
        val p = pWorks(f, w)
        val err = (if (success) 1.0 else 0.0) - p
        for (i in w.indices) {
            w[i] = (w[i] + ScoreWeights.LEARNING_RATE * (err * x[i] - ScoreWeights.L2 * w[i])).coerceIn(-6.0, 6.0)
        }
        ScoreWeights.update(w, cold)
        android.util.Log.i("V2rayV-AI", "weights update ok=$success p=${"%.2f".format(p)}")
    }
}
