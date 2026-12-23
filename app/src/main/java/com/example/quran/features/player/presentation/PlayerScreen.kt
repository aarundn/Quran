package com.example.quran.features.player.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.QuranBottomSheet
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.mushaf.SpeedChip
import com.example.quran.common.components.quran.CurrentAyah
import com.example.quran.common.components.quran.ListeningTools
import com.example.quran.common.components.quran.NowPlaying
import com.example.quran.common.components.quran.PlayerControls
import com.example.quran.common.components.quran.PlayerCover
import com.example.quran.common.components.quran.PlayerTimeline
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.core.player.PlayerState
import com.example.quran.core.ui.theme.QuranSpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private const val POSITION_INTERVAL_MS = 250L
private val speeds = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
private val sleepTimes = listOf(null, 15, 30, 60)

@Composable
fun PlayerScreen(goToReciters: () -> Unit, onBack: () -> Unit, viewModel: PlayerViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ayah by viewModel.ayah.collectAsStateWithLifecycle()
    val repeating by viewModel.repeating.collectAsStateWithLifecycle()
    val sleepMinutes by viewModel.sleepMinutes.collectAsStateWithLifecycle()
    var position by remember { mutableLongStateOf(viewModel.position) }
    var duration by remember { mutableLongStateOf(viewModel.duration) }
    var showSpeeds by rememberSaveable { mutableStateOf(false) }
    var showSleepTimes by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    val playing = state
    if (playing == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    LaunchedEffect(Unit) {
        while (true) {
            position = viewModel.position
            duration = viewModel.duration
            delay(POSITION_INTERVAL_MS)
        }
    }
    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { snackbar.showSnackbar(context.getString(it)) }
    }
    PlayerContent(
        state = playing,
        ayah = ayah,
        position = position,
        duration = duration,
        repeating = repeating,
        timerOn = sleepMinutes != null,
        onBack = onBack,
        onChangeReciter = goToReciters,
        onSeek = {
            position = it
            viewModel.seekTo(it)
        },
        onPlayPause = viewModel::playPause,
        onPrevious = viewModel::previous,
        onNext = viewModel::next,
        onSpeed = { showSpeeds = true },
        onRepeat = viewModel::toggleRepeat,
        onTimer = { showSleepTimes = true },
        onBookmark = viewModel::toggleBookmark,
        snackbar = snackbar,
    )
    if (showSpeeds) {
        ChoiceSheet(
            title = stringResource(R.string.playback_speed),
            choices = speeds.map { it to localizedDigits(it.label()) + "×" },
            selected = playing.speed,
            onSelect = {
                viewModel.setSpeed(it)
                showSpeeds = false
            },
            onDismiss = { showSpeeds = false },
        )
    }
    if (showSleepTimes) {
        ChoiceSheet(
            title = stringResource(R.string.sleep_timer),
            choices = sleepTimes.map {
                it to if (it == null) stringResource(R.string.timer_off) else stringResource(R.string.minutes, localizedDigits(it))
            },
            selected = sleepMinutes,
            onSelect = {
                viewModel.setSleepTimer(it)
                showSleepTimes = false
            },
            onDismiss = { showSleepTimes = false },
        )
    }
}

@Composable
fun PlayerContent(
    state: PlayerState,
    ayah: RecitedAyah?,
    position: Long,
    duration: Long,
    repeating: Boolean,
    timerOn: Boolean,
    onBack: () -> Unit,
    onChangeReciter: () -> Unit,
    onSeek: (Long) -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSpeed: () -> Unit,
    onRepeat: () -> Unit,
    onTimer: () -> Unit,
    onBookmark: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { QuranTopBar(stringResource(R.string.ayah_playing), onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(QuranSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(QuranSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PlayerCover(state.title.removePrefix("سورة "))
            NowPlaying(
                title = state.title,
                reciter = state.reciter,
                onChangeReciter = onChangeReciter,
                bookmarked = ayah?.bookmarked == true,
                onBookmark = onBookmark.takeIf { ayah != null },
            )
            if (ayah != null) {
                CurrentAyah(
                    position = stringResource(R.string.ayah_of, localizedDigits(ayah.ref.ayah), localizedDigits(ayah.ayahCount)),
                    text = ayah.ayah.text,
                )
            }
            if (state.failed) {
                Text(stringResource(R.string.playback_failed), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }
            PlayerTimeline(position, duration, onSeek)
            PlayerControls(state.playing, onPlayPause, onPrevious, onNext)
            ListeningTools(state.speed.label(), repeating, timerOn, onSpeed, onRepeat, onTimer)
        }
    }
}

@Composable
private fun <T> ChoiceSheet(title: String, choices: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, onDismiss: () -> Unit) {
    QuranBottomSheet(onDismiss) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth())
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            choices.forEach { (choice, label) ->
                SpeedChip(label, choice == selected, { onSelect(choice) }, Modifier.weight(1f))
            }
        }
    }
}

private fun Float.label() = toString().removeSuffix(".0")
