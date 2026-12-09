package com.example.grabnumberscanner

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object Prefs {
    private const val FILE = "app_settings"
    private const val KEY_LANG = "selected_language"
    private const val KEY_DARK = "dark_mode"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun language(ctx: Context): AppLanguage {
        val code = prefs(ctx).getString(KEY_LANG, "vi")
        return AppLanguage.values().firstOrNull { it.code == code } ?: AppLanguage.VI
    }

    fun setLanguage(ctx: Context, lang: AppLanguage) {
        prefs(ctx).edit().putString(KEY_LANG, lang.code).apply()
        ScanWidgetProvider.refresh(ctx)
    }

    /** Follows the system until the user flips the switch once. */
    fun themeMode(ctx: Context): Int {
        val p = prefs(ctx)
        if (!p.contains(KEY_DARK)) return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        return if (p.getBoolean(KEY_DARK, false)) AppCompatDelegate.MODE_NIGHT_YES
        else AppCompatDelegate.MODE_NIGHT_NO
    }

    fun setDark(ctx: Context, dark: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_DARK, dark).apply()
    }
}
