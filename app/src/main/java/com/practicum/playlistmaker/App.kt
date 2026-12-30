package com.practicum.playlistmaker

import android.annotation.SuppressLint
import android.app.Application
import com.practicum.playlistmaker.presentation.utils.applyTheme

class App : Application() {

    companion object {
        lateinit var instance: App
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        applyTheme(Creator.provideSettingsInteractor().isDarkTheme())
    }
}