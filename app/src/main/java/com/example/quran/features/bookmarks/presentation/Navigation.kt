package com.example.quran.features.bookmarks.presentation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.Bookmarks
import com.example.quran.core.MainViewModel
import com.example.quran.core.QuranAppState

fun NavGraphBuilder.bookmarksRoute(appState: QuranAppState, mainViewModel: MainViewModel) {
    composable<Bookmarks> {
        val settings by mainViewModel.settings.collectAsStateWithLifecycle()
        BookmarksScreen(
            textSize = settings.textSize,
            onOpenAyah = appState::goToDetail,
            onOpenPage = appState::goToMushaf,
            onOpenMushaf = { appState.goToMushaf() },
            onBack = appState::mainNavigateUp,
        )
    }
}
