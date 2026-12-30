package com.practicum.playlistmaker.data

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.practicum.playlistmaker.domain.api.ExternalNavigator

class ExternalNavigatorImpl(private val context: Context) : ExternalNavigator {
    override fun sharingTo(shareMessage: String, chooseMessenger: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareMessage)
        }
        context.startActivity(Intent.createChooser(shareIntent, chooseMessenger))
    }

    override fun openLink(link: String) {
        val openLinkIntent = Intent(
            Intent.ACTION_VIEW, link.toUri()
        )
        context.startActivity(openLinkIntent)
    }

    override fun sendEmail(address: String, subject: String, message: String) {
        val sendEmailIntent = Intent(Intent.ACTION_SENDTO, "mailto:".toUri()).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(sendEmailIntent)
    }
}