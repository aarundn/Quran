package com.example.quran.features.welcome.presentation.getstarted


import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.GetStarted
import com.example.quran.core.MainViewModel
import com.example.quran.core.QuranAppState


fun NavGraphBuilder.getStartedRoute(appState: QuranAppState, mainViewModel: MainViewModel) {
    composable<GetStarted> {
        GetStartedScreen(
            onStart = {
                mainViewModel.setWelcomed()
                appState.goToHome()
            },
        )
    }
}
