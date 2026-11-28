package com.example.bladebarber.core.locale

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

object AppLanguage {
    private const val PREFERENCES_NAME = "app_language"
    private const val LANGUAGE_TAG_KEY = "language_tag"

    fun wrapBaseContext(context: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return context

        val languageTag = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(LANGUAGE_TAG_KEY, null)
        if (languageTag == null) {
            Locale.setDefault(context.resources.configuration.locales[0])
            return context
        }
        val locale = Locale.forLanguageTag(languageTag)
        val configuration = Configuration(context.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        Locale.setDefault(locale)
        return context.createConfigurationContext(configuration)
    }

    fun currentLanguageTag(context: Context): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context.getSystemService(LocaleManager::class.java)
                .applicationLocales
                .takeIf { it.size() > 0 }
                ?.get(0)
                ?.language
        }
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(LANGUAGE_TAG_KEY, null)
    }

    fun setLanguage(context: Context, languageTag: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales =
                LocaleList.forLanguageTags(languageTag.orEmpty())
            return
        }

        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .apply {
                if (languageTag == null) remove(LANGUAGE_TAG_KEY)
                else putString(LANGUAGE_TAG_KEY, languageTag)
            }
            .apply()
        context.findActivity()?.recreate()
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
