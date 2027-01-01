package com.example.quran.features.bookmarks.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.EmptyState
import com.example.quran.common.components.QuranScaffold
import com.example.quran.common.components.QuranTabs
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.quran.BookmarkCard
import com.example.quran.common.components.quran.SurahRow
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.AyahBookmark
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.MushafPlace
import com.example.quran.features.surah.presentation.components.surahTitle
import kotlinx.coroutines.launch

@Composable
fun BookmarksScreen(
    textSize: AyahTextSize,
    onOpenAyah: (surah: Int, ayah: Int) -> Unit,
    onOpenPage: (Int) -> Unit,
    onOpenMushaf: () -> Unit,
    onBack: () -> Unit,
    viewModel: BookmarksViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BookmarksContent(state, textSize, viewModel::setBookmark, onOpenAyah, onOpenPage, onOpenMushaf, onBack)
}

@Composable
fun BookmarksContent(
    state: BookmarksState?,
    textSize: AyahTextSize,
    onSetBookmark: (ayah: AyahRef, marked: Boolean) -> Unit,
    onOpenAyah: (surah: Int, ayah: Int) -> Unit,
    onOpenPage: (Int) -> Unit,
    onOpenMushaf: () -> Unit,
    onBack: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val removed = stringResource(R.string.bookmark_removed)
    val undo = stringResource(R.string.action_undo)
    val onRemove: (AyahRef) -> Unit = { ayah ->
        onSetBookmark(ayah, false)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            if (snackbar.showSnackbar(removed, undo, duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) {
                onSetBookmark(ayah, true)
            }
        }
    }
    QuranScaffold(
        topBar = {
            Column {
                QuranTopBar(stringResource(R.string.menu_bookmarks), onBack)
                QuranTabs(listOf(stringResource(R.string.ayahs), stringResource(R.string.pages)), tab, { tab = it })
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { innerPadding ->
        when {
            state == null -> Unit
            tab == 0 && state.ayahs.isEmpty() ->
                NoBookmarks(R.string.no_bookmarks_title, R.string.no_bookmarks_message, R.string.browse_surahs, onBack, innerPadding)
            tab == 0 -> SavedAyahs(state.ayahs, textSize, onOpenAyah, onRemove, innerPadding)
            state.pages.isEmpty() ->
                NoBookmarks(R.string.no_marks_title, R.string.no_marks_message, R.string.open_mushaf, onOpenMushaf, innerPadding)
            else -> MarkedPages(state.pages, onOpenPage, innerPadding)
        }
    }
}

@Composable
private fun SavedAyahs(
    bookmarks: List<AyahBookmark>,
    textSize: AyahTextSize,
    onOpen: (surah: Int, ayah: Int) -> Unit,
    onRemove: (AyahRef) -> Unit,
    innerPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentPadding = PaddingValues(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
    ) {
        items(bookmarks, key = { "${it.surah.number}:${it.ayah.number}" }) { bookmark ->
            BookmarkCard(
                reference = stringResource(
                    R.string.ayah_reference,
                    surahTitle(bookmark.surah.name, bookmark.surah.englishName),
                    localizedDigits(bookmark.ayah.number),
                ),
                text = bookmark.ayah.text,
                onClick = { onOpen(bookmark.surah.number, bookmark.ayah.number) },
                onRemove = { onRemove(bookmark.ref) },
                modifier = Modifier.animateItem(),
                textSize = textSize,
            )
        }
    }
}

@Composable
private fun MarkedPages(pages: List<MushafPlace>, onOpen: (Int) -> Unit, innerPadding: PaddingValues) {
    LazyColumn(Modifier.fillMaxSize().padding(innerPadding), contentPadding = PaddingValues(QuranSpacing.lg)) {
        itemsIndexed(pages, key = { _, place -> place.page }) { index, place ->
            SurahRow(
                place.page,
                stringResource(R.string.page_name, localizedDigits(place.page)),
                stringResource(
                    R.string.surah_details,
                    surahTitle(place.surah.name, place.surah.englishName),
                    stringResource(R.string.juz_name, localizedDigits(place.juz)),
                ),
                onClick = { onOpen(place.page) },
                first = index == 0,
                last = index == pages.lastIndex,
            )
        }
    }
}

@Composable
private fun NoBookmarks(
    @StringRes title: Int,
    @StringRes message: Int,
    @StringRes action: Int,
    onAction: () -> Unit,
    innerPadding: PaddingValues,
) {
    EmptyState(
        icon = QuranIcons.Bookmark,
        title = stringResource(title),
        message = stringResource(message),
        actionText = stringResource(action),
        onAction = onAction,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
    )
}
