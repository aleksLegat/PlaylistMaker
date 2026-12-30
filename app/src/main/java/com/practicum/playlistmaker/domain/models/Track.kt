package com.practicum.playlistmaker.domain.models

import java.time.OffsetDateTime

data class Track(
    val trackId: Long,
    val trackName: String,
    val artistName: String,
    val trackTime: Long,
    val artworkUrl: String,
    val collectionName: String,
    val releaseDate: String,
    val primaryGenreName: String,
    val country: String,
    val previewUrl: String
) {
    val durationInSeconds : Int
        get() = (trackTime / 1000).toInt()

    // ВЫНЕСТИ В UI
    val durationInString : String
        get() {
            val minutes = durationInSeconds / 60
            val seconds = durationInSeconds % 60
            return "${minutes}:${seconds.toString().padStart(2,'0')}"
        }

    val releaseYear : String?
        get() = releaseDate.takeIf { it.isNotBlank() }?.let {
            runCatching { OffsetDateTime.parse(it).year.toString() }.getOrNull()
        }
}