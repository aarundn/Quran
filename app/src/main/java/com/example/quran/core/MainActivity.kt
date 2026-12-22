package com.example.quran.core

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.quran.common.navigation.Destination
import com.example.quran.common.navigation.MainNavHost
import com.example.quran.core.ui.theme.QuranTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

private const val DEFAULT_LANGUAGE = "ar"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /** The app is in Arabic, right to left, whatever the language of the phone. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        applyOverrideConfiguration(
            Configuration().apply {
                fontScale = 0f // 0 keeps the text size chosen on the phone
                setLocale(Locale(DEFAULT_LANGUAGE))
            }
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val startDestination = Destination.GetStarted
            val state = rememberQuranAppState(
                mainStartDestination = startDestination,
                mainNavController = rememberNavController()
            )
            QuranTheme {
                MainNavHost(appState = state)
            }
        }
    }
}