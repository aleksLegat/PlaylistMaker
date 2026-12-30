package com.practicum.playlistmaker.domain.api

interface PlayerInteractor {
    fun prepare(
        url: String,
        onPrepared: () -> Unit,
        onCompletion: () -> Unit,
        onProgress: (Int) -> Unit,
        onError: () -> Unit
    )
    fun start()
    fun pause()
    fun release()
}