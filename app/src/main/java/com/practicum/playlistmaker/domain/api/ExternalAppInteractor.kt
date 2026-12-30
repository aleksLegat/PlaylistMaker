package com.practicum.playlistmaker.domain.api

interface ExternalAppInteractor {
    fun viewUserAgreement()
    fun sendSupportMessage(subject: String, message: String)
    fun sharingTo(message: String)
}