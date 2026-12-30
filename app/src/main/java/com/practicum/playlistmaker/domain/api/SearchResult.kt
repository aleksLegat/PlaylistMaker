package com.practicum.playlistmaker.domain.api

import com.practicum.playlistmaker.domain.models.ErrorKind

sealed class SearchResult<out T> {
    data class Success<out T>(val data: List<T>) : SearchResult<T>()
    data class Error(val kind: ErrorKind) : SearchResult<Nothing>()
}