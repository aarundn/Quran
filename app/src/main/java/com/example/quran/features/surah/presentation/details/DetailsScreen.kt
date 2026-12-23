package com.example.quran.features.surah.presentation.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.ErrorState
import com.example.quran.common.components.KeepScreenOn
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.SkeletonBlock
import com.example.quran.common.components.TopBarAction
import com.example.quran.common.components.quran.AyahCard
import com.example.quran.common.components.quran.Basmala
import com.example.quran.common.components.quran.SurahBanner
import com.example.quran.common.components.quran.TextSizeBottomSheet
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.common.components.shareText
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.LocalRiwaya
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.DownloadState
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SurahInfo
import com.example.quran.features.surah.presentation.components.surahDetails
import com.example.quran.features.surah.presentation.components.surahTitle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow

private const val READING_DELAY_MS = 1_000L

@Composable
fun DetailsScreen(
    textSize: AyahTextSize,
    onTextSizeChange: (AyahTextSize) -> Unit,
    onBack: () -> Unit,
    viewModel: DetailsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val playing by viewModel.playing.collectAsStateWithLifecycle()
    val playingAyah by viewModel.playingAyah.collectAsStateWithLifecycle()
    val repeatingAyah by viewModel.repeatingAyah.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val download by viewModel.download.collectAsStateWithLifecycle()
    // Leaving the screen or the app ends the lesson.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.pause() }
    if (playing) KeepScreenOn()
    var askToDelete by rememberSaveable { mutableStateOf(false) }
    DetailsContent(
        state = state,
        startAyah = viewModel.startAyah,
        textSize = textSize,
        onTextSizeChange = onTextSizeChange,
        onBack = onBack,
        onRead = viewModel::saveLastRead,
        messages = viewModel.messages,
        playing = playing,
        onPlay = viewModel::playPause,
        playingAyah = playingAyah,
        onPlayAyah = viewModel::playPauseAyah,
        bookmarks = bookmarks,
        onBookmark = viewModel::toggleBookmark,
        download = download,
        onDownload = {
            when (download) {
                DownloadState.Downloaded -> askToDelete = true
                is DownloadState.Downloading -> viewModel.deleteDownload()
                else -> viewModel.download()
            }
        },
        repeatingAyah = repeatingAyah,
        onRepeatAyah = viewModel::toggleRepeat,
        onRetry = viewModel::load,
    )
    if (askToDelete) {
        AlertDialog(
            onDismissRequest = { askToDelete = false },
            title = { Text(stringResource(R.string.delete_download_title)) },
            text = { Text(stringResource(R.string.delete_download_message)) },
            confirmButton = {
                TextButton(onClick = { askToDelete = false; viewModel.deleteDownload() }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { askToDelete = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
fun DetailsContent(
    state: DetailsState,
    startAyah: Int,
    textSize: AyahTextSize,
    onTextSizeChange: (AyahTextSize) -> Unit,
    onBack: () -> Unit,
    onRead: (Int) -> Unit,
    modifier: Modifier = Modifier,
    messages: Flow<Int> = emptyFlow(),
    playing: Boolean = false,
    onPlay: () -> Unit = {},
    playingAyah: Int? = null,
    onPlayAyah: (Int) -> Unit = {},
    bookmarks: Set<Int> = emptySet(),
    onBookmark: (Int) -> Unit = {},
    download: DownloadState = DownloadState.NotDownloaded,
    onDownload: () -> Unit = {},
    repeatingAyah: Int? = null,
    onRepeatAyah: (Int) -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(messages) {
        messages.collectLatest { snackbar.showSnackbar(context.getString(it)) }
    }
    var showTextSize by rememberSaveable { mutableStateOf(false) }
    val surah = state.surah

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            QuranTopBar(
                title = surah?.let { surahTitle(it.name, it.englishName) }.orEmpty(),
                onNavigationClick = onBack,
            ) {
                TopBarAction(QuranIcons.TextSize, stringResource(R.string.text_size)) { showTextSize = true }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { innerPadding ->
        if (surah == null || state.ayahs.isEmpty()) {
            if (state.error != null) ErrorState(state.error, onRetry, Modifier.padding(innerPadding)) else DetailsSkeleton(innerPadding)
        } else {
            AyahList(
                surah, state.ayahs, startAyah, textSize, onRead, playingAyah, onPlayAyah,
                repeatingAyah, onRepeatAyah, bookmarks, onBookmark, innerPadding,
            ) { title ->
                SurahBanner(
                    surahNumber = surah.number,
                    surahName = title,
                    details = surahDetails(surah),
                    onPlay = onPlay,
                    playing = playing,
                    download = download,
                    onDownload = onDownload,
                )
            }
        }
    }
    if (showTextSize) TextSizeBottomSheet(textSize, onTextSizeChange, onDismiss = { showTextSize = false })
}

@Composable
private fun AyahList(
    surah: SurahInfo,
    ayahs: List<Ayah>,
    startAyah: Int,
    textSize: AyahTextSize,
    onRead: (Int) -> Unit,
    playingAyah: Int?,
    onPlayAyah: (Int) -> Unit,
    repeatingAyah: Int?,
    onRepeatAyah: (Int) -> Unit,
    bookmarks: Set<Int>,
    onBookmark: (Int) -> Unit,
    innerPadding: PaddingValues,
    banner: @Composable (title: String) -> Unit,
) {
    val context = LocalContext.current
    val title = surahTitle(surah.name, surah.englishName)
    val basmalaIsFirstAyah = surah.number == 1 && LocalRiwaya.current == Riwaya.Hafs
    // The banner is item 0, so ayah n is item n.
    val listState = rememberLazyListState(if (startAyah > 1) startAyah else 0)

    LaunchedEffect(listState) {
        snapshotFlow {
            if (listState.canScrollForward) listState.firstVisibleItemIndex.coerceAtLeast(1) else ayahs.size
        }.collectLatest { ayah ->
            delay(READING_DELAY_MS)
            onRead(ayah)
        }
    }
    LaunchedEffect(playingAyah) {
        if (playingAyah != null) listState.animateScrollToItem(playingAyah)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        state = listState,
        contentPadding = PaddingValues(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg)) {
                banner(title)
                if (surah.number != 9 && !basmalaIsFirstAyah) Basmala()
            }
        }
        items(ayahs, key = { it.number }) { ayah ->
            val reference = "$title: ${localizedDigits(ayah.number)}"
            AyahCard(
                number = ayah.number,
                text = ayah.text,
                onPlayPause = { onPlayAyah(ayah.number) },
                onBookmark = { onBookmark(ayah.number) },
                onShare = { context.shareText("${ayah.text}\n\n$reference") },
                textSize = textSize,
                playing = ayah.number == playingAyah,
                bookmarked = ayah.number in bookmarks,
                repeating = ayah.number == repeatingAyah,
                onRepeat = { onRepeatAyah(ayah.number) },
            )
        }
    }
}

@Composable
private fun DetailsSkeleton(innerPadding: PaddingValues) {
    Column(
        modifier = Modifier.padding(innerPadding).padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
    ) {
        repeat(3) {
            SkeletonBlock(0.dp, 160.dp, Modifier.fillMaxWidth().height(160.dp), MaterialTheme.shapes.large)
        }
    }
}
