package com.example.quran.features.surah.presentation.mushaf

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.Mushaf
import com.example.quran.core.QuranAppState

fun NavGraphBuilder.mushafRoute(appState: QuranAppState) {
    composable<Mushaf> {
        MushafScreen(onBack = appState::mainNavigateUp)
    }
}
