package com.example.quran.features.about.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.About
import com.example.quran.common.navigation.Destination.Privacy
import com.example.quran.common.navigation.Destination.Sources
import com.example.quran.core.QuranAppState

fun NavGraphBuilder.aboutRoutes(appState: QuranAppState) {
    composable<About> {
        AboutScreen(goToPrivacy = appState::goToPrivacy, goToSources = appState::goToSources, onBack = appState::mainNavigateUp)
    }
    composable<Privacy> { PrivacyScreen(onBack = appState::mainNavigateUp) }
    composable<Sources> { SourcesScreen(onBack = appState::mainNavigateUp) }
}
