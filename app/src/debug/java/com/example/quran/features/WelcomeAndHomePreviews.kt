package com.example.quran.features

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.quran.core.ui.theme.QuranTheme
import com.example.quran.domain.model.Surah
import com.example.quran.features.surah.presentation.home.HomeContent
import com.example.quran.features.surah.presentation.home.HomeState
import com.example.quran.features.surah.presentation.home.LastRead
import com.example.quran.features.welcome.presentation.getstarted.GetStartedScreen
import kotlinx.coroutines.flow.flowOf
import java.io.IOException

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
fun HomePreview() = Home(PagingData.from(sampleSurahs, idle), HomeState(LastRead(67, "سورة الملك", 3, 30, 562)))

@Preview(name = "Home, first visit", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun HomeFirstVisitPreview() = Home(PagingData.from(sampleSurahs, idle))

@Preview(name = "Home, loading", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun HomeLoadingPreview() = Home(PagingData.empty(idle.copy(refresh = LoadState.Loading)))

@Preview(name = "Home, offline", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun HomeOfflinePreview() = Home(PagingData.empty(idle.copy(refresh = LoadState.Error(IOException()))))

@Preview(name = "Home, server error", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun HomeErrorPreview() = Home(PagingData.empty(idle.copy(refresh = LoadState.Error(IllegalStateException()))))

@Composable
private fun Home(surahs: PagingData<Surah>, state: HomeState = HomeState()) = QuranTheme {
    HomeContent(state = state, surahs = flowOf(surahs).collectAsLazyPagingItems(), goToDetails = {})
}

private val done = LoadState.NotLoading(endOfPaginationReached = true)
private val idle = LoadStates(refresh = done, prepend = done, append = done)

private val sampleSurahs = listOf(
    Surah(1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Faatiha", 7, "Meccan"),
    Surah(2, "سُورَةُ البَقَرَةِ", "Al-Baqara", 286, "Medinan"),
    Surah(3, "سُورَةُ آلِ عِمۡرَانَ", "Aal-i-Imraan", 200, "Medinan"),
    Surah(4, "سُورَةُ النِّسَاءِ", "An-Nisaa", 176, "Medinan"),
    Surah(5, "سُورَةُ المَائـِدَةِ", "Al-Maaida", 120, "Medinan"),
    Surah(6, "سُورَةُ الأَنۡعَامِ", "Al-An'aam", 165, "Meccan"),
)
