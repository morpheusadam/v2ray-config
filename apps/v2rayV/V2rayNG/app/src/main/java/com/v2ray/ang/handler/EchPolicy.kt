package com.v2ray.ang.handler

/** Opt-in global Encrypted ClientHello (setting off by default). */
object EchPolicy {
    const val PREF = "pref_ech_global"
    const val DOH = "https://1.1.1.1/dns-query"

    /**
     * The echConfigList to use: the profile's own value always wins; otherwise, only when the
     * global switch is on, security is plain "tls" (never reality) and the SNI is a domain, let
     * the core fetch the ECH config over DoH ("sni+https://...").
     */
    fun resolve(enabled: Boolean, profileEch: String?, security: String?, sni: String?, isDomain: Boolean): String? {
        if (!profileEch.isNullOrBlank()) return profileEch
        if (!enabled || security != "tls" || sni.isNullOrBlank() || !isDomain) return null
        return "$sni+$DOH"
    }
}
