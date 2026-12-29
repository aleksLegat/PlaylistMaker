package com.practicum.playlistmaker.data

import com.practicum.playlistmaker.data.dto.SearchRequest
import com.practicum.playlistmaker.data.dto.TracksResponse
import com.practicum.playlistmaker.data.dto.toDomain
import com.practicum.playlistmaker.domain.api.TracksRepository
import com.practicum.playlistmaker.domain.models.Track

class TracksRepositoryImpl(private val networkClient: NetworkClient) : TracksRepository {
    override fun searchSongs(expression: String): List<Track>? {
        val response = networkClient.doRequest(SearchRequest("song", expression))
        return if (response.resultCode == 200)
            (response as TracksResponse).results.map { it.toDomain() }
        else null
    }
}