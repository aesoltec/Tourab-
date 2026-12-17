package com.example.ui.theme

import android.content.Context

object ThemePreferences {
  private const val PREFS_NAME = "geomancie_theme_prefs"
  private const val KEY_DARK_MYSTIC = "is_dark_mystic_theme"

  fun isDarkMysticTheme(context: Context): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getBoolean(KEY_DARK_MYSTIC, true)
  }

  fun setDarkMysticTheme(context: Context, enabled: Boolean) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putBoolean(KEY_DARK_MYSTIC, enabled).apply()
  }
}
