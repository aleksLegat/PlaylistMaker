package com.practicum.playlistmaker.data

import android.content.SharedPreferences
import androidx.core.content.edit
import com.practicum.playlistmaker.domain.api.SettingsRepository

class SettingsRepositoryImpl(private val prefs: SharedPreferences) : SettingsRepository {
    private companion object {
        private const val DARK_THEME_STATUS = "dark_theme_status"
    }

    override fun isDarkTheme(): Boolean = prefs.getBoolean(DARK_THEME_STATUS, false)
    override fun switchTheme(darkTheme: Boolean) {
        prefs.edit { putBoolean(DARK_THEME_STATUS, darkTheme) }
    }
}