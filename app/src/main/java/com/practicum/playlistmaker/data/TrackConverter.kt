package com.practicum.playlistmaker.data

import com.google.gson.Gson
import com.practicum.playlistmaker.domain.models.Track

object TrackConverter {
    fun fromJson(json: String?): Track? = runCatching {
        Gson().fromJson(json, Track::class.java)
    }.getOrNull()
}