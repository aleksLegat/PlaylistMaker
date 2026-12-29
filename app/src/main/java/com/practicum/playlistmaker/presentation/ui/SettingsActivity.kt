package com.practicum.playlistmaker.presentation.ui

import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.switchmaterial.SwitchMaterial
import com.practicum.playlistmaker.Creator
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.utils.applyTheme
import com.practicum.playlistmaker.data.StartExternalApp

class SettingsActivity : AppCompatActivity() {

    private val settingsRepository by lazy { Creator.createSettingsRepository() }
    private val startExternalApp by lazy { StartExternalApp(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val themeSwitcher = findViewById<SwitchMaterial>(R.id.themeSwitcher)
        themeSwitcher.isChecked = settingsRepository.isDarkTheme()
        themeSwitcher.setOnCheckedChangeListener { _, checked ->
            settingsRepository.switchTheme(checked)
            applyTheme(checked)
        }

        val buttonBack = findViewById<ImageView>(R.id.btnSettingsBack)
        buttonBack.setOnClickListener {
            finish()
        }

        val frameSharingTo = findViewById<FrameLayout>(R.id.btnSharingTo)
        frameSharingTo.setOnClickListener {
            startExternalApp.sharingTo(
                shareMessage = getString(R.string.share_message),
                chooseMessenger = getString(R.string.choose_messenger)
            )
        }

        val frameWriteSupport = findViewById<FrameLayout>(R.id.btnWriteSupport)
        frameWriteSupport.setOnClickListener {
            startExternalApp.writeSupport(
                address = getString(R.string.write_support_address),
                subject = getString(R.string.write_support_subject),
                message = getString(R.string.write_support_message)
            )
        }

        val frameUserAgreement = findViewById<FrameLayout>(R.id.btnUserAgreement)
        frameUserAgreement.setOnClickListener {
            startExternalApp.userAgreement(getString(R.string.user_agreement_link))
        }
    }
}