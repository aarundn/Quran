package com.example.quran.features

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranTheme
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.AyahBookmark
import com.example.quran.domain.model.SurahInfo
import com.example.quran.features.bookmarks.presentation.BookmarksContent
import com.example.quran.features.bookmarks.presentation.BookmarksState

@Preview(name = "Bookmarks", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun BookmarksPreview() = Bookmarks(
    BookmarksState(
        ayahs = listOf(
            AyahBookmark(SurahInfo(112, "الإِخلَاص", "Al-Ikhlāṣ", 4, medinan = false), Ayah(2, "ٱللَّهُ ٱلصَّمَدُ", juz = 30, page = 604)),
        ),
        pages = emptyList(),
    )
)

@Preview(name = "Bookmarks, empty", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun NoBookmarksPreview() = Bookmarks(BookmarksState(emptyList(), emptyList()))

@Composable
private fun Bookmarks(state: BookmarksState) = QuranTheme {
    BookmarksContent(state, AyahTextSize.Medium, { _, _ -> }, { _, _ -> }, {}, {}, {})
}
