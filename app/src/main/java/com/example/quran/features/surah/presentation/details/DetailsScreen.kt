package com.example.quran.features.surah.presentation.details

import android.content.Context
import android.content.Intent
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.QuranBottomSheet
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.SkeletonBlock
import com.example.quran.common.components.TopBarAction
import com.example.quran.common.components.quran.AyahCard
import com.example.quran.common.components.quran.Basmala
import com.example.quran.common.components.quran.SurahBanner
import com.example.quran.common.components.quran.TextSizeSheet
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.SurahInfo
import com.example.quran.features.surah.presentation.components.surahDetails
import com.example.quran.features.surah.presentation.components.surahTitle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private const val READING_DELAY_MS = 1_000L
private val surahsWithoutBasmala = setOf(1, 9)

@Composable
fun DetailsScreen(onBack: () -> Unit, viewModel: DetailsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailsContent(state, viewModel.startAyah, onBack = onBack, onRead = viewModel::saveLastRead)
}

@Composable
fun DetailsContent(
    state: DetailsState,
    startAyah: Int,
    onBack: () -> Unit,
    onRead: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val comingSoonText = stringResource(R.string.coming_soon)
    // TODO: play and bookmark once the audio and bookmarks data exist
    val comingSoon: () -> Unit = {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(comingSoonText)
        }
    }
    // TODO: keep the size in the settings, shared with the Mushaf
    var textSize by rememberSaveable { mutableStateOf(AyahTextSize.Medium) }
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
            DetailsSkeleton(innerPadding)
        } else {
            AyahList(surah, state.ayahs, startAyah, textSize, onRead, comingSoon, innerPadding)
        }
    }
    if (showTextSize && state.ayahs.isNotEmpty()) {
        QuranBottomSheet(onDismiss = { showTextSize = false }) {
            TextSizeSheet(
                size = textSize,
                sample = stringResource(R.string.basmala),
                onSizeChange = { textSize = it },
                onDone = { showTextSize = false },
                onReset = { textSize = AyahTextSize.Medium },
            )
        }
    }
}

@Composable
private fun AyahList(
    surah: SurahInfo,
    ayahs: List<Ayah>,
    startAyah: Int,
    textSize: AyahTextSize,
    onRead: (Int) -> Unit,
    comingSoon: () -> Unit,
    innerPadding: PaddingValues,
) {
    val context = LocalContext.current
    val title = surahTitle(surah.name, surah.englishName)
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
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        state = listState,
        contentPadding = PaddingValues(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg)) {
                SurahBanner(surah.number, title, surahDetails(surah), onPlay = comingSoon)
                if (surah.number !in surahsWithoutBasmala) Basmala()
            }
        }
        items(ayahs, key = { it.number }) { ayah ->
            val reference = "$title: ${localizedDigits(ayah.number)}"
            AyahCard(
                number = ayah.number,
                text = ayah.text,
                onPlayPause = comingSoon,
                onBookmark = comingSoon,
                onShare = { context.shareText("${ayah.text}\n\n$reference") },
                textSize = textSize,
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

private fun Context.shareText(text: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, null))
}
