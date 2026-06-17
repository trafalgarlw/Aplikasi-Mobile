package com.example.data

import android.content.Context
import android.content.SharedPreferences

class ThemePreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DARK_MODE = "is_dark_mode"
        private const val KEY_USE_SYSTEM = "use_system_theme"
    }

    fun isDarkModeEnabled(defaultSystem: Boolean): Boolean {
        if (prefs.getBoolean(KEY_USE_SYSTEM, true)) {
            return defaultSystem
        }
        return prefs.getBoolean(KEY_DARK_MODE, false)
    }

    fun isUsingSystemTheme(): Boolean {
        return prefs.getBoolean(KEY_USE_SYSTEM, true)
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_DARK_MODE, enabled)
            .putBoolean(KEY_USE_SYSTEM, false)
            .apply()
    }

    fun setUseSystemTheme(useSystem: Boolean) {
        prefs.edit()
            .putBoolean(KEY_USE_SYSTEM, useSystem)
            .apply()
    }
}
