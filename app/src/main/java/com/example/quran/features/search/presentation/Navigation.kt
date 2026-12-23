package com.example.quran.features.search.presentation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.Search
import com.example.quran.core.MainViewModel
import com.example.quran.core.QuranAppState

fun NavGraphBuilder.searchRoute(appState: QuranAppState, mainViewModel: MainViewModel) {
    composable<Search> {
        val settings by mainViewModel.settings.collectAsStateWithLifecycle()
        SearchScreen(textSize = settings.textSize, onOpenAyah = appState::goToDetail, onBack = appState::mainNavigateUp)
    }
}
