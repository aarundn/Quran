package com.example.quran.common.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import com.example.quran.core.MainViewModel
import com.example.quran.core.QuranAppState
import com.example.quran.features.about.presentation.aboutRoutes
import com.example.quran.features.bookmarks.presentation.bookmarksRoute
import com.example.quran.features.player.presentation.playerRoute
import com.example.quran.features.search.presentation.searchRoute
import com.example.quran.features.settings.presentation.settingsRoutes
import com.example.quran.features.surah.presentation.details.detailsRoute
import com.example.quran.features.surah.presentation.home.homeRoute
import com.example.quran.features.surah.presentation.mushaf.mushafIndexRoute
import com.example.quran.features.surah.presentation.mushaf.mushafRoute
import com.example.quran.features.welcome.presentation.getstarted.getStartedRoute

@Composable
fun MainNavHost(
    appState: QuranAppState,
    mainViewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {

    NavHost(
        navController = appState.mainNavController,
        startDestination = appState.mainStartDestination,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(400)
            ) + fadeIn(animationSpec = tween(400))
        },
        exitTransition = {
            scaleOut(
                targetScale = 0.98f,
                animationSpec = tween(500)
            ) + fadeOut(animationSpec = tween(500))
        },
        popEnterTransition = {
            scaleIn(
                initialScale = 0.98f,
                animationSpec = tween(400)
            ) + fadeIn(animationSpec = tween(400))
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(500)
            ) + fadeOut(tween(500))
        },
        modifier = modifier,
    )
    {
        getStartedRoute(appState, mainViewModel)
        homeRoute(appState, mainViewModel)
        detailsRoute(appState, mainViewModel)
        mushafRoute(appState, mainViewModel)
        mushafIndexRoute(appState)
        playerRoute(appState)
        bookmarksRoute(appState, mainViewModel)
        aboutRoutes(appState)
        searchRoute(appState, mainViewModel)
        settingsRoutes(appState, mainViewModel)
    }

}
