package com.practicum.playlistmaker.domain.impl

import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import com.practicum.playlistmaker.domain.api.PlayerInteractor

class PlayerInteractorImpl : PlayerInteractor {

    private companion object {
        private const val TIMER_DELAY = 300L
    }
    private val mediaPlayer = MediaPlayer()
    private val handler = Handler(Looper.getMainLooper())
    private var timerCallback: ((Int) -> Unit)? = null

    private var timerRunnable = object : Runnable {
        override fun run() {
            timerCallback?.invoke(mediaPlayer.currentPosition)
            handler.postDelayed(this, TIMER_DELAY)
        }
    }

    override fun prepare(
        url: String,
        onPrepared: () -> Unit,
        onCompletion: () -> Unit,
        onProgress: (Int) -> Unit,
        onError: () -> Unit
    ) {
        try {
            mediaPlayer.setDataSource(url)
            mediaPlayer.prepareAsync()
        } catch (e: Exception) {
            onError.invoke()
        }
        mediaPlayer.setOnPreparedListener { onPrepared() }
        mediaPlayer.setOnCompletionListener {
            handler.removeCallbacks(timerRunnable)
            onCompletion()
        }
        timerCallback = onProgress
    }

    override fun start() {
        mediaPlayer.start()
        handler.postDelayed(timerRunnable, TIMER_DELAY)
    }

    override fun pause() {
        mediaPlayer.pause()
        handler.removeCallbacks(timerRunnable)
    }

    override fun release() {
        handler.removeCallbacks(timerRunnable)
        mediaPlayer.release()
    }
}