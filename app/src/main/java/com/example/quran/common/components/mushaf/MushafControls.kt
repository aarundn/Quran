package com.example.quran.common.components.mushaf

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.CircleIcon
import com.example.quran.common.components.QuranButton
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.QuranIconButton
import com.example.quran.common.components.SheetContent
import com.example.quran.common.components.glassBar
import com.example.quran.common.components.quran.PlayPauseButton
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing

enum class AutoScrollSpeed(val label: String, val secondsPerPage: Int, @StringRes val pace: Int) {
    X0_5("٠٫٥×", 240, R.string.pace_0_5),
    X0_75("٠٫٧٥×", 160, R.string.pace_0_75),
    X1("١×", 120, R.string.pace_1),
    X1_5("١٫٥×", 80, R.string.pace_1_5),
    X2("٢×", 60, R.string.pace_2);

    val slower: AutoScrollSpeed? get() = entries.getOrNull(ordinal - 1)
    val faster: AutoScrollSpeed? get() = entries.getOrNull(ordinal + 1)
}

@Composable
fun MushafToolbar(
    onIndex: () -> Unit,
    onTextSize: () -> Unit,
    onAutoScroll: () -> Unit,
    onListen: () -> Unit,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    bookmarked: Boolean = false,
) {
    Column(modifier.fillMaxWidth().glassBar()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.navigationBarsPadding().padding(horizontal = QuranSpacing.sm, vertical = QuranSpacing.xs)) {
            Tool(QuranIcons.Index, stringResource(R.string.mushaf_index), onIndex)
            Tool(QuranIcons.TextSize, stringResource(R.string.text_size), onTextSize)
            Tool(QuranIcons.AutoScroll, stringResource(R.string.mushaf_auto_scroll), onAutoScroll)
            Tool(QuranIcons.Play, stringResource(R.string.mushaf_listen), onListen)
            Tool(if (bookmarked) QuranIcons.BookmarkFilled else QuranIcons.Bookmark, stringResource(R.string.mushaf_bookmark), onBookmark, selected = bookmarked)
        }
    }
}

@Composable
private fun RowScope.Tool(@DrawableRes icon: Int, label: String, onClick: () -> Unit, selected: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { if (selected) this.selected = true }
            .padding(vertical = QuranSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QuranIcon(icon, tint = if (selected) colors.primary else colors.onSurface)
        Text(label, style = MaterialTheme.typography.bodySmall, color = if (selected) colors.primary else colors.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
fun AutoScrollBar(
    playing: Boolean,
    speed: AutoScrollSpeed,
    onPlayPause: () -> Unit,
    onSpeedChange: (AutoScrollSpeed) -> Unit,
    onOpenSpeeds: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, MaterialTheme.shapes.large)
            .glassBar()
            .border(1.5.dp, colors.primary.copy(alpha = 0.4f), MaterialTheme.shapes.large)
            .heightIn(min = 64.dp)
            .padding(start = QuranSpacing.md, end = QuranSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayPauseButton(playing, onPlayPause)
        Column(Modifier.weight(1f).padding(horizontal = QuranSpacing.sm), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xxs)) {
            Text(stringResource(if (playing) R.string.mushaf_auto_scroll else R.string.auto_scroll_paused), style = type.titleSmall, color = colors.onSurface)
            Text(stringResource(speed.pace), style = type.bodySmall, color = colors.onSurfaceVariant)
        }
        StepButton(QuranIcons.Plus, stringResource(R.string.action_faster), speed.faster, onSpeedChange)
        Text(
            text = speed.label,
            style = type.titleMedium,
            color = colors.primary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.auto_scroll_speed), onClick = onOpenSpeeds)
                .widthIn(min = 44.dp)
                .padding(vertical = QuranSpacing.sm),
        )
        StepButton(QuranIcons.Minus, stringResource(R.string.action_slower), speed.slower, onSpeedChange)
        QuranIconButton(QuranIcons.Close, stringResource(R.string.action_close), onClose, tint = colors.onSurfaceVariant)
    }
}

@Composable
private fun StepButton(@DrawableRes icon: Int, description: String, target: AutoScrollSpeed?, onSpeedChange: (AutoScrollSpeed) -> Unit) {
    CircleIcon(
        icon = icon,
        contentDescription = description,
        size = 32.dp,
        iconSize = 16.dp,
        container = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        tint = MaterialTheme.colorScheme.onSurface,
        enabled = target != null,
        onClick = { target?.let(onSpeedChange) },
    )
}

@Composable
fun SpeedSheet(speed: AutoScrollSpeed, onSpeedChange: (AutoScrollSpeed) -> Unit, onStart: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    SheetContent(modifier) {
        Text(stringResource(R.string.auto_scroll_speed), style = type.titleLarge, color = colors.onSurface, modifier = Modifier.fillMaxWidth())
        Column(verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
                AutoScrollSpeed.entries.forEach { option ->
                    SpeedChip(option.label, option == speed, { onSpeedChange(option) }, Modifier.weight(1f))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.action_slower), style = type.bodySmall, color = colors.onSurfaceVariant)
                Text(stringResource(R.string.action_faster), style = type.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        Text(stringResource(speed.pace), style = type.bodyMedium, color = colors.onSurfaceVariant)
        QuranButton(stringResource(R.string.auto_scroll_start), onStart, Modifier.fillMaxWidth())
    }
}

@Composable
fun SpeedChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(if (selected) colors.primary else colors.primary.copy(alpha = 0.1f))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = if (selected) colors.onPrimary else colors.onSurface, maxLines = 1)
    }
}
