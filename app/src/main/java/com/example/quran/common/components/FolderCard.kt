package com.example.quran.common.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.quran.core.ui.theme.QuranSpacing

private val tabHeight = 48.dp
private val tabWidth = 184.dp
private val corner = 22.dp

/** The main card of a screen: glass with a tab at its start, like a paper folder, and a sun half hidden behind it. */
@Composable
fun FolderCard(
    @DrawableRes icon: Int,
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val paint = glassPaint()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawWithCache {
                val rtl = layoutDirection == LayoutDirection.Rtl
                val glass = folder(size, tabWidth.toPx(), tabHeight.toPx(), corner.toPx(), rtl)
                val x = 88.dp.toPx().let { if (rtl) it else size.width - it }
                onDrawBehind {
                    with(paint) {
                        // Lower than the sun, so that the edge of a list does not cut it.
                        light(Offset(x, 100.dp.toPx()), 120.dp.toPx())
                        sunBehindGlass(glass, Offset(x, 56.dp.toPx()), 68.dp.toPx())
                    }
                }
            }
            .padding(start = QuranSpacing.lg, end = QuranSpacing.lg, bottom = QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.md),
    ) {
        Row(
            Modifier.heightIn(min = tabHeight),
            horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuranIcon(icon, tint = MaterialTheme.colorScheme.primary, size = 20.dp)
            Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1)
        }
        content()
    }
}

/** Described with the tab on the right, and mirrored for the other direction. */
private fun folder(size: Size, tab: Float, top: Float, r: Float, rtl: Boolean) = Path().apply {
    val w = size.width
    val h = size.height
    val bend = w - tab
    fun x(value: Float) = if (rtl) value else w - value
    moveTo(x(w - r), 0f)
    lineTo(x(bend + r), 0f)
    cubicTo(x(bend), 0f, x(bend), top, x(bend - r), top)
    lineTo(x(r), top)
    quadraticTo(x(0f), top, x(0f), top + r)
    lineTo(x(0f), h - r)
    quadraticTo(x(0f), h, x(r), h)
    lineTo(x(w - r), h)
    quadraticTo(x(w), h, x(w), h - r)
    lineTo(x(w), r)
    quadraticTo(x(w), 0f, x(w - r), 0f)
    close()
}
