package com.example.quran.features.surah.presentation.mushaf

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.ErrorState
import com.example.quran.common.components.KeepScreenOn
import com.example.quran.common.components.QuranBottomSheet
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.glassBar
import com.example.quran.common.components.mushaf.AutoScrollBar
import com.example.quran.common.components.mushaf.AutoScrollSpeed
import com.example.quran.common.components.mushaf.MushafPage
import com.example.quran.common.components.mushaf.MushafToolbar
import com.example.quran.common.components.mushaf.SpeedSheet
import com.example.quran.common.components.mushaf.hasShapes
import com.example.quran.common.components.mushaf.rememberMushafShapes
import com.example.quran.common.components.quran.TextSizeBottomSheet
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.LocalQuranFont
import com.example.quran.core.ui.theme.LocalRiwaya
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.MUSHAF_PAGE_COUNT
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.Riwaya
import com.example.quran.features.player.presentation.PlayerBar
import com.example.quran.features.player.presentation.PlayerViewModel
import com.example.quran.features.surah.presentation.components.simpleArabic
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private const val READING_DELAY_MS = 1_000L

private enum class AutoScroll { Off, Playing, Paused }

@Composable
fun MushafScreen(
    textSize: AyahTextSize,
    onTextSizeChange: (AyahTextSize) -> Unit,
    goToIndex: (page: Int) -> Unit,
    goToPlayer: () -> Unit,
    onBack: () -> Unit,
    viewModel: MushafViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val player by playerViewModel.state.collectAsStateWithLifecycle()
    val recited by playerViewModel.ayah.collectAsStateWithLifecycle()
    MushafContent(
        state = state,
        bookmarks = bookmarks,
        textSize = textSize,
        loadPage = viewModel::page,
        onRetry = viewModel::load,
        onRead = viewModel::saveLastRead,
        onBookmark = viewModel::toggleBookmark,
        onTextSizeChange = onTextSizeChange,
        goToIndex = goToIndex,
        onBack = onBack,
        recited = recited?.ref,
        recitedPage = recited?.ayah?.page?.takeIf { player?.playing == true },
        onListen = playerViewModel::listen,
        messages = playerViewModel.messages,
        playerBar = { PlayerBar(goToPlayer, playerViewModel) },
    )
}

@Composable
fun MushafContent(
    state: MushafState,
    bookmarks: List<Int>,
    textSize: AyahTextSize,
    loadPage: suspend (Int) -> MushafPage?,
    onRetry: () -> Unit,
    onRead: (page: Int) -> Unit,
    onBookmark: (page: Int) -> Unit,
    onTextSizeChange: (AyahTextSize) -> Unit,
    goToIndex: (page: Int) -> Unit,
    onBack: () -> Unit,
    recited: AyahRef?,
    recitedPage: Int?,
    onListen: (AyahRef) -> Unit,
    messages: Flow<Int>,
    playerBar: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        when {
            state.startPage != null -> MushafReader(
                state.startPage, bookmarks, textSize, loadPage, onRead, onBookmark, onTextSizeChange, goToIndex, onBack,
                recited, recitedPage, onListen, messages, playerBar,
            )
            else -> Column {
                QuranTopBar(mushafTitle(), onBack, Modifier.glassBar())
                state.error?.let { ErrorState(it, onRetry) }
            }
        }
    }
}

