package com.practicum.playlistmaker.presentation.ui

import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.Group
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import android.view.View
import com.practicum.playlistmaker.Creator
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.data.TrackConverter
import com.practicum.playlistmaker.domain.PlayerState
import com.practicum.playlistmaker.domain.models.Track
import com.practicum.playlistmaker.presentation.utils.dpToPx
import com.practicum.playlistmaker.presentation.utils.formatTime

class AudioPlayerActivity : AppCompatActivity() {
    private val mediaPlayer = Creator.createPlayer()
    companion object {
        const val EXTRA_TRACK = "extra_track"
    }
    var playerState = PlayerState.DEFAULT
    lateinit var trackImage : ImageView
    lateinit var trackName : TextView
    lateinit var trackArtist : TextView
    lateinit var valueLength : TextView
    lateinit var collectionName : Group
    lateinit var valueAlbum : TextView
    lateinit var releaseDate : Group
    lateinit var valueYear : TextView
    lateinit var valueGenre : TextView
    lateinit var valueCountry : TextView
    lateinit var buttonPlay : ImageButton
    lateinit var playTime : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_audioplayer)

        trackImage = findViewById(R.id.trackImage)
        trackName = findViewById(R.id.trackName)
        trackArtist = findViewById(R.id.trackArtist)
        valueLength = findViewById(R.id.valueLength)
        collectionName = findViewById(R.id.collectionName)
        valueAlbum = findViewById(R.id.valueAlbum)
        releaseDate = findViewById(R.id.releaseDate)
        valueYear = findViewById(R.id.valueYear)
        valueGenre = findViewById(R.id.valueGenre)
        valueCountry = findViewById(R.id.valueCountry)
        buttonPlay = findViewById(R.id.buttonPlay)
        buttonPlay.isEnabled = false
        playTime = findViewById(R.id.playTime)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val extraData = intent.getStringExtra(EXTRA_TRACK)
        if (extraData.isNullOrBlank()) {
            finish()
            return
        }

        val btnBack = findViewById<ImageButton>(R.id.backButton)
        btnBack.setOnClickListener { finish() }

        val track = TrackConverter.fromJson(extraData)
        if (track == null) {
            finish()
            return
        }

        val url = track.previewUrl
        if (url.isNullOrBlank()) {
            finish()
            return
        }

        fillContent(track)
        preparePlayer(url)

        buttonPlay.setOnClickListener {
            playbackControl()
        }
    }

    override fun onPause() {
        super.onPause()
        if (playerState == PlayerState.PLAYING) pausePlayer()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer.release()
    }

    private fun fillContent(track: Track) {
        Glide.with(this)
            .load(track.coverArtwork)
            .centerCrop()
            .placeholder(R.drawable.placeholder_312)
            .error(R.drawable.placeholder_312)
            .transform(RoundedCorners(dpToPx(8.0f, trackImage)))
            .into(trackImage)

        trackName.text = track.trackName
        trackArtist.text = track.artistName
        valueLength.text = track.durationInString
        valueGenre.text = track.primaryGenreName ?: "-"
        valueCountry.text = track.country ?: "-"

        collectionName.visibility = if (track.collectionName.isNullOrBlank()) {
            View.GONE
        } else {
            valueAlbum.text = track.collectionName
            View.VISIBLE
        }
        releaseDate.visibility = if (track.releaseYear.isNullOrBlank()) {
            View.GONE
        } else {
            valueYear.text = track.releaseYear
            View.VISIBLE
        }
    }

    private fun preparePlayer(url: String) {
        mediaPlayer.prepare(
            url,
            onPrepared = {
                buttonPlay.isEnabled = true
                playerState = PlayerState.PREPARED
            },
            onCompletion = {
                playTime.text = formatTime(0)
                pauseButton()
                playerState = PlayerState.PREPARED
            },
            onProgress = {
                position -> playTime.text = formatTime(position)
            },
            onError = {
                finish()
            }
        )
    }

    private fun startPlayer() {
        mediaPlayer.start()
        startButton()
        playerState = PlayerState.PLAYING
    }

    private fun pausePlayer() {
        mediaPlayer.pause()
        pauseButton()
        playerState = PlayerState.PAUSED
    }

    private fun playbackControl() {
        when (playerState) {
            PlayerState.PLAYING -> pausePlayer()
            PlayerState.PREPARED, PlayerState.PAUSED -> startPlayer()
            else -> {}
        }
    }

    private fun pauseButton() {
        buttonPlay.contentDescription = getString(R.string.play)
        buttonPlay.setImageResource(R.drawable.btn_play_84)
    }

    private fun startButton() {
        buttonPlay.contentDescription = getString(R.string.pause)
        buttonPlay.setImageResource(R.drawable.btn_pause_84)
    }
}