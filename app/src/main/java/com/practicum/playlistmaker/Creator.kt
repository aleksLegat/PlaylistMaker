package com.practicum.playlistmaker

import com.practicum.playlistmaker.domain.impl.PlayerInteractorImpl
import com.practicum.playlistmaker.data.SearchHistoryRepositoryImpl
import com.practicum.playlistmaker.domain.impl.SearchHistoryInteractorImpl
import com.practicum.playlistmaker.data.SettingsRepositoryImpl
import com.practicum.playlistmaker.data.TrackConverter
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
    private val tracksRepository = TracksRepositoryImpl(networkClient, TrackConverter)
    private val searchHistoryRepository = SearchHistoryRepositoryImpl(prefs, TrackConverter)
    private val settingsRepository by lazy { SettingsRepositoryImpl(prefs) }

    fun provideTracksInteractor(): TracksInteractor {
        return TracksInteractorImpl(tracksRepository)
    }

    fun provideSearchHistoryInteractor(): SearchHistoryInteractor {
        return SearchHistoryInteractorImpl(searchHistoryRepository)
    }

    fun createPlayer(): PlayerInteractor {
        return PlayerInteractorImpl()
    }

    fun createSettingsRepository(): SettingsRepository = settingsRepository
}