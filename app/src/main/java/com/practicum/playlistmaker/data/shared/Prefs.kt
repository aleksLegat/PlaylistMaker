package com.practicum.playlistmaker.data.shared

import android.content.Context
import android.content.SharedPreferences
import com.practicum.playlistmaker.App

object Prefs {

    const val PM_PREFERENCES = "playlistmaker_preferences"

    fun get(): SharedPreferences =
        App.instance.getSharedPreferences(PM_PREFERENCES, Context.MODE_PRIVATE)
}