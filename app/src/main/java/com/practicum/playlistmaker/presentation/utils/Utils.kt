package com.practicum.playlistmaker.presentation.utils

import android.util.TypedValue
import android.view.View
import java.text.SimpleDateFormat
import java.util.Locale

private val timeFormat = SimpleDateFormat("mm:ss", Locale.getDefault())

fun dpToPx(dp: Float, view: View) : Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp,
        view.context.resources.displayMetrics).toInt()
}

fun formatTime(timeInMillis: Int): String = timeFormat.format(timeInMillis)