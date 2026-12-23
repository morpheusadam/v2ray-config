package com.v2ray.ang.automode.national

import android.content.Context
import com.v2ray.ang.handler.MmkvManager

/** Read-only view of the main-screen "National Internet mode" toggle (owned by the UI). */
object NationalMode {
    const val PREF_KEY = "pref_national_mode"

    fun isEnabled(@Suppress("UNUSED_PARAMETER") context: Context): Boolean =
        MmkvManager.decodeSettingsBool(PREF_KEY, false) == true
}
