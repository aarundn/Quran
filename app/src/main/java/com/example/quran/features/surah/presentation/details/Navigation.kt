package com.example.quran.features.surah.presentation.details


import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.Details
import com.example.quran.core.MainViewModel
import com.example.quran.core.QuranAppState



fun NavController.navigateToDetailsScreen(surahId: Int, ayah: Int) {
    navigate(Details(surahId, ayah))
}
fun NavGraphBuilder.detailsRoute(appState: QuranAppState, mainViewModel: MainViewModel) {
    composable<Details> {
        val settings by mainViewModel.settings.collectAsStateWithLifecycle()
        DetailsScreen(
            textSize = settings.textSize,
            onTextSizeChange = mainViewModel::setTextSize,
            onBack = appState::mainNavigateUp,
        )
    }
}