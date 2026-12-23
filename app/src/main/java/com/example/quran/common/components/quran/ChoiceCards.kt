package com.example.quran.common.components.quran

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.QuranIconButton
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranSpacing

/** One reciter. Tapping the row selects it; play previews the voice. */
@Composable
fun ReciterRow(
    name: String,
    details: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier,
    previewing: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .cardSurface(selected)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = QuranSpacing.lg, vertical = QuranSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp).background(if (selected) colors.primary else colors.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(name.take(1), style = MaterialTheme.typography.titleMedium, color = if (selected) colors.onPrimary else colors.onSecondaryContainer)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs)) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            Text(details, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        QuranIconButton(
            icon = if (previewing) QuranIcons.Pause else QuranIcons.Play,
            contentDescription = stringResource(if (previewing) R.string.action_pause else R.string.action_play),
            onClick = onPreview,
            tint = if (selected) colors.primary else colors.onSurfaceVariant,
        )
        if (selected) QuranIcon(QuranIcons.Check, tint = colors.primary)
    }
}

/** A riwaya with a sample ayah, so the difference shows before choosing. */
@Composable
fun RiwayaCard(
    name: String,
    sample: String,
    details: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .cardSurface(selected)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
    ) {
        Row(Modifier.heightIn(min = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            if (selected) QuranIcon(QuranIcons.Check, tint = MaterialTheme.colorScheme.primary)
        }
        AyahText(sample, AyahTextSize.Medium, textAlign = TextAlign.Center)
        Text(details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Entry of the side menu. [value] shows the current setting, such as the chosen reciter. */
@Composable
fun QuranMenuItem(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 56.dp),
        horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuranIcon(icon)
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        if (value != null) Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
