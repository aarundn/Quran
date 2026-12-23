package com.example.quran.common.components.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.CircleIcon
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.QuranIconButton
import com.example.quran.common.components.QuranProgressBar
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.BlueCard
import com.example.quran.core.ui.theme.OnBlueCard
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.QuranTheme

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

/** Blue cover of the full player, with the name of the surah in the star. */
@Composable
fun PlayerCover(surahName: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(184.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(BlueCard)
            .starRipple(144.dp to 1f, 208.dp to 0.28f, 288.dp to 0.16f, 384.dp to 0.09f),
        contentAlignment = Alignment.Center,
    ) {
        // Long names, such as Al-Munafiqun, wrap inside the star.
        Text(
            surahName,
            style = if (surahName.length <= 6) QuranTheme.typography.surahName else MaterialTheme.typography.titleLarge,
            color = OnBlueCard,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(96.dp),
        )
    }
}

/** Title of the surah, its reciter, and a button to keep the ayah. */
@Composable
fun NowPlaying(
    title: String,
    reciter: String,
    bookmarked: Boolean,
    onChangeReciter: () -> Unit,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(QuranSpacing.lg), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = colors.onSurface, modifier = Modifier.semantics { heading() })
            ReciterChip(reciter, onChangeReciter)
        }
        CircleIcon(
            icon = QuranIcons.Bookmark,
            container = colors.secondaryContainer,
            tint = if (bookmarked) colors.primary else colors.onSecondaryContainer,
            contentDescription = stringResource(if (bookmarked) R.string.action_remove_bookmark else R.string.action_bookmark),
            onClick = onBookmark,
        )
    }
}

/** The ayah being recited, with its place in the surah above it. */
@Composable
fun CurrentAyah(position: String, text: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(position, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        AyahText(text, AyahTextSize.Medium, textAlign = TextAlign.Center)
    }
}

/** Time played and total time, in milliseconds. Dragging moves the thumb and seeks on release. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerTimeline(position: Long, duration: Long, onSeek: (Long) -> Unit, modifier: Modifier = Modifier) {
    var dragged by remember { mutableStateOf<Float?>(null) }
    // The length is unknown, and may be negative, while a track loads.
    val total = duration.coerceAtLeast(0)
    val part = dragged ?: if (total == 0L) 0f else (position.toFloat() / total).coerceIn(0f, 1f)
    val label = stringResource(R.string.playback_position)
    Column(modifier.fillMaxWidth()) {
        Slider(
            value = part,
            onValueChange = { dragged = it },
            onValueChangeFinished = {
                dragged?.let { onSeek((it * total).toLong()) }
                dragged = null
            },
            enabled = total > 0,
            modifier = Modifier.semantics { contentDescription = label },
            thumb = { Box(Modifier.size(16.dp).background(MaterialTheme.colorScheme.primary, CircleShape)) },
            track = {
                SliderDefaults.Track(
                    sliderState = it,
                    modifier = Modifier.height(4.dp),
                    colors = SliderDefaults.colors(inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant),
                    drawStopIndicator = null,
                    thumbTrackGapSize = 0.dp,
                )
            },
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (time in listOf((part * total).toLong(), total)) {
                Text(localizedDigits(formatTime(time)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** 75000 becomes 1:15, and an hour or more becomes 1:02:05. */
internal fun formatTime(milliseconds: Long): String {
    val seconds = milliseconds.coerceAtLeast(0) / 1000
    fun two(value: Long) = value.toString().padStart(2, '0')
    val hours = seconds / 3600
    val minutes = seconds / 60 % 60
    return if (hours > 0) "$hours:${two(minutes)}:${two(seconds % 60)}" else "$minutes:${two(seconds % 60)}"
}

/** Main buttons of the full player. */
@Composable
fun PlayerControls(
    playing: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(QuranSpacing.xxl), verticalAlignment = Alignment.CenterVertically) {
        QuranIconButton(QuranIcons.SkipPrevious, stringResource(R.string.action_previous), onPrevious, size = 32.dp)
        PlayPauseButton(playing, onPlayPause, large = true)
        QuranIconButton(QuranIcons.SkipNext, stringResource(R.string.action_next), onNext, size = 32.dp)
    }
}

/** Speed, repeat and sleep timer, each with its name. [speed] is a number such as 1 or 1.5. */
@Composable
fun ListeningTools(
    speed: String,
    repeating: Boolean,
    timerOn: Boolean,
    onSpeed: () -> Unit,
    onRepeat: () -> Unit,
    onTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth()) {
        ListeningTool(stringResource(R.string.playback_speed), Modifier.weight(1f).clickable(role = Role.Button, onClick = onSpeed)) {
            Text(localizedDigits(speed) + "×", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
        }
        ListeningTool(stringResource(R.string.repeat_ayah), Modifier.weight(1f).toggleable(repeating, role = Role.Switch) { onRepeat() }) {
            QuranIcon(QuranIcons.Repeat, tint = if (repeating) colors.primary else colors.onSurface)
        }
        ListeningTool(stringResource(R.string.sleep_timer), Modifier.weight(1f).clickable(role = Role.Button, onClick = onTimer)) {
            QuranIcon(QuranIcons.Theme, tint = if (timerOn) colors.primary else colors.onSurface)
        }
    }
}

@Composable
private fun ListeningTool(label: String, modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier.heightIn(min = 48.dp).padding(vertical = QuranSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        content()
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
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
