package com.practicum.playlistmaker.data

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

class StartExternalApp(private val context: Context) {
    fun sharingTo(shareMessage: String, chooseMessenger: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareMessage)
        }
        context.startActivity(Intent.createChooser(shareIntent, chooseMessenger))
    }

    fun writeSupport(address: String, subject: String, message: String) {
        val writeSupportIntent = Intent(Intent.ACTION_SENDTO, "mailto:".toUri()).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(writeSupportIntent)
    }

    fun userAgreement(link: String) {
        val userAgreementIntent = Intent(
            Intent.ACTION_VIEW, link.toUri()
        )
        context.startActivity(userAgreementIntent)
    }
}