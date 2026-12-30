package com.practicum.playlistmaker.data

import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.practicum.playlistmaker.data.dto.SearchHistoryDto
import com.practicum.playlistmaker.domain.api.SearchHistoryRepository
import com.practicum.playlistmaker.domain.models.Track

class SearchHistoryRepositoryImpl(
    private val prefs: SharedPreferences,
    private val converter: TrackConverter
): SearchHistoryRepository {

    private companion object {
        private const val TRACKS_HISTORY = "tracks_history"
    }

    private val gson by lazy { Gson() }
    private val tracksType = object : TypeToken<List<SearchHistoryDto>>() {}.type

    override fun getHistory(): List<Track> {
        val json = prefs.getString(TRACKS_HISTORY, null) ?: return emptyList()
        val historyDto = try {
            gson.fromJson<List<SearchHistoryDto>>(json, tracksType) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        return historyDto.map { converter.map(it) }
    }

    override fun saveHistory(tracks: List<Track>) {
        val json = gson.toJson(tracks.map { converter.toSearchHistoryDto(it) })
        prefs.edit { putString(TRACKS_HISTORY, json) }
    }

    override fun clearHistory() {
        prefs.edit { remove(TRACKS_HISTORY) }
    }

}