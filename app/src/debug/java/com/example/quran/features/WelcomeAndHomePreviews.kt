package com.example.quran.features

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.settings.AppTheme
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranTheme
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.model.SurahInfo
import com.example.quran.features.settings.presentation.LanguageScreen
import com.example.quran.features.settings.presentation.ThemeScreen
import com.example.quran.features.surah.presentation.details.DetailsContent
import com.example.quran.features.surah.presentation.details.DetailsState
import com.example.quran.features.surah.presentation.home.HomeContent
import com.example.quran.features.surah.presentation.home.HomeState
import com.example.quran.features.welcome.presentation.getstarted.GetStartedScreen
import com.example.quran.features.welcome.presentation.getstarted.WelcomePage

private const val NIGHT = 0x21

@Preview(name = "Welcome", locale = "ar", widthDp = 390, heightDp = 844)
@Preview(name = "Welcome, dark", locale = "ar", widthDp = 390, heightDp = 844, uiMode = NIGHT)
@Preview(name = "Welcome, English", locale = "en", widthDp = 390, heightDp = 844)
@Composable
fun WelcomePreview() = QuranTheme { GetStartedScreen(onStart = {}) }

@Preview(name = "Welcome, listen", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun WelcomeListenPreview() = WelcomeAt(WelcomePage.Listen)

@Preview(name = "Welcome, prayer", locale = "ar", widthDp = 390, heightDp = 844)
@Preview(name = "Welcome, prayer, English", locale = "en", widthDp = 390, heightDp = 844)
@Preview(name = "Welcome, prayer, small phone", locale = "ar", widthDp = 320, heightDp = 568, fontScale = 1.5f)
@Composable
fun WelcomePrayerPreview() = WelcomeAt(WelcomePage.Prayer)

@Composable
private fun WelcomeAt(page: WelcomePage) = QuranTheme {
    GetStartedScreen(onStart = {}, pagerState = rememberPagerState(page.ordinal) { WelcomePage.entries.size })
}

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

@Composable
private fun Home(state: HomeState, drawer: DrawerValue = DrawerValue.Closed) = QuranTheme {
    HomeContent(state, AppSettings(), {}, { _, _ -> }, {}, {}, {}, {}, {}, rememberDrawerState(drawer))
}

@Preview(name = "Menu", locale = "ar", widthDp = 390, heightDp = 844)
@Preview(name = "Menu, dark", locale = "ar", widthDp = 390, heightDp = 844, uiMode = NIGHT)
@Composable
fun MenuPreview() = Home(HomeState(sampleSurahs, recitation = sampleRecitation), DrawerValue.Open)

@Preview(name = "Language", locale = "ar", widthDp = 390, heightDp = 844)
@Preview(name = "Language, English", locale = "en", widthDp = 390, heightDp = 844)
@Composable
fun LanguagePreview() = QuranTheme { LanguageScreen(AppSettings(), {}, {}, {}) }

@Preview(name = "Theme", locale = "ar", widthDp = 390, heightDp = 844)
@Preview(name = "Theme, dark", locale = "ar", widthDp = 390, heightDp = 844, uiMode = NIGHT)
@Composable
fun ThemePreview() = QuranTheme { ThemeScreen(AppTheme.System, {}, {}) }

@Preview(name = "Surah", locale = "ar", widthDp = 390, heightDp = 844)
@Preview(name = "Surah, dark", locale = "ar", widthDp = 390, heightDp = 844, uiMode = NIGHT)
@Preview(name = "Surah, English", locale = "en", widthDp = 390, heightDp = 844)
@Composable
fun SurahPreview() = Surah(
    DetailsState(
        SurahInfo(112, "الإِخلَاص", "Al-Ikhlāṣ", 4, medinan = false),
        listOf("قُلۡ هُوَ ٱللَّهُ أَحَدٌ", "ٱللَّهُ ٱلصَّمَدُ", "لَمۡ يَلِدۡ وَلَمۡ يُولَدۡ", "وَلَمۡ يَكُن لَّهُۥ كُفُوًا أَحَدُۢ")
            .mapIndexed { index, text -> Ayah(index + 1, text, juz = 30, page = 604) },
    )
)

@Preview(name = "Surah, loading", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun SurahLoadingPreview() = Surah(DetailsState())

@Preview(name = "Surah, offline", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun SurahOfflinePreview() = Surah(DetailsState(sampleSurahs.first(), error = DataError.Offline))

@Composable
private fun Surah(state: DetailsState) = QuranTheme { DetailsContent(state, startAyah = 1, AyahTextSize.Medium, {}, onBack = {}, onRead = {}) }

private val sampleRecitation = Recitation(123, "مشاري العفاسي", "Mishary Alafasi", "مرتل", "Murattal", setOf(1), "")

private val sampleSurahs = listOf(
    SurahInfo(1, "الفَاتِحة", "Al-Fātiḥah", 7, medinan = false),
    SurahInfo(2, "البَقَرَة", "Al-Baqarah", 286, medinan = true),
    SurahInfo(3, "آل عِمران", "Āl-‘Imrān", 200, medinan = true),
    SurahInfo(4, "النِّسَاء", "An-Nisā’", 176, medinan = true),
    SurahInfo(5, "المَائدة", "Al-Mā’idah", 120, medinan = true),
    SurahInfo(6, "الأنعَام", "Al-An‘ām", 165, medinan = false),
)
