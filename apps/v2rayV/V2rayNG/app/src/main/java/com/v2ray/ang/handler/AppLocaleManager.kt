package com.v2ray.ang.handler

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.LocaleManagerCompat
import androidx.core.os.LocaleListCompat
import java.util.Locale

/** The app is English and left-to-right on every phone, whatever language the phone or an older version was set to. */
object AppLocaleManager {
    fun initialize(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val manager = context.getSystemService(LocaleManager::class.java)
            val english = LocaleList(Locale.ENGLISH)
            if (manager.applicationLocales != english) manager.applicationLocales = english
        } else {
            val english = LocaleListCompat.create(Locale.ENGLISH)
            if (LocaleManagerCompat.getApplicationLocales(context) != english) {
                AppCompatDelegate.setApplicationLocales(english)
            }
        }
    }

    /** A context for resource access outside AppCompatActivity. */
    fun localizedContext(context: Context): Context {
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(Locale.ENGLISH)
        return context.createConfigurationContext(configuration)
    }
}
