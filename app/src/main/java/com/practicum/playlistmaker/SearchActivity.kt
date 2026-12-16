package com.practicum.playlistmaker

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
import com.google.gson.Gson
import retrofit2.Callback
import retrofit2.Call
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.os.Handler
import android.widget.ProgressBar
import kotlinx.coroutines.Runnable

class SearchActivity : AppCompatActivity() {

    companion object {
        private const val INPUT_DELAY = 2000L
        private const val CLICK_DEBOUNCE_DELAY = 1000L
        const val ENTERED_TEXT = "ENTERED_TEXT"
        const val HISTORY_SIZE = 10
    }
    private val retrofit = Retrofit
        .Builder()
        .baseUrl("https://itunes.apple.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val iTunesApiService : ITunesApiService = retrofit.create(ITunesApiService::class.java)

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
    private val songsList = arrayListOf<Track>()
    private val tracksAdapter = TracksAdapter(songsList) { track ->
        if (clickDebounce()) {
            addTrackToHistory(track)
            val intent = Intent(this@SearchActivity, AudioPlayerActivity::class.java).apply {
                putExtra(AudioPlayerActivity.EXTRA_TRACK, Gson().toJson(track))
            }
            startActivity(intent)
        }
    }

    private val handler = Handler(Looper.getMainLooper())
    private val searchRunnable = Runnable {
        val text = searchEditText.text.toString()
        if (text.isNotEmpty()) searchSong(text)
    }

    private var isClickAllowed = true
    private var currentQuery : String? = null

    private val historyList = arrayListOf<Track>()
    private val historyAdapter = TracksAdapter(historyList) { track ->
        if (clickDebounce()) {
            val intent = Intent(this@SearchActivity, AudioPlayerActivity::class.java).apply {
                putExtra(AudioPlayerActivity.EXTRA_TRACK, Gson().toJson(track))
            }
            startActivity(intent)
        }
    }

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
            Prefs.tracksHistory = emptyList()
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
                saveEnteredText(s)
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

    private fun saveEnteredText(s: CharSequence?) {
        enteredText = s
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putCharSequence(ENTERED_TEXT, enteredText)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        enteredText = savedInstanceState.getCharSequence(ENTERED_TEXT)
        findViewById<EditText>(R.id.searchEditText).setText(enteredText)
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
        iTunesApiService.searchSong("song", textToSearch)
            .enqueue(object : Callback<TracksResponse> {
                override fun onResponse(call: Call<TracksResponse>, response: Response<TracksResponse>) {
                    if (searchEditText.text.toString() != currentQuery) return
                    if (response.isSuccessful) {
                        val results = response.body()?.results
                        if (results.isNullOrEmpty()) {
                            showMessage(false)
                        } else {
                            setLoading(false)
                            songsList.clear()
                            songsList.addAll(results.map {
                                    Track(
                                        it.trackId, it.trackName, it.artistName,
                                        it.trackTimeMillis, it.artworkUrl, it.collectionName,
                                        it.releaseDate, it.primaryGenreName, it.country, it.previewUrl
                                    )
                            })
                            tracksAdapter.notifyDataSetChanged()
                        }
                    } else {
                        showMessage(true)
                    }
                }

                override fun onFailure(call: Call<TracksResponse>, t: Throwable) {
                    if (searchEditText.text.toString() != currentQuery) return
                    showMessage(true)
                }
            }
        )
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

    private fun addTrackToHistory(track: Track) {
        val newHistory = listOf(track) + Prefs.tracksHistory.filterNot { it.trackId == track.trackId }
        Prefs.tracksHistory = newHistory.take(HISTORY_SIZE)
    }

    private fun showHistory() {
        llHistory.isVisible =
            searchEditText.hasFocus() && searchEditText.text.isEmpty() && historyList.isNotEmpty()
    }

    private fun refreshHistory() {
        historyList.clear()
        historyList.addAll(Prefs.tracksHistory)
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