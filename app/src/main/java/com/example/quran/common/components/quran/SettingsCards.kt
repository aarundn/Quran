package com.example.quran.common.components.quran

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.glass
import com.example.quran.core.settings.AppTheme
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.BlueCard
import com.example.quran.core.ui.theme.DarkColors
import com.example.quran.core.ui.theme.LightColors
import com.example.quran.core.ui.theme.QuranSpacing

@Composable
fun OptionRow(label: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(selected)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .heightIn(min = 56.dp)
            .padding(horizontal = QuranSpacing.lg, vertical = QuranSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        if (selected) QuranIcon(QuranIcons.Check, tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun NumberStyleCard(sample: String, label: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .glass(selected)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = QuranSpacing.md, vertical = QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(sample, style = MaterialTheme.typography.headlineLarge, color = if (selected) colors.primary else colors.onSurface)
        Text(label, style = if (selected) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium, color = colors.onSurface, textAlign = TextAlign.Center)
    }
}

private val AppTheme.screens: List<ColorScheme>
    get() = when (this) {
        AppTheme.Light -> listOf(LightColors)
        AppTheme.Dark -> listOf(DarkColors)
        AppTheme.System -> listOf(LightColors, DarkColors)
    }

@Composable
fun ThemeCard(theme: AppTheme, label: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    Column(
        modifier = modifier
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(168.dp)
                .clip(shape)
                .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
                .padding(if (selected) 2.dp else 1.dp)
                .clip(shape)
        ) {
            theme.screens.forEach { MiniScreen(it, Modifier.weight(1f)) }
        }
        Text(
            label,
            style = if (selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = if (selected) colors.primary else colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            if (selected) QuranIcon(QuranIcons.Check, tint = colors.primary)
            else Box(Modifier.size(20.dp).border(1.dp, colors.outlineVariant, CircleShape))
        }
    }
}

@Composable
private fun MiniScreen(colors: ColorScheme, modifier: Modifier) {
    Column(
        modifier.fillMaxHeight().background(colors.surface).padding(start = QuranSpacing.sm, top = QuranSpacing.lg, end = QuranSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
    ) {
        MiniLine(colors.onSurface, 0.5f)
        Box(Modifier.fillMaxWidth().height(48.dp).background(BlueCard, MaterialTheme.shapes.small))
        for (width in listOf(1f, 0.7f, 1f, 0.5f)) MiniLine(colors.outlineVariant, width)
    }
}

@Composable
private fun MiniLine(color: Color, width: Float) {
    Box(Modifier.fillMaxWidth(width).height(6.dp).background(color, CircleShape))
}

@Composable
fun LinkGroup(modifier: Modifier = Modifier, rows: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().glass()) { rows() }
}

@Composable
fun LinkRow(@DrawableRes icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = QuranSpacing.lg, vertical = QuranSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuranIcon(icon)
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        QuranIcon(QuranIcons.Forward, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
    }
}
