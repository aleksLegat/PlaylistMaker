package com.practicum.playlistmaker.domain.impl

import com.practicum.playlistmaker.domain.api.SearchHistoryInteractor
import com.practicum.playlistmaker.domain.api.SearchHistoryRepository
import com.practicum.playlistmaker.domain.models.Track

class SearchHistoryInteractorImpl(
    private val repository: SearchHistoryRepository
) : SearchHistoryInteractor {

    private companion object {
        private const val MAX_HISTORY_SIZE = 10
    }

    override fun getHistory(): List<Track> = repository.getHistory()

    override fun addTrack(track: Track) {
        val newHistory = (listOf(track) + repository.getHistory().filterNot { track.trackId == it.trackId }).take(MAX_HISTORY_SIZE)
        repository.saveHistory(newHistory)
    }

    override fun clearHistory() { repository.clearHistory() }
}