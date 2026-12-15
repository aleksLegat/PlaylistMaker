package com.practicum.playlistmaker

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Looper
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
import com.google.gson.Gson
import android.os.Handler
import java.text.SimpleDateFormat
import java.util.Locale

class AudioPlayerActivity : AppCompatActivity() {

    val gson by lazy { Gson() }

    companion object {
        const val EXTRA_TRACK = "extra_track"
        private const val STATE_DEFAULT = 0
        private const val STATE_PREPARED = 1
        private const val STATE_PLAYING = 2
        private const val STATE_PAUSED = 3

        private const val TIMER_DELAY = 300L
    }

    var playerState = STATE_DEFAULT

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
    var previewUrl : String? = null
    lateinit var playTime : TextView

    val mediaPlayer = MediaPlayer()
    val handler = Handler(Looper.getMainLooper())

    val timerRunnable = object : Runnable {
        override fun run() {
            setTimerText(mediaPlayer.currentPosition)
            handler.postDelayed(this, TIMER_DELAY)
        }
    }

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

        if (!fillContent(extraData)) {
            finish()
            return
        }

        if (previewUrl.isNullOrBlank()) {
            finish()
            return
        }

        preparePlayer()

        buttonPlay.setOnClickListener {
            playbackControl()
        }

    }

    override fun onPause() {
        super.onPause()
        if (playerState == STATE_PLAYING) pausePlayer()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(timerRunnable)
        mediaPlayer.release()
    }

     private fun fillContent(data: String?) : Boolean {
        return runCatching {
            val track: Track = gson.fromJson(data, Track::class.java) ?: return false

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
                android.view.View.GONE
            } else {
                valueAlbum.text = track.collectionName
                android.view.View.VISIBLE
            }
            releaseDate.visibility = if (track.releaseYear.isNullOrBlank()) {
                android.view.View.GONE
            } else {
                valueYear.text = track.releaseYear
                android.view.View.VISIBLE
            }

            previewUrl = track.previewUrl

            return true
        }.getOrNull() ?: false
    }

    private fun preparePlayer() {
        try {
            mediaPlayer.setDataSource(previewUrl)
            mediaPlayer.prepareAsync()
        } catch (e: Exception) {
            finish()
            return
        }
        mediaPlayer.setOnPreparedListener {
            buttonPlay.isEnabled = true
            playerState = STATE_PREPARED
        }
        mediaPlayer.setOnCompletionListener {
            handler.removeCallbacks(timerRunnable)
            setTimerText(0)
            buttonPlay.contentDescription = getString(R.string.play)
            buttonPlay.setImageResource(R.drawable.btn_play_84)
            playerState = STATE_PREPARED
        }
    }

    private fun startPlayer() {
        mediaPlayer.start()
        buttonPlay.contentDescription = getString(R.string.pause)
        buttonPlay.setImageResource(R.drawable.btn_pause_84)
        playerState = STATE_PLAYING
        handler.postDelayed(timerRunnable, TIMER_DELAY)
    }

    private fun pausePlayer() {
        mediaPlayer.pause()
        buttonPlay.contentDescription = getString(R.string.play)
        buttonPlay.setImageResource(R.drawable.btn_play_84)
        playerState = STATE_PAUSED
        handler.removeCallbacks(timerRunnable)
    }

    private fun playbackControl() {
        when (playerState) {
            STATE_PLAYING -> pausePlayer()
            STATE_PREPARED, STATE_PAUSED -> startPlayer()
        }
    }

    private fun setTimerText(timePosition: Int) {
        playTime.text =
            SimpleDateFormat("mm:ss", Locale.getDefault()).format(timePosition)
    }


}