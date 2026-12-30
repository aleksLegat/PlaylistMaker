package com.practicum.playlistmaker.presentation.ui

import android.content.Intent
import android.os.Bundle
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.os.Handler
import android.widget.ProgressBar
import com.practicum.playlistmaker.Creator
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.domain.api.SearchResult
import com.practicum.playlistmaker.domain.api.TracksInteractor
import com.practicum.playlistmaker.domain.models.ErrorKind
import com.practicum.playlistmaker.domain.models.Track
import java.lang.Runnable

class SearchActivity : AppCompatActivity() {

    companion object {
        private const val INPUT_DELAY = 2000L
        private const val CLICK_DEBOUNCE_DELAY = 1000L
        const val ENTERED_TEXT = "ENTERED_TEXT"
    }

    private val tracksInteractor = Creator.provideTracksInteractor()
    private val historyInteractor = Creator.provideSearchHistoryInteractor()

    private var enteredText : CharSequence? = null

    private lateinit var clearIcon : ImageView
    private lateinit var searchEditText : EditText
    private lateinit var btnBack : ImageView
    private lateinit var rvItemView : RecyclerView
    private lateinit var placeholder : LinearLayout
    private lateinit var placeholderImageView : ImageView
    private lateinit var placeholderTextView : TextView
    private lateinit var placeholderButton : Button
    private lateinit var llHistory : LinearLayout
    private lateinit var rvHistory : RecyclerView
    private lateinit var btnClearHistory : Button
    private lateinit var progressBar: ProgressBar
    private val songsList = mutableListOf<Track>()

    private fun openPlayer(track: Track) {
        if (clickDebounce()) {
            historyInteractor.addTrack(track)
            val intent = Intent(this@SearchActivity, AudioPlayerActivity::class.java).apply {
                putExtra(AudioPlayerActivity.EXTRA_TRACK_ID, track.trackId)
                putExtra(AudioPlayerActivity.EXTRA_TRACK_NAME, track.trackName)
                putExtra(AudioPlayerActivity.EXTRA_ARTIST_NAME, track.artistName)
                putExtra(AudioPlayerActivity.EXTRA_TRACK_TIME, track.trackTime)
                putExtra(AudioPlayerActivity.EXTRA_ARTWORK_URL, track.artworkUrl)
                putExtra(AudioPlayerActivity.EXTRA_COLLECTION_NAME, track.collectionName)
                putExtra(AudioPlayerActivity.EXTRA_RELEASE_DATE, track.releaseDate)
                putExtra(AudioPlayerActivity.EXTRA_GENRE, track.primaryGenreName)
                putExtra(AudioPlayerActivity.EXTRA_COUNTRY, track.country)
                putExtra(AudioPlayerActivity.EXTRA_PREVIEW_URL, track.previewUrl)
            }
            startActivity(intent)
        }
    }
    private val tracksAdapter = TracksAdapter(songsList) { track -> openPlayer(track) }

    private val handler = Handler(Looper.getMainLooper())
    private val searchRunnable = Runnable {
        val text = searchEditText.text.toString()
        if (text.isNotEmpty()) searchSong(text)
    }

    private var isClickAllowed = true
    private var currentQuery : String? = null

    private val historyList = arrayListOf<Track>()
    private val historyAdapter = TracksAdapter(historyList) { track -> openPlayer(track) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.search)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        clearIcon = findViewById(R.id.clearIcon)
        searchEditText = findViewById(R.id.searchEditText)
        btnBack = findViewById(R.id.btnSearchBack)
        rvItemView = findViewById(R.id.rvTracks)
        placeholder = findViewById(R.id.placeholder)
        placeholderImageView = findViewById(R.id.placeholderImageView)
        placeholderTextView = findViewById(R.id.placeholderTextView)
        placeholderButton = findViewById(R.id.placeholderButton)
        llHistory = findViewById(R.id.llHistory)
        rvHistory = findViewById(R.id.rvHistory)
        btnClearHistory = findViewById(R.id.btnClearHistory)
        progressBar = findViewById(R.id.progressBar)

        val inputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        rvItemView.adapter = tracksAdapter

        btnBack.setOnClickListener {
            finish()
        }

