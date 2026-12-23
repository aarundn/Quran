package com.example.quran.features.surah.presentation.details


import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.Details
import com.example.quran.core.QuranAppState



fun NavController.navigateToDetailsScreen(surahId: Int, ayah: Int) {
    navigate(Details(surahId, ayah))
}
fun NavGraphBuilder.detailsRoute(appState: QuranAppState) {
    composable<Details> {
        DetailsScreen(onBack = appState::mainNavigateUp)
    }
}