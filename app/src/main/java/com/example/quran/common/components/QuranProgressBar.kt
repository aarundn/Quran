package com.example.quran.common.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Progress from 0 to 1. It fills from the reading side, so from the right in Arabic. */
@Composable
fun QuranProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant,
) {
    // While a track is still loading its length is 0, which would give NaN.
    fun value() = progress().let { if (it.isNaN()) 0f else it.coerceIn(0f, 1f) }
    Spacer(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(value(), 0f..1f) }
            .drawBehind {
                drawRect(trackColor)
                val width = size.width * value()
                val x = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
                drawRoundRect(color, Offset(x, 0f), Size(width, size.height), CornerRadius(size.height / 2))
            }
    )
}
