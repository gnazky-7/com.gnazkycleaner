package com.gnazkycleaner.utils

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build

object LocaleManager {

    private const val PREFS_NAME = "gnazky_settings"
    private const val KEY_LOCALE = "selected_locale"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun currentLocale(): String {
        val ctx = AppContextHolder.context ?: return "en"
        return prefs(ctx).getString(KEY_LOCALE, "en") ?: "en"
    }

    fun setLocale(locale: String, context: Context?) {
        val ctx = context ?: AppContextHolder.context ?: return
        prefs(ctx).edit().putString(KEY_LOCALE, locale).apply()
        applyLocale(ctx, locale)
    }

    fun applyLocale(context: Context, locale: String) {
        val newLocale = java.util.Locale.forLanguageTag(locale)
        val resources = context.resources
        val configuration = Configuration(resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(newLocale)
            context.createConfigurationContext(configuration)
        } else {
            configuration.locale = newLocale
            resources.updateConfiguration(configuration, resources.displayMetrics)
        }
    }
}

// Holds a static application context so utility objects can call Context-dependent APIs.
object AppContextHolder {
    var context: Context? = null
}
