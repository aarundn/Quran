package com.example.quran.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.quran.core.ui.theme.LocalGrain

// Nothing is blurred live: what lies under the glass is already soft, so a clear color looks the same on every phone.
private const val SURFACE = 0.5f
private const val TINT = 0.1f
private const val SELECTED_TINT = 0.2f
private const val EDGE = 0.4f
private const val GRAIN = 0.5f
private val edgeWidth = 1.5.dp

/** The background of a screen: soft light from the corners. The pages of the Mushaf stay plain. */
@Composable
fun Modifier.screenLight(): Modifier {
    val surface = MaterialTheme.colorScheme.surface
    val light = MaterialTheme.colorScheme.primary
    return drawWithCache {
        val corners = listOf(
            softLight(light.copy(alpha = 0.34f), Offset(size.width, 20.dp.toPx()), 280.dp.toPx()),
            softLight(light.copy(alpha = 0.26f), Offset(0f, size.height * 0.73f), 260.dp.toPx()),
            softLight(light.copy(alpha = 0.3f), Offset(size.width, size.height), 260.dp.toPx()),
        )
        onDrawBehind {
            drawRect(surface)
            corners.forEach { drawRect(it) }
        }
    }
}

/** A card of frosted glass. */
@Composable
fun Modifier.glass(selected: Boolean = false, shape: Shape = MaterialTheme.shapes.large): Modifier {
    val primary = MaterialTheme.colorScheme.primary
    val body = clip(shape).glassBody(if (selected) SELECTED_TINT else TINT)
    return if (selected) {
        body.border(edgeWidth, primary, shape)
    } else {
        body.border(edgeWidth, shine(shineColor()), shape).border(edgeWidth, primary.copy(alpha = EDGE), shape)
    }
}

/** One row of a list that lies on a single card of glass. */
@Composable
fun Modifier.glassRow(first: Boolean, last: Boolean): Modifier {
    if (first && last) return glass()
    val card = MaterialTheme.shapes.large
    val edge = MaterialTheme.colorScheme.primary.copy(alpha = EDGE)
    val square = CornerSize(0.dp)
    val shape = when {
        first -> card.copy(bottomStart = square, bottomEnd = square)
        last -> card.copy(topStart = square, topEnd = square)
        else -> card.copy(square, square, square, square)
    }
    return clip(shape).glassBody(TINT).drawBehind {
        // The edge of the whole card, of which the row shows its part.
        val width = edgeWidth.toPx()
        val radius = card.topStart.toPx(size, this)
        val top = if (first) 0f else -2 * radius
        val bottom = if (last) size.height else size.height + 2 * radius
        drawRoundRect(
            edge,
            Offset(width / 2, top + width / 2),
            Size(size.width - width, bottom - top - width),
            CornerRadius(radius - width / 2),
            style = Stroke(width),
        )
    }
}

/** Bars and sheets cover other content, so their glass is not clear. */
@Composable
fun glassBarColor(): Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f).compositeOver(MaterialTheme.colorScheme.surface)

@Composable
fun Modifier.glassBar(): Modifier = background(glassBarColor()).grain(GRAIN / 2)

@Composable
private fun Modifier.glassBody(tint: Float): Modifier = this
    .background(MaterialTheme.colorScheme.surface.copy(alpha = SURFACE))
    .background(MaterialTheme.colorScheme.primary.copy(alpha = tint))
    .grain(GRAIN)

@Composable
private fun Modifier.grain(alpha: Float): Modifier {
    val grain = LocalGrain.current ?: return this
    return drawBehind { drawRect(grain, alpha = alpha) }
}

@Composable
private fun shineColor(): Color =
    Color.White.copy(alpha = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) 0.35f else 1f)

/** The edge shines at the top left and the bottom right. */
private fun shine(color: Color): Brush {
    val none = color.copy(alpha = 0f)
    return Brush.linearGradient(0f to color, 0.3f to none, 0.65f to none, 1f to color)
}

/** Fades like a blurred circle, without the cost of a blur. */
private fun softLight(color: Color, center: Offset, radius: Float): Brush = Brush.radialGradient(
    0f to color,
    0.5f to color.copy(alpha = color.alpha * 0.45f),
    0.8f to color.copy(alpha = color.alpha * 0.08f),
    1f to color.copy(alpha = 0f),
    center = center,
    radius = radius,
)

/** Draws glass of any outline, and the blue sun that stands behind it. */
class GlassPaint(val primary: Color, val surface: Color, private val shine: Color, private val grain: Brush?) {

    fun DrawScope.light(center: Offset, radius: Float) {
        drawCircle(softLight(primary.copy(alpha = 0.5f), center, radius), radius, center)
    }

    fun DrawScope.sunBehindGlass(glass: Path, center: Offset, radius: Float) {
        clipPath(glass, ClipOp.Difference) { drawCircle(primary, radius, center) }
        clipPath(glass) { drawCircle(softLight(primary.copy(alpha = 0.9f), center, radius * 1.5f), radius * 1.5f, center) }
        drawPath(glass, surface, SURFACE)
        drawPath(glass, primary, TINT)
        if (grain != null) drawPath(glass, grain, GRAIN)
        clipPath(glass) {
            val inside = Stroke(2 * edgeWidth.toPx())
            drawPath(glass, primary, EDGE, inside)
            drawPath(glass, shine(shine), style = inside)
        }
    }
}

@Composable
fun glassPaint() = GlassPaint(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.surface, shineColor(), LocalGrain.current)
