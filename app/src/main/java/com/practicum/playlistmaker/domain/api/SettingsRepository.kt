package com.practicum.playlistmaker.domain.api

interface SettingsRepository {
    fun isDarkTheme(): Boolean
    fun switchTheme(darkTheme: Boolean)
}