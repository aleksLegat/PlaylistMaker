package com.practicum.playlistmaker.data.dto

open class Request

data class SearchRequest(
    val entity: String,
    val term: String
) : Request()
