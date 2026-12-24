package com.v2ray.ang.handler

/**
 * One-tap preset: Iranian banking / payment apps that refuse to work (or flag the account)
 * when the phone's IP is a foreign VPN exit. When the preset is on, these packages are kept
 * OUTSIDE the tunnel (VpnService.Builder.addDisallowedApplication) and use the normal network.
 *
 * Why a fixed list and not a picker: split tunnelling UI was removed on purpose (it needs
 * QUERY_ALL_PACKAGES, which Play Protect and Play policy dislike). Adding a disallowed package
 * that is not installed throws NameNotFoundException, which the caller ignores per package, so
 * no package query / permission is needed.
 *
 * Source of every id: the "Finance" category of cafebazaar.ir (Iran's main store), checked
 * 2026-12-24 with an HTTP 200 on cafebazaar.ir/app/<id>. Add more only after the same check.
 */
object BypassPreset {
    /** Pref key (MMKV settings, boolean, default false). */
    const val PREF = "pref_bypass_iran_apps"

    val PACKAGES: List<String> = listOf(
        // Banks
        "ir.bmi.bam.nativeweb",                           // Bank Melli (Bam)
        "com.isc.bsinew",                                 // Bank Sepah
        "ir.tejaratbank.tata.mobile.android.tejarat",     // Bank Tejarat
        "ir.karafarinbank.digital.mb",                    // Karafarin
        "com.adpdigital.mbs.ayande",                      // Ayandeh
        "com.farazpardazan.enbank",                       // Eghtesad Novin
        "com.tosan.dara.postbank",                        // Post Bank
        "com.tosan.dara.sarmayeh",                        // Sarmayeh
        "com.tosan.dara.day",                             // Day
        "com.ada.mbank.mehr",                             // Mehr Iran
        "mob.banking.android.pasargad",                   // Pasargad
        "mob.banking.android.resalat",                    // Resalat
        "mob.banking.android.taavon",                     // Taavon
        "mob.banking.android.gardesh",                    // Gardesh
        "com.samanpr.blu",                                // Blu (Saman)
        // Payment / wallets / SEP
        "com.mydigipay.app.android",                      // DigiPay
        "com.sadadpsp.eva",                               // Eva (Sadad)
        "com.sibche.aspardproject.app",                   // Sibche (Asan Pardakht)
        "ir.sep.sesoot",                                  // SEP
        "com.dotin.wepod",                                // Wepod
        "ir.mobillet.app",                                // Mobillet
        "ir.hafhashtad.android780",                       // 780
        "com.ebcom.ewano",                                // Ewano
        "com.etick.mobilemancard",                        // MobileMancard
        // Telecom self-service used for bank SMS / account flows
        "ir.mci.ecareapp",                                // Hamrah Avval
    )

    private val PKG_RE = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

    fun isValidPackage(p: String): Boolean = PKG_RE.matches(p)

    /** The packages to exclude from the tunnel; empty when the preset is off. */
    fun active(enabled: Boolean): List<String> = if (enabled) PACKAGES.filter(::isValidPackage).distinct() else emptyList()
}
