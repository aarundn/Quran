package com.example.quran.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.quran.common.navigation.Destination
import com.example.quran.common.navigation.LAST_READ_PAGE
import com.example.quran.core.network.NetworkMonitor
import com.example.quran.features.surah.presentation.details.navigateToDetailsScreen
import com.example.quran.features.surah.presentation.home.navigateToHomeScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Composable
fun rememberQuranAppState(
    mainStartDestination: Destination,
    networkMonitor: NetworkMonitor,
    mainNavController: NavHostController = rememberNavController(),
    scope: CoroutineScope = rememberCoroutineScope(),
): QuranAppState = remember(mainStartDestination, networkMonitor, mainNavController, scope) {
    QuranAppState(mainStartDestination, mainNavController, networkMonitor, scope)
}

class QuranAppState(
    val mainStartDestination: Destination,
    val mainNavController: NavHostController,
    networkMonitor: NetworkMonitor,
    scope: CoroutineScope,
) {
    val isOffline = networkMonitor.isOnline
        .map { !it }
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), initialValue = false)

    val canMainNavigateUp: Boolean
        @Composable get() = mainNavController.previousBackStackEntry != null

    fun mainNavigateUp() {
        mainNavController.navigateUp()
    }
    fun goToHome() = mainNavController.navigateToHomeScreen()
    fun goToDetail(surahId: Int, ayah: Int) = mainNavController.navigateToDetailsScreen(surahId, ayah)
    fun goToMushaf(page: Int = LAST_READ_PAGE) = mainNavController.navigate(Destination.Mushaf(page)) {
        popUpTo<Destination.Mushaf> { inclusive = true }
        launchSingleTop = true
    }
    fun goToMushafIndex(page: Int) = mainNavController.navigate(Destination.MushafIndex(page)) { launchSingleTop = true }
    fun goToLanguage() = mainNavController.navigate(Destination.Language) { launchSingleTop = true }
    fun goToRiwaya() = mainNavController.navigate(Destination.Riwaya) { launchSingleTop = true }
    fun goToReciters() = mainNavController.navigate(Destination.Reciters) { launchSingleTop = true }
    fun goToBookmarks() = mainNavController.navigate(Destination.Bookmarks) { launchSingleTop = true }
    fun goToAbout() = mainNavController.navigate(Destination.About) { launchSingleTop = true }
    fun goToPrivacy() = mainNavController.navigate(Destination.Privacy) { launchSingleTop = true }
    fun goToSources() = mainNavController.navigate(Destination.Sources) { launchSingleTop = true }
    fun goToSearch() = mainNavController.navigate(Destination.Search) { launchSingleTop = true }
    fun goToPlayer() = mainNavController.navigate(Destination.Player) { launchSingleTop = true }
    fun goToTheme() = mainNavController.navigate(Destination.Theme) { launchSingleTop = true }
}
