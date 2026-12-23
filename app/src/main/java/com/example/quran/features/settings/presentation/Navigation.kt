package com.example.quran.features.settings.presentation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.Language
import com.example.quran.common.navigation.Destination.Reciters
import com.example.quran.common.navigation.Destination.Riwaya
import com.example.quran.common.navigation.Destination.Theme
import com.example.quran.core.MainViewModel
import com.example.quran.core.QuranAppState

fun NavGraphBuilder.settingsRoutes(appState: QuranAppState, mainViewModel: MainViewModel) {
    composable<Language> {
        val settings by mainViewModel.settings.collectAsStateWithLifecycle()
        LanguageScreen(settings, mainViewModel::setLanguage, mainViewModel::setNumbers, appState::mainNavigateUp)
    }
    composable<Riwaya> {
        val settings by mainViewModel.settings.collectAsStateWithLifecycle()
        RiwayaScreen(settings, mainViewModel::setRiwaya, mainViewModel::setWarshLetters, appState::mainNavigateUp)
    }
    composable<Reciters> {
        val settings by mainViewModel.settings.collectAsStateWithLifecycle()
        RecitersScreen(settings, mainViewModel::setRecitation, appState::mainNavigateUp)
    }
    composable<Theme> {
        val settings by mainViewModel.settings.collectAsStateWithLifecycle()
        ThemeScreen(settings.theme, mainViewModel::setTheme, appState::mainNavigateUp)
    }
}
