package com.example.quran.features.welcome.presentation.getstarted


import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.GetStarted
import com.example.quran.core.QuranAppState


fun NavGraphBuilder.getStartedRoute(appState: QuranAppState) {
    composable<GetStarted> {
        GetStartedScreen(onStart = appState::goToHome)
    }
}
