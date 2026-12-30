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
import com.practicum.playlistmaker.domain.PlayerState
import com.practicum.playlistmaker.domain.models.Track
import com.practicum.playlistmaker.presentation.utils.dpToPx
import com.practicum.playlistmaker.presentation.utils.formatTime

class AudioPlayerActivity : AppCompatActivity() {
    private val mediaPlayer = Creator.createPlayer()
    companion object {
        const val EXTRA_TRACK_ID = "extra_track_id"
        const val EXTRA_TRACK_NAME = "extra_track_name"
        const val EXTRA_ARTIST_NAME = "extra_artist_name"
        const val EXTRA_TRACK_TIME = "extra_track_time"
        const val EXTRA_ARTWORK_URL = "extra_artwork_url"
        const val EXTRA_COLLECTION_NAME = "extra_collection_name"
        const val EXTRA_RELEASE_DATE = "extra_release_date"
        const val EXTRA_GENRE = "extra_genre"
        const val EXTRA_COUNTRY = "extra_country"
        const val EXTRA_PREVIEW_URL = "extra_preview_url"
    }
    private var playerState = PlayerState.DEFAULT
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

        val btnBack = findViewById<ImageButton>(R.id.backButton)
        btnBack.setOnClickListener { finish() }

        val track = Track(
            trackId = intent.getLongExtra(EXTRA_TRACK_ID, 0L),
            trackName = intent.getStringExtra(EXTRA_TRACK_NAME).orEmpty(),
            artistName = intent.getStringExtra(EXTRA_ARTIST_NAME).orEmpty(),
            trackTime = intent.getLongExtra(EXTRA_TRACK_TIME, 0L),
            artworkUrl = intent.getStringExtra(EXTRA_ARTWORK_URL).orEmpty(),
            collectionName = intent.getStringExtra(EXTRA_COLLECTION_NAME).orEmpty(),
            releaseDate = intent.getStringExtra(EXTRA_RELEASE_DATE).orEmpty(),
            primaryGenreName = intent.getStringExtra(EXTRA_GENRE).orEmpty(),
            country = intent.getStringExtra(EXTRA_COUNTRY).orEmpty(),
            previewUrl = intent.getStringExtra(EXTRA_PREVIEW_URL).orEmpty()
        )

        val url = track.previewUrl
        if (url.isEmpty()) {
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
            .load(track.artworkUrl.ifEmpty { null })
            .placeholder(R.drawable.placeholder_312)
            .error(R.drawable.placeholder_312)
            .centerCrop()
            .transform(RoundedCorners(dpToPx(8.0f, trackImage)))
            .into(trackImage)

        trackName.text = track.trackName
        trackArtist.text = track.artistName
        valueLength.text = track.durationInString
        valueGenre.text = track.primaryGenreName.ifEmpty { "-" }
        valueCountry.text = track.country.ifEmpty { "-" }

        collectionName.visibility = if (track.collectionName.isEmpty()) {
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