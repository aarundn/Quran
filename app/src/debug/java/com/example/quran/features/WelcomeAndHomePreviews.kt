package com.example.quran.features

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.quran.core.ui.theme.QuranTheme
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.SurahInfo
import com.example.quran.features.surah.presentation.home.HomeContent
import com.example.quran.features.surah.presentation.home.HomeError
import com.example.quran.features.surah.presentation.home.HomeState
import com.example.quran.features.welcome.presentation.getstarted.GetStartedScreen

// Previews of the welcome and home screens with sample data. Debug only, so they never ship.

private const val NIGHT = 0x21 // night mode on a normal phone

@Preview(name = "Welcome", locale = "ar", widthDp = 390, heightDp = 844)
@Preview(name = "Welcome, dark", locale = "ar", widthDp = 390, heightDp = 844, uiMode = NIGHT)
@Preview(name = "Welcome, English", locale = "en", widthDp = 390, heightDp = 844)
@Composable
fun WelcomePreview() = QuranTheme { GetStartedScreen(onStart = {}) }

@Preview(name = "Home", locale = "ar", widthDp = 390, heightDp = 844)
@Preview(name = "Home, dark", locale = "ar", widthDp = 390, heightDp = 844, uiMode = NIGHT)
@Preview(name = "Home, English", locale = "en", widthDp = 390, heightDp = 844)
@Composable
fun HomePreview() = Home(HomeState(sampleSurahs, LastRead(67, "المُلك", "Al-Mulk", 3, 30, 562)))

@Preview(name = "Home, first visit", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun HomeFirstVisitPreview() = Home(HomeState(sampleSurahs))

@Preview(name = "Home, loading", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun HomeLoadingPreview() = Home(HomeState())

@Preview(name = "Home, offline", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun HomeOfflinePreview() = Home(HomeState(error = HomeError.Offline))

@Preview(name = "Home, other error", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun HomeErrorPreview() = Home(HomeState(error = HomeError.Other))

@Composable
private fun Home(state: HomeState) = QuranTheme { HomeContent(state = state, onRetry = {}, goToDetails = {}) }

private val sampleSurahs = listOf(
    SurahInfo(1, "الفَاتِحة", "Al-Fātiḥah", 7, medinan = false),
    SurahInfo(2, "البَقَرَة", "Al-Baqarah", 286, medinan = true),
    SurahInfo(3, "آل عِمران", "Āl-‘Imrān", 200, medinan = true),
    SurahInfo(4, "النِّسَاء", "An-Nisā’", 176, medinan = true),
    SurahInfo(5, "المَائدة", "Al-Mā’idah", 120, medinan = true),
    SurahInfo(6, "الأنعَام", "Al-An‘ām", 165, medinan = false),
)
