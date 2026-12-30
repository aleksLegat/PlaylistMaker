package com.practicum.playlistmaker.presentation.ui

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.domain.models.Track
import com.practicum.playlistmaker.presentation.utils.dpToPx

class ItemsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val trackNameView : TextView = itemView.findViewById(R.id.trackName)
    private val artistNameView : TextView = itemView.findViewById(R.id.artistName)
    private val trackTimeView : TextView = itemView.findViewById(R.id.trackTime)
    private val artworkView : ImageView = itemView.findViewById(R.id.artwork)

    fun bind(model: Track) {
        trackNameView.text = model.trackName
        artistNameView.text = model.artistName
        trackTimeView.text = model.durationInString
        Glide.with(itemView)
            .load(model.artworkUrl)
            .centerCrop()
            .placeholder(R.drawable.placeholder_45)
            .error(R.drawable.placeholder_45)
            .transform(RoundedCorners(dpToPx(2.0f, itemView)))
            .into(artworkView)
    }
}