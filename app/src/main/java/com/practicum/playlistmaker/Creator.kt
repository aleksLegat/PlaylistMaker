package com.practicum.playlistmaker

import com.practicum.playlistmaker.data.PlayerInteractorImpl
import com.practicum.playlistmaker.data.SearchHistoryInteractorImpl
import com.practicum.playlistmaker.data.SettingsRepositoryImpl
import com.practicum.playlistmaker.data.TracksRepositoryImpl
import com.practicum.playlistmaker.data.network.RetrofitNetworkClient
import com.practicum.playlistmaker.data.shared.Prefs
import com.practicum.playlistmaker.domain.api.PlayerInteractor
import com.practicum.playlistmaker.domain.api.SearchHistoryInteractor
import com.practicum.playlistmaker.domain.api.SettingsRepository
import com.practicum.playlistmaker.domain.impl.TracksInteractorImpl
import com.practicum.playlistmaker.domain.api.TracksInteractor

object Creator {
    private val prefs by lazy { Prefs.get() }
    private val networkClient = RetrofitNetworkClient()
    private val tracksRepository = TracksRepositoryImpl(networkClient)
    private val settingsRepository by lazy { SettingsRepositoryImpl(prefs) }

    fun provideTracksInteractor(): TracksInteractor {
        return TracksInteractorImpl(tracksRepository)
    }

    fun provideSearchHistoryInteractor(): SearchHistoryInteractor {
        return SearchHistoryInteractorImpl(prefs)
    }

    fun createPlayer(): PlayerInteractor {
        return PlayerInteractorImpl()
    }

    fun createSettingsRepository(): SettingsRepository = settingsRepository
}