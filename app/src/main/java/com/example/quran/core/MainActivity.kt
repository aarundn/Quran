package com.example.quran.core

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.common.navigation.Destination
import com.example.quran.core.network.NetworkMonitor
import com.example.quran.core.settings.AppLanguage
import com.example.quran.core.settings.AppTheme
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.core.ui.theme.QuranTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var networkMonitor: NetworkMonitor

    private val viewModel: MainViewModel by viewModels()
    private lateinit var shownLanguage: AppLanguage

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        // Hilt injects later than this, so the language is read directly.
        shownLanguage = SettingsPreferences(newBase).settings.value.language
        applyOverrideConfiguration(
            Configuration().apply {
                fontScale = 0f // 0 keeps the text size chosen on the phone
                setLocale(Locale(shownLanguage.code))
            }
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.theme) {
                AppTheme.Light -> false
                AppTheme.Dark -> true
                AppTheme.System -> isSystemInDarkTheme()
            }
            LaunchedEffect(settings.language) {
                if (settings.language != shownLanguage) recreate()
            }
            LaunchedEffect(darkTheme) {
                val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                enableEdgeToEdge(bars, bars)
            }
            // Kept while the app is open, because a new start destination would reset the navigation.
            val welcomed = rememberSaveable { settings.welcomed }
            val state = rememberQuranAppState(
                mainStartDestination = if (welcomed) Destination.Home else Destination.GetStarted,
                networkMonitor = networkMonitor,
            )
            QuranTheme(darkTheme = darkTheme, numbers = settings.numbers, riwaya = settings.riwaya, quranFont = settings.quranFont) {
                QuranAppContent(appState = state, mainViewModel = viewModel)
            }
        }
    }
}
