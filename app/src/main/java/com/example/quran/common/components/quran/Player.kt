package com.example.quran.common.components.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.CircleIcon
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.QuranIconButton
import com.example.quran.common.components.QuranProgressBar
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing

/** Playback bar at the bottom of a surah. Tapping it opens the full player. */
@Composable
fun MiniPlayer(
    title: String,
    reciter: String,
    playing: Boolean,
    progress: () -> Float,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onOpen)
            .navigationBarsPadding()
            .padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.md),
    ) {
        QuranProgressBar(progress)
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(reciter, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            QuranIconButton(QuranIcons.SkipPrevious, stringResource(R.string.action_previous), onPrevious)
            PlayPauseButton(playing, onPlayPause)
            QuranIconButton(QuranIcons.SkipNext, stringResource(R.string.action_next), onNext)
        }
    }
}

/** Buttons of the full player. */
@Composable
fun PlayerControls(
    playing: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onRepeat: () -> Unit,
    onVolume: () -> Unit,
    modifier: Modifier = Modifier,
    repeating: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(QuranSpacing.lg), verticalAlignment = Alignment.CenterVertically) {
        QuranIconButton(QuranIcons.Repeat, stringResource(R.string.action_repeat), onRepeat, tint = if (repeating) colors.primary else colors.onSurfaceVariant)
        QuranIconButton(QuranIcons.SkipPrevious, stringResource(R.string.action_previous), onPrevious, size = 32.dp)
        PlayPauseButton(playing, onPlayPause, large = true)
        QuranIconButton(QuranIcons.SkipNext, stringResource(R.string.action_next), onNext, size = 32.dp)
        QuranIconButton(QuranIcons.Volume, stringResource(R.string.action_volume), onVolume, tint = colors.onSurfaceVariant)
    }
}

@Composable
fun PlayPauseButton(playing: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, large: Boolean = false) {
    CircleIcon(
        icon = if (playing) QuranIcons.Pause else QuranIcons.Play,
        contentDescription = stringResource(if (playing) R.string.action_pause else R.string.action_play),
        size = if (large) 72.dp else 48.dp,
        iconSize = if (large) 32.dp else 24.dp,
        onClick = onClick,
        modifier = modifier,
    )
}

/** Star artwork of the player. */
@Composable
fun PlayerArtwork(modifier: Modifier = Modifier) {
    Box(modifier.size(200.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.extraLarge), contentAlignment = Alignment.Center) {
        QuranIcon(QuranIcons.StarFrame, tint = MaterialTheme.colorScheme.primary, size = 168.dp)
        QuranIcon(QuranIcons.Book, tint = MaterialTheme.colorScheme.primary, size = 56.dp)
    }
}

/** Shows the current reciter and opens the list to change it. */
@Composable
fun ReciterChip(name: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = QuranSpacing.md, vertical = QuranSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        QuranIcon(QuranIcons.ChevronDown, tint = MaterialTheme.colorScheme.primary, size = 16.dp)
    }
}
