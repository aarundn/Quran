package com.example.quran.features.player.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.Player
import com.example.quran.core.QuranAppState

fun NavGraphBuilder.playerRoute(appState: QuranAppState) {
    composable<Player> {
        PlayerScreen(goToReciters = appState::goToReciters, onBack = appState::mainNavigateUp)
    }
}
