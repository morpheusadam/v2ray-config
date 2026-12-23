package com.v2ray.ang.automode.national

/** SIM operator (MCC+MNC) helpers. The carrier is a ranking feature: what survives on one carrier may be dead on another. */
object Carrier {
    private val NAMES = mapOf("43211" to "MCI", "43214" to "MCI", "43235" to "Irancell", "43220" to "Rightel")

    /** "43211" style id from TelephonyManager.simOperator, or "" when unknown/invalid. */
    fun normalize(simOperator: String?): String {
        val d = simOperator.orEmpty().trim()
        return if (d.length in 5..6 && d.all { it in '0'..'9' }) d else ""
    }

    fun isIranian(carrier: String) = carrier.startsWith("432")

    fun name(carrier: String): String = NAMES[carrier] ?: carrier
}
