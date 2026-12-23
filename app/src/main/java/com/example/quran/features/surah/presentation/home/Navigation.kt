package com.example.quran.features.surah.presentation.home

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.quran.common.navigation.Destination.GetStarted
import com.example.quran.common.navigation.Destination.Home
import com.example.quran.core.MainViewModel
import com.example.quran.core.QuranAppState

fun NavController.navigateToHomeScreen() {
    navigate(Home) {
        popUpTo<GetStarted> { inclusive = true }
        launchSingleTop = true
    }
}

fun NavGraphBuilder.homeRoute(appState: QuranAppState, mainViewModel: MainViewModel) {
    composable<Home> {
        val settings by mainViewModel.settings.collectAsStateWithLifecycle()
        HomeScreen(
            settings = settings,
            onTextSizeChange = mainViewModel::setTextSize,
            goToDetails = appState::goToDetail,
            goToMushaf = { appState.goToMushaf() },
            goToLanguage = appState::goToLanguage,
            goToRiwaya = appState::goToRiwaya,
            goToReciters = appState::goToReciters,
            goToTheme = appState::goToTheme,
            goToPlayer = appState::goToPlayer,
            goToBookmarks = appState::goToBookmarks,
            goToAbout = appState::goToAbout,
            goToSearch = appState::goToSearch,
        )
    }
}