@Composable
private fun MushafReader(
    startPage: Int,
    bookmarks: List<Int>,
    textSize: AyahTextSize,
    loadPage: suspend (Int) -> MushafPage?,
    onRead: (page: Int) -> Unit,
    onBookmark: (page: Int) -> Unit,
    onTextSizeChange: (AyahTextSize) -> Unit,
    goToIndex: (page: Int) -> Unit,
    onBack: () -> Unit,
    recited: AyahRef?,
    recitedPage: Int?,
    onListen: (AyahRef) -> Unit,
    messages: Flow<Int>,
    playerBar: @Composable () -> Unit,
) {
    val listState = rememberLazyListState(startPage - 1)
    val shownPage by remember { derivedStateOf { listState.pageInTheMiddle() } }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val font = LocalQuranFont.current
    val shapes = rememberMushafShapes(font)
    var showBars by rememberSaveable { mutableStateOf(true) }
    var showTextSize by rememberSaveable { mutableStateOf(false) }
    var showSpeeds by rememberSaveable { mutableStateOf(false) }
    var speed by rememberSaveable { mutableStateOf(AutoScrollSpeed.X1) }
    var autoScroll by rememberSaveable { mutableStateOf(AutoScroll.Off) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex + 1 }.collectLatest { page ->
            delay(READING_DELAY_MS.milliseconds)
            onRead(page)
        }
    }
    LaunchedEffect(messages) {
        messages.collectLatest { snackbar.showSnackbar(context.getString(it)) }
    }
    // Auto scroll keeps its own pace.
    val followedPage = recitedPage?.takeIf { autoScroll == AutoScroll.Off }
    LaunchedEffect(followedPage) {
        if (followedPage != null && listState.layoutInfo.visibleItemsInfo.none { it.key == followedPage }) {
            listState.animateScrollToItem(followedPage - 1)
        }
    }
    if (autoScroll == AutoScroll.Playing && !showSpeeds) {
        AutoScrollEffect(listState, speed, onEnd = { autoScroll = AutoScroll.Paused })
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            // Room for the bars, which lie over the pages so that hiding them does not move the text.
            contentPadding = PaddingValues(top = 56.dp, bottom = 96.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .pointerInput(Unit) { detectTapGestures { showBars = !showBars } },
        ) {
            items((1..MUSHAF_PAGE_COUNT).toList(), key = { it }) { number ->
                val page by produceState<MushafPage?>(null, number) { value = loadPage(number) }
                val title = page?.let { stringResource(R.string.mushaf_surah, simpleArabic(it.surah.name)) }.orEmpty()
                MushafPage(
                    number = number,
                    page = page.takeIf { shapes != null || !font.hasShapes },
                    surahTitle = title,
                    textSize = textSize,
                    bookmarked = number in bookmarks,
                    recited = recited,
                    follow = number == followedPage,
                    shapes = shapes,
                    onTap = { showBars = !showBars },
                    onAyahLongPress = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onListen(it)
                    },
                )
            }
        }
        AnimatedVisibility(
            visible = showBars && autoScroll == AutoScroll.Off,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = slideInVertically { -it },
            exit = slideOutVertically { -it },
        ) {
            QuranTopBar(mushafTitle(), onBack, Modifier.glassBar())
        }
        Column(Modifier.align(Alignment.BottomCenter)) {
            SnackbarHost(snackbar)
            AnimatedVisibility(
                visible = showBars && autoScroll == AutoScroll.Off,
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
            ) {
                Column {
                    // The toolbar below it already leaves room for the navigation bar.
                    Box(Modifier.consumeWindowInsets(WindowInsets.navigationBars)) { playerBar() }
                    MushafToolbar(
                        onIndex = { goToIndex(shownPage) },
                        onTextSize = { showTextSize = true },
                        onAutoScroll = { showSpeeds = true },
                        onListen = {
                            scope.launch { loadPage(shownPage)?.let { onListen(AyahRef(it.surah.number, it.firstAyah)) } }
                        },
                        onBookmark = { onBookmark(shownPage) },
                        bookmarked = shownPage in bookmarks,
                    )
                }
            }
            AnimatedVisibility(
                visible = showBars && autoScroll != AutoScroll.Off,
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
            ) {
                AutoScrollBar(
                    playing = autoScroll == AutoScroll.Playing,
                    speed = speed,
                    onPlayPause = { autoScroll = if (autoScroll == AutoScroll.Playing) AutoScroll.Paused else AutoScroll.Playing },
                    onSpeedChange = { speed = it },
                    onOpenSpeeds = { showSpeeds = true },
                    onClose = { autoScroll = AutoScroll.Off },
                    modifier = Modifier.navigationBarsPadding().padding(QuranSpacing.lg),
                )
            }
        }
    }
    if (showTextSize) TextSizeBottomSheet(textSize, onTextSizeChange, onDismiss = { showTextSize = false })
    if (showSpeeds) {
        QuranBottomSheet(onDismiss = { showSpeeds = false }) {
            SpeedSheet(speed, { speed = it }, onStart = {
                showSpeeds = false
                autoScroll = AutoScroll.Playing
            })
        }
    }
}

// The first visible page may show only its last line.
private fun LazyListState.pageInTheMiddle(): Int {
    val middle = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
    return (layoutInfo.visibleItemsInfo.lastOrNull { it.offset <= middle }?.index ?: firstVisibleItemIndex) + 1
}

@Composable
private fun mushafTitle() = stringResource(
    when (LocalRiwaya.current) {
        Riwaya.Hafs -> R.string.mushaf_hafs
        Riwaya.Warsh -> R.string.mushaf_warsh
    }
)

@Composable
private fun AutoScrollEffect(listState: LazyListState, speed: AutoScrollSpeed, onEnd: () -> Unit) {
    KeepScreenOn()
    LaunchedEffect(listState, speed) {
        var last = withFrameNanos { it }
        do {
            val now = withFrameNanos { it }
            val pageHeight = listState.layoutInfo.visibleItemsInfo.maxOfOrNull { it.size } ?: 0
            // The reader's own finger comes first.
            if (!listState.isScrollInProgress) {
                listState.dispatchRawDelta(pageHeight * (now - last) / (speed.secondsPerPage * 1e9f))
            }
            last = now
        } while (listState.canScrollForward)
        onEnd()
    }
}
