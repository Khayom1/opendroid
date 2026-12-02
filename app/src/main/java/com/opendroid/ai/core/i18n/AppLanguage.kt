package com.opendroid.ai.core.i18n

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Stores the language selected inside OpenDroid and applies it independently
 * from the device language. Supported values: en, ru and tg.
 */
object AppLanguage {
    private const val PREFS = "opendroid_language"
    private const val KEY_LANGUAGE = "selected_language"
    const val ENGLISH = "en"
    const val RUSSIAN = "ru"
    const val TAJIK = "tg"

    fun current(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
            ?.takeIf { it in setOf(ENGLISH, RUSSIAN, TAJIK) }
            ?: deviceDefault(context)

    fun set(context: Context, language: String): Boolean {
        if (language !in setOf(ENGLISH, RUSSIAN, TAJIK)) return false
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_LANGUAGE, language).commit()
    }

    fun wrap(context: Context): Context {
        val locale = Locale.forLanguageTag(current(context))
        Locale.setDefault(locale)
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }

    private fun deviceDefault(context: Context): String {
        val tag = context.resources.configuration.locales[0].language
        return when (tag) {
            RUSSIAN -> RUSSIAN
            TAJIK -> TAJIK
            else -> ENGLISH
        }
    }
}
