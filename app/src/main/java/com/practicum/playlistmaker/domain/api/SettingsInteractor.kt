package com.practicum.playlistmaker.domain.api

interface SettingsInteractor {
    fun isDarkTheme(): Boolean
    fun switchTheme(darkTheme: Boolean)
}