        rvHistory.adapter = historyAdapter
        btnClearHistory.setOnClickListener {
            historyInteractor.clearHistory()
            refreshHistory()
        }

        clearIcon.setOnClickListener {
            searchEditText.setText("")
            searchEditText.clearFocus()
            inputMethodManager?.hideSoftInputFromWindow(searchEditText.windowToken, 0)
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) { }
            override fun onTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                clearIcon.isVisible = !s.isNullOrEmpty()
                enteredText = s
                showHistory()
                if (s.isNullOrEmpty()) clearSearch() else searchDebounce()
            }
            override fun afterTextChanged(s: Editable?) { }
        })

        searchEditText.setOnEditorActionListener { _, actionId, _ ->
            var handled = false
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                handled = true
                handler.removeCallbacks(searchRunnable)
                if (!searchEditText.text.isNullOrEmpty()) {
                    searchSong(searchEditText.text.toString())
                }
            }
            handled
        }

        searchEditText.setOnFocusChangeListener { _, _ ->
            showHistory()
        }

        placeholderButton.setOnClickListener {
            if (!searchEditText.text.isNullOrEmpty()) {
                searchSong(searchEditText.text.toString())
            }
        }

        searchEditText.requestFocus()
    }

    override fun onResume() {
        super.onResume()
        refreshHistory()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(searchRunnable)
        handler.removeCallbacksAndMessages(this)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putCharSequence(ENTERED_TEXT, enteredText)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        enteredText = savedInstanceState.getCharSequence(ENTERED_TEXT)
        searchEditText.setText(enteredText)
    }

    private fun searchDebounce() {
        handler.removeCallbacks(searchRunnable)
        handler.postDelayed(searchRunnable, INPUT_DELAY)
    }

    private fun searchSong(textToSearch : String) {
        songsList.clear()
        tracksAdapter.notifyDataSetChanged()
        currentQuery = textToSearch
        setLoading(true)
        placeholder.isVisible = false

        tracksInteractor.searchTracks(textToSearch, object : TracksInteractor.TracksConsumer {
            override fun consume(foundTracks: SearchResult<Track>) {
                if (searchEditText.text.toString() != currentQuery) return
                when (foundTracks) {
                    is SearchResult.Success -> {
                        if (foundTracks.data.isEmpty()) showMessage(false)
                        else {
                            setLoading(false)
                            songsList.clear()
                            songsList.addAll(foundTracks.data)
                            tracksAdapter.notifyDataSetChanged()
                        }
                    }
                    is SearchResult.Error -> when (foundTracks.kind) {
                        ErrorKind.SERVER_ERROR -> showMessage(true)
                        ErrorKind.NO_CONNECTION -> showMessage(true)
                    }
                }
            }
        })
    }

    private fun setLoading(isLoading: Boolean) {
        progressBar.isVisible = isLoading
    }

    private fun showMessage(isConnectionProblem: Boolean) {
        setLoading(false)
        placeholder.isVisible = true
        if (isConnectionProblem) {
            placeholderImageView.setImageResource(R.drawable.connection_problem_120)
            placeholderTextView.setText(R.string.connection_problem)
            placeholderButton.isVisible = true
        } else {
            placeholderImageView.setImageResource(R.drawable.nothing_was_found_120)
            placeholderTextView.setText(R.string.nothing_was_found)
            placeholderButton.isVisible = false
        }
    }

    private fun showHistory() {
        llHistory.isVisible =
            searchEditText.hasFocus() && searchEditText.text.isEmpty() && historyList.isNotEmpty()
    }

    private fun refreshHistory() {
        historyList.clear()
        historyList.addAll(historyInteractor.getHistory())
        historyAdapter.notifyDataSetChanged()
        showHistory()
    }

    private fun clearSearch() {
        handler.removeCallbacks(searchRunnable)
        songsList.clear()
        tracksAdapter.notifyDataSetChanged()
        progressBar.isVisible = false
        placeholder.isVisible = false
        currentQuery = null
    }

    private fun clickDebounce(): Boolean {
        val current = isClickAllowed
        if (isClickAllowed) {
            isClickAllowed = false
            handler.postDelayed( { isClickAllowed = true }, CLICK_DEBOUNCE_DELAY)
        }
        return current
    }
}