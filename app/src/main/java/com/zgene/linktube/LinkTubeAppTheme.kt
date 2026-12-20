package com.zgene.linktube

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Shared LinkTube appearance preference. Every top-level screen reads from this palette
 * so changing White/Black in Settings applies app-wide and survives process restarts.
 */
internal object LinkTubeAppTheme {
    private const val PREFERENCES = "linktube_settings"
    private const val DARK_KEY = "settings_dark_theme"

    var isDark by mutableStateOf(false)
        private set

    fun load(context: Context) {
        isDark = context.applicationContext
            .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getBoolean(DARK_KEY, false)
    }

    fun setDark(context: Context, dark: Boolean) {
        isDark = dark
        context.applicationContext
            .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(DARK_KEY, dark)
            .apply()
    }

    val background: Color
        get() = if (isDark) Color(0xFF101318) else Color(0xFFF7F8FC)

    val surface: Color
        get() = if (isDark) Color(0xFF1A202B) else Color.White

    val surfaceElevated: Color
        get() = if (isDark) Color(0xFF222B38) else Color.White

    val surfaceMuted: Color
        get() = if (isDark) Color(0xFF263244) else Color(0xFFEEF2F7)

    val text: Color
        get() = if (isDark) Color(0xFFF3F6FB) else Color(0xFF111827)

    val mutedText: Color
        get() = if (isDark) Color(0xFFAAB5C5) else Color(0xFF687386)

    val outline: Color
        get() = if (isDark) Color(0xFF394658) else Color(0xFFE3E8F0)

    val selectedSurface: Color
        get() = if (isDark) Color(0xFF18365F) else Color(0xFFEAF1FF)
}
