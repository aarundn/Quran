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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.CircleIcon
import com.example.quran.common.components.QuranButton
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.QuranIconButton
import com.example.quran.common.components.SheetContent
import com.example.quran.common.components.quran.PlayPauseButton
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranShapes
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.QuranTheme

/** Auto scroll speeds, slowest first. */
enum class AutoScrollSpeed(val label: String, val secondsPerPage: Int, @StringRes val pace: Int) {
    X0_5("٠٫٥×", 240, R.string.pace_0_5),
    X0_75("٠٫٧٥×", 160, R.string.pace_0_75),
    X1("١×", 120, R.string.pace_1),
    X1_5("١٫٥×", 80, R.string.pace_1_5),
    X2("٢×", 60, R.string.pace_2);

    val slower: AutoScrollSpeed? get() = entries.getOrNull(ordinal - 1)
    val faster: AutoScrollSpeed? get() = entries.getOrNull(ordinal + 1)
}

/** Actions under the Mushaf. */
@Composable
fun MushafToolbar(
    onIndex: () -> Unit,
    onTextSize: () -> Unit,
    onAutoScroll: () -> Unit,
    onListen: () -> Unit,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().background(QuranTheme.colors.background)) {
        HorizontalDivider(color = QuranTheme.colors.line)
        Row(Modifier.navigationBarsPadding().padding(horizontal = QuranSpacing.sm, vertical = QuranSpacing.xs)) {
            Tool(QuranIcons.Index, stringResource(R.string.mushaf_index), onIndex)
            Tool(QuranIcons.TextSize, stringResource(R.string.text_size), onTextSize)
            Tool(QuranIcons.AutoScroll, stringResource(R.string.mushaf_auto_scroll), onAutoScroll)
            Tool(QuranIcons.Play, stringResource(R.string.mushaf_listen), onListen)
            Tool(QuranIcons.Bookmark, stringResource(R.string.mushaf_bookmark), onBookmark)
        }
    }
}

@Composable
private fun RowScope.Tool(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(QuranShapes.sm)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = QuranSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QuranIcon(icon)
        Text(label, style = QuranTheme.typography.xSmall, color = QuranTheme.colors.body, textAlign = TextAlign.Center)
    }
}

/** Floats over the page while it scrolls by itself. Tapping the speed opens the [SpeedSheet]. */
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
    val colors = QuranTheme.colors
    val type = QuranTheme.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, QuranShapes.lg)
            .background(colors.background)
            .border(1.dp, colors.line, QuranShapes.lg)
            .heightIn(min = 64.dp)
            .padding(start = QuranSpacing.md, end = QuranSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayPauseButton(playing, onPlayPause)
        Column(Modifier.weight(1f).padding(horizontal = QuranSpacing.sm), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xxs)) {
            Text(stringResource(if (playing) R.string.mushaf_auto_scroll else R.string.auto_scroll_paused), style = type.smallStrong, color = colors.heading)
            Text(stringResource(speed.pace), style = type.xSmall, color = colors.muted)
        }
        StepButton(QuranIcons.Plus, stringResource(R.string.action_faster), speed.faster, onSpeedChange)
        Text(
            text = speed.label,
            style = type.mediumStrong,
            color = colors.primary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .clip(QuranShapes.sm)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.auto_scroll_speed), onClick = onOpenSpeeds)
                .widthIn(min = 44.dp)
                .padding(vertical = QuranSpacing.sm),
        )
        StepButton(QuranIcons.Minus, stringResource(R.string.action_slower), speed.slower, onSpeedChange)
        QuranIconButton(QuranIcons.Close, stringResource(R.string.action_close), onClose, tint = colors.muted)
    }
}

@Composable
private fun StepButton(@DrawableRes icon: Int, description: String, target: AutoScrollSpeed?, onSpeedChange: (AutoScrollSpeed) -> Unit) {
    CircleIcon(
        icon = icon,
        contentDescription = description,
        size = 32.dp,
        iconSize = 16.dp,
        container = QuranTheme.colors.secondary,
        tint = QuranTheme.colors.heading,
        enabled = target != null,
        onClick = { target?.let(onSpeedChange) },
    )
}

/** Content of the speed sheet. Put it inside a `QuranBottomSheet`. */
@Composable
fun SpeedSheet(speed: AutoScrollSpeed, onSpeedChange: (AutoScrollSpeed) -> Unit, onStart: () -> Unit, modifier: Modifier = Modifier) {
    val colors = QuranTheme.colors
    val type = QuranTheme.typography
    SheetContent(modifier) {
        Text(stringResource(R.string.auto_scroll_speed), style = type.largeStrong, color = colors.heading, modifier = Modifier.fillMaxWidth())
        Column(verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
                AutoScrollSpeed.entries.forEach { option ->
                    SpeedChip(option.label, option == speed, { onSpeedChange(option) }, Modifier.weight(1f))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.action_slower), style = type.xSmall, color = colors.muted)
                Text(stringResource(R.string.action_faster), style = type.xSmall, color = colors.muted)
            }
        }
        Text(stringResource(speed.pace), style = type.small, color = colors.muted)
        QuranButton(stringResource(R.string.auto_scroll_start), onStart, Modifier.fillMaxWidth())
    }
}

@Composable
fun SpeedChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = QuranTheme.colors
    Box(
        modifier = modifier
            .clip(QuranShapes.md)
            .background(if (selected) colors.primary else colors.secondary)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = QuranTheme.typography.mediumStrong, color = if (selected) colors.onPrimary else colors.body, maxLines = 1)
    }
}
