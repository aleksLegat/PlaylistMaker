package com.practicum.playlistmaker.domain.impl

import com.practicum.playlistmaker.domain.api.ExternalAppInteractor
import com.practicum.playlistmaker.domain.api.ExternalNavigator

class ExternalAppInteractorImpl(private val navigator: ExternalNavigator) : ExternalAppInteractor {

    override fun viewUserAgreement() {
        navigator.openLink(USER_AGREEMENT_LINK)
    }

    override fun sharingTo(message: String) {
        navigator.sharingTo(SHARING_LINK, message)
    }

    override fun sendSupportMessage(subject: String, message: String) {
        navigator.sendEmail(SUPPORT_EMAIL, subject, message)
    }

    companion object {
        private const val USER_AGREEMENT_LINK = "https://yandex.ru/legal/practicum_offer/"
        private const val SHARING_LINK = "https://practicum.yandex.ru/android-developer/"
        private const val SUPPORT_EMAIL = "aleks-deuce@yandex.ru"
    }
}