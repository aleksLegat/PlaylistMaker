package com.practicum.playlistmaker.domain.api

interface ExternalNavigator {
    fun sharingTo(shareMessage: String, chooseMessenger: String)
    fun sendEmail(address: String, subject: String, message: String)
    fun openLink(link: String)
}