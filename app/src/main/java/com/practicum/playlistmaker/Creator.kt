package com.practicum.playlistmaker

import android.content.Context
import com.practicum.playlistmaker.data.ExternalNavigatorImpl
import com.practicum.playlistmaker.domain.impl.PlayerInteractorImpl
import com.practicum.playlistmaker.data.SearchHistoryRepositoryImpl
import com.practicum.playlistmaker.domain.impl.SearchHistoryInteractorImpl
import com.practicum.playlistmaker.data.SettingsRepositoryImpl
import com.practicum.playlistmaker.data.TrackConverter
import com.practicum.playlistmaker.data.TracksRepositoryImpl
import com.practicum.playlistmaker.data.network.RetrofitNetworkClient
import com.practicum.playlistmaker.data.shared.Prefs
import com.practicum.playlistmaker.domain.api.ExternalAppInteractor
import com.practicum.playlistmaker.domain.api.PlayerInteractor
import com.practicum.playlistmaker.domain.api.SearchHistoryInteractor
import com.practicum.playlistmaker.domain.api.SettingsInteractor
import com.practicum.playlistmaker.domain.api.SettingsRepository
import com.practicum.playlistmaker.domain.impl.TracksInteractorImpl
import com.practicum.playlistmaker.domain.api.TracksInteractor
import com.practicum.playlistmaker.domain.impl.ExternalAppInteractorImpl
import com.practicum.playlistmaker.domain.impl.SettingsInteractorImpl


object Creator {

    private val prefs by lazy { Prefs.get() }
    private val networkClient by lazy { RetrofitNetworkClient() }
    private val tracksRepository by lazy { TracksRepositoryImpl(networkClient, TrackConverter) }
    private val searchHistoryRepository by lazy { SearchHistoryRepositoryImpl(prefs, TrackConverter) }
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

    fun provideExternalAppInteractor(context: Context): ExternalAppInteractor {
        val externalNavigator = ExternalNavigatorImpl(context)
        return ExternalAppInteractorImpl(externalNavigator)
    }

    fun provideSettingsInteractor(): SettingsInteractor {
        return SettingsInteractorImpl(settingsRepository)
    }
}