package com.practicum.playlistmaker.data

import com.google.gson.Gson
import com.practicum.playlistmaker.data.dto.SearchHistoryDto
import com.practicum.playlistmaker.data.dto.TrackDto
import com.practicum.playlistmaker.domain.models.Track

object TrackConverter {
    fun fromJson(json: String?): Track? = runCatching {
        Gson().fromJson(json, Track::class.java)
    }.getOrNull()

    fun map(trackDto: TrackDto): Track = Track(
        trackId = trackDto.trackId ?: 0,
        trackName = trackDto.trackName ?: "",
        artistName = trackDto.artistName ?: "",
        trackTime = trackDto.trackTime ?: 0,
        artworkUrl = trackDto.artworkUrl ?: "",
        collectionName = trackDto.collectionName ?: "",
        releaseDate = trackDto.releaseDate ?: "",
        primaryGenreName = trackDto.primaryGenreName ?: "",
        country = trackDto.country ?: "",
        previewUrl = trackDto.previewUrl ?: ""
    )

    fun map(searchHistoryDto: SearchHistoryDto): Track = Track(
        trackId = searchHistoryDto.trackId ?: 0,
        trackName = searchHistoryDto.trackName ?: "",
        artistName = searchHistoryDto.artistName ?: "",
        trackTime = searchHistoryDto.trackTime ?: 0,
        artworkUrl = searchHistoryDto.artworkUrl ?: "",
        collectionName = searchHistoryDto.collectionName ?: "",
        releaseDate = searchHistoryDto.releaseDate ?: "",
        primaryGenreName = searchHistoryDto.primaryGenreName ?: "",
        country = searchHistoryDto.country ?: "",
        previewUrl = searchHistoryDto.previewUrl ?: ""
    )

    fun toNetworkDto(track: Track): TrackDto = TrackDto(
        trackId = track.trackId,
        trackName = track.trackName,
        artistName = track.artistName,
        trackTime = track.trackTime,
        artworkUrl = track.artworkUrl,
        collectionName = track.collectionName,
        releaseDate = track.releaseDate,
        primaryGenreName = track.primaryGenreName,
        country = track.country,
        previewUrl = track.previewUrl
    )

    fun toSearchHistoryDto(track: Track): SearchHistoryDto = SearchHistoryDto(
        trackId = track.trackId,
        trackName = track.trackName,
        artistName = track.artistName,
        trackTime = track.trackTime,
        artworkUrl = track.artworkUrl,
        collectionName = track.collectionName,
        releaseDate = track.releaseDate,
        primaryGenreName = track.primaryGenreName,
        country = track.country,
        previewUrl = track.previewUrl
    )
}