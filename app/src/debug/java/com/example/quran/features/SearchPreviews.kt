package com.example.quran.features

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranTheme
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.AyahMatch
import com.example.quran.domain.model.SurahInfo
import com.example.quran.features.search.presentation.SearchContent
import com.example.quran.features.search.presentation.SearchResults

private val ikhlas = SurahInfo(112, "الإِخلَاص", "Al-Ikhlāṣ", 4, medinan = false)

@Preview(name = "Search", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun SearchPreview() = Search("", null)

@Preview(name = "Search, results", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun SearchResultsPreview() = Search(
    "الصمد",
    SearchResults(listOf(ikhlas), listOf(AyahMatch(ikhlas, Ayah(2, "ٱللَّهُ ٱلصَّمَدُ", juz = 30, page = 604), 8..16))),
)

@Preview(name = "Search, no results", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun NoSearchResultsPreview() = Search("الملكك", SearchResults(emptyList(), emptyList()))

@Composable
private fun Search(query: String, results: SearchResults?) = QuranTheme {
    SearchContent(query, {}, results, listOf("الكهف", "الملك"), AyahTextSize.Medium, {}, {}, { _, _ -> }, {})
}
