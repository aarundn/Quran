package com.example.quran.common.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.quran.core.ui.theme.QuranSpacing

/** List heading with an optional note on the other side, such as a count. */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, note: String? = null) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (note != null) Text(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Message for an empty, failed or offline screen, with one way forward. */
@Composable
fun EmptyState(
    @DrawableRes icon: Int,
    title: String,
    message: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionType: QuranButtonType = QuranButtonType.Primary,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircleIcon(
            icon = icon,
            size = 96.dp,
            iconSize = 40.dp,
            container = MaterialTheme.colorScheme.primaryContainer,
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        QuranButton(actionText, onAction, type = actionType)
    }
}

/** Pulsing placeholder shown while content loads. */
@Composable
fun SkeletonBlock(width: Dp, height: Dp, modifier: Modifier = Modifier, shape: Shape = MaterialTheme.shapes.small) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val pulse by transition.animateFloat(1f, 0.5f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "alpha")
    Box(
        modifier
            .size(width, height)
            .graphicsLayer { alpha = pulse }
            .clip(shape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
    )
}

/** Placeholder with the shape of a surah row. */
@Composable
fun SurahRowSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = QuranSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SkeletonBlock(44.dp, 44.dp, shape = CircleShape)
        Column(verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            SkeletonBlock(140.dp, 16.dp)
            SkeletonBlock(90.dp, 12.dp)
        }
    }
}
