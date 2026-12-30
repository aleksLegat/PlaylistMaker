package com.practicum.playlistmaker.presentation.utils

import androidx.appcompat.app.AppCompatDelegate

fun applyTheme(darkTheme: Boolean) {
    AppCompatDelegate.setDefaultNightMode(
        if (darkTheme) AppCompatDelegate.MODE_NIGHT_YES
        else AppCompatDelegate.MODE_NIGHT_NO
    )
}