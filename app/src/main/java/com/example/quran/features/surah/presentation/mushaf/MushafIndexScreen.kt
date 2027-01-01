package com.example.quran.features.surah.presentation.mushaf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.EmptyState
import com.example.quran.common.components.ErrorState
import com.example.quran.common.components.QuranTabs
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.quran.SurahRow
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.MushafPlace
import com.example.quran.features.surah.presentation.components.surahDetails
import com.example.quran.features.surah.presentation.components.surahTitle

@Composable
fun MushafIndexScreen(
    currentPage: Int,
    onOpenPage: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: MushafIndexViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    MushafIndexContent(state, bookmarks, currentPage, viewModel::load, onOpenPage, onBack)
}

@Composable
fun MushafIndexContent(
    state: MushafIndexState,
    bookmarks: List<Int>,
    currentPage: Int,
    onRetry: () -> Unit,
    onOpenPage: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        QuranTopBar(stringResource(R.string.mushaf_index_title), onBack)
        val tabs = listOf(R.string.surahs, R.string.juzs, R.string.pages, R.string.marks).map { stringResource(it) }
        QuranTabs(tabs, tab, { tab = it })
        state.index?.let { index ->
            when (tab) {
                0 -> IndexList(index.surahs, tab, currentPage, onOpenPage)
                1 -> IndexList(index.juzs, tab, currentPage, onOpenPage)
                2 -> IndexList(index.pages, tab, currentPage, onOpenPage)
                else -> if (bookmarks.isEmpty()) {
                    EmptyState(
                        icon = QuranIcons.Bookmark,
                        title = stringResource(R.string.no_marks_title),
                        message = stringResource(R.string.no_marks_message),
                        actionText = stringResource(R.string.back_to_mushaf),
                        onAction = onBack,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    IndexList(bookmarks.map { index.pages[it - 1] }, tab, currentPage, onOpenPage)
                }
            }
        }
        state.error?.let { ErrorState(it, onRetry) }
    }
}

@Composable
private fun IndexList(places: List<MushafPlace>, tab: Int, currentPage: Int, onOpenPage: (Int) -> Unit) = key(tab) {
    // Opens at the place being read.
    val listState = rememberLazyListState(places.indexOfLast { it.page <= currentPage }.coerceAtLeast(0))
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = QuranSpacing.lg,
            end = QuranSpacing.lg,
            top = QuranSpacing.lg,
            bottom = QuranSpacing.lg + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        ),
    ) {
        itemsIndexed(places) { index, place ->
            IndexRow(place, tab, onClick = { onOpenPage(place.page) }, first = index == 0, last = index == places.lastIndex)
        }
    }
}

@Composable
private fun IndexRow(place: MushafPlace, tab: Int, onClick: () -> Unit, first: Boolean, last: Boolean) {
    val surah = surahTitle(place.surah.name, place.surah.englishName)
    val juz = stringResource(R.string.juz_name, localizedDigits(place.juz))
    val page = stringResource(R.string.page_name, localizedDigits(place.page))
    val (number, name, details) = when (tab) {
        0 -> Triple(place.surah.number, surah, stringResource(R.string.surah_details, surahDetails(place.surah), page))
        1 -> Triple(place.juz, juz, stringResource(R.string.surah_details, surah, page))
        else -> Triple(place.page, page, stringResource(R.string.surah_details, surah, juz))
    }
    SurahRow(number, name, details, onClick, first = first, last = last)
}
