package com.practicum.playlistmaker.data

import com.practicum.playlistmaker.data.dto.Request
import com.practicum.playlistmaker.data.dto.Response

interface NetworkClient {
    fun doRequest(dto: Request): Response
}