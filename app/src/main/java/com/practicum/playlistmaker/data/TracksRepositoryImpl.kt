package com.practicum.playlistmaker.data

import com.practicum.playlistmaker.data.dto.SearchRequest
import com.practicum.playlistmaker.data.dto.TracksResponse
import com.practicum.playlistmaker.domain.api.SearchResult
import com.practicum.playlistmaker.domain.api.TracksRepository
import com.practicum.playlistmaker.domain.models.ErrorKind
import com.practicum.playlistmaker.domain.models.Track

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    private val converter: TrackConverter
) : TracksRepository {
    override fun searchSongs(expression: String): SearchResult<Track> {
        val response = networkClient.doRequest(SearchRequest("song", expression))
        return when {
            response.resultCode == -1 -> SearchResult.Error(ErrorKind.NO_CONNECTION)
            response is TracksResponse && response.resultCode == 200 ->
                SearchResult.Success(response.results.map { converter.map(it) })
            else -> SearchResult.Error(ErrorKind.SERVER_ERROR)
        }
    }
}