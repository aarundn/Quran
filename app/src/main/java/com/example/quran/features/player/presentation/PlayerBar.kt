package com.example.quran.features.player.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.quran.MiniPlayer
import kotlinx.coroutines.delay

private const val PROGRESS_INTERVAL_MS = 500L

/** The mini player of the Mushaf recitation, shown while one is open. */
@Composable
fun PlayerBar(onOpen: () -> Unit, viewModel: PlayerViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val playing = state ?: return
    var progress by remember { mutableFloatStateOf(viewModel.progress()) }
    LaunchedEffect(playing) {
        do {
            progress = viewModel.progress()
            delay(PROGRESS_INTERVAL_MS)
        } while (playing.playing)
    }
    MiniPlayer(
        title = playing.title,
        reciter = if (playing.failed) stringResource(R.string.playback_failed) else playing.reciter,
        playing = playing.playing,
        progress = { progress },
        onPlayPause = viewModel::playPause,
        onPrevious = viewModel::previous,
        onNext = viewModel::next,
        onOpen = onOpen,
        onClose = viewModel::stop,
    )
}

private fun PlayerViewModel.progress(): Float =
    if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
