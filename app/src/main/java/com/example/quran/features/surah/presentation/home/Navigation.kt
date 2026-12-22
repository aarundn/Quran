package com.example.quran.features.surah.presentation.home

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.GetStarted
import com.example.quran.common.navigation.Destination.Home
import com.example.quran.core.QuranAppState

fun NavController.navigateToHomeScreen() {
    navigate(Home) {
        // Back from Home leaves the app instead of returning to the welcome screen.
        popUpTo<GetStarted> { inclusive = true }
        launchSingleTop = true
    }
}
fun NavGraphBuilder.homeRoute( appState: QuranAppState) {
    composable<Home> {
        HomeScreen(goToDetails = appState::goToDetail)
    }
}
