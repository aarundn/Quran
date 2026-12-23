package com.example.quran.features.surah.presentation.mushaf

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.quran.common.navigation.Destination.Mushaf
import com.example.quran.common.navigation.Destination.MushafIndex
import com.example.quran.core.MainViewModel
import com.example.quran.core.QuranAppState

fun NavGraphBuilder.mushafRoute(appState: QuranAppState, mainViewModel: MainViewModel) {
    composable<Mushaf> {
        val settings by mainViewModel.settings.collectAsStateWithLifecycle()
        MushafScreen(
            textSize = settings.textSize,
            onTextSizeChange = mainViewModel::setTextSize,
            goToIndex = appState::goToMushafIndex,
            goToPlayer = appState::goToPlayer,
            onBack = appState::mainNavigateUp,
        )
    }
}

fun NavGraphBuilder.mushafIndexRoute(appState: QuranAppState) {
    composable<MushafIndex> { entry ->
        MushafIndexScreen(
            currentPage = entry.toRoute<MushafIndex>().page,
            onOpenPage = appState::goToMushaf,
            onBack = appState::mainNavigateUp,
        )
    }
}
