package com.practicum.playlistmaker.data

import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.practicum.playlistmaker.MAX_HISTORY_SIZE
import com.practicum.playlistmaker.domain.api.SearchHistoryInteractor
import com.practicum.playlistmaker.domain.models.Track

class SearchHistoryInteractorImpl(private val prefs: SharedPreferences) : SearchHistoryInteractor {
    private val gson by lazy { Gson() }
    private val tracksType = object : TypeToken<List<Track>>() {}.type

    private companion object {
        private const val TRACKS_HISTORY = "tracks_history"
    }

    override fun getHistory(): List<Track> {
        val json = prefs.getString(TRACKS_HISTORY, null) ?: return emptyList()
        return try {
            gson.fromJson(json, tracksType) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun addTrack(track: Track) {
        val newHistory = (listOf(track) + getHistory().filterNot { it.trackId == track.trackId }).take(
            MAX_HISTORY_SIZE
        )
        prefs.edit { putString(TRACKS_HISTORY, gson.toJson(newHistory)) }
    }

    override fun clearHistory() {
        prefs.edit { remove(TRACKS_HISTORY) }
    }
}