package com.example.quran.common.components.mushaf

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import kotlinx.coroutines.launch

// Room for the shadow around the words.
private val margin = 16.dp

/**
 * Lays one piece of glass over the recited ayah, with a part on each of its lines, and lets it flow to the next ayah.
 * Phones before Android 13 cannot bend the page, so they get plain glass behind the words.
 */
@Composable
internal fun Modifier.recitedGlass(parts: List<Rect>): Modifier {
    val tint = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val dark = surface.luminance() < 0.5f
    var from by remember { mutableStateOf(emptyList<Rect>()) }
    var to by remember { mutableStateOf(emptyList<Rect>()) }
    val grow = remember { Animatable(1f) }
    val shrink = remember { Animatable(1f) }
    val alpha by animateFloatAsState(if (parts.isEmpty()) 0f else 1f, label = "glass")
    LaunchedEffect(parts) {
        if (parts.isEmpty()) return@LaunchedEffect
        from = if (alpha == 0f) parts else between(from, to, grow.value, shrink.value)
        to = parts
        grow.snapTo(0f)
        shrink.snapTo(0f)
        launch { grow.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)) }
        shrink.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 120f))
    }
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return drawBehind {
            if (alpha > 0f && to.isNotEmpty()) drawGlass(between(from, to, grow.value, shrink.value), tint, dark, alpha)
        }
    }
    val glass = remember { LiquidGlass() }
    return bleed()
        .graphicsLayer {
            val shown = if (alpha > 0f) between(from, to, grow.value, shrink.value) else emptyList()
            val inset = margin.roundToPx().toFloat()
            renderEffect = if (shown.isEmpty()) {
                null
            } else {
                glass.effect(shown.map { it.translate(inset, inset) }, density, tint, surface, dark, alpha)
            }
        }
        .padding(margin)
}

// Lets the layer be larger than its place in the page, so that the glass is not cut off at the edge.
private fun Modifier.bleed() = layout { measurable, constraints ->
    val extra = margin.roundToPx()
    val placeable = measurable.measure(constraints.offset(2 * extra, 2 * extra))
    layout(placeable.width - 2 * extra, placeable.height - 2 * extra) { placeable.place(-extra, -extra) }
}

/**
 * The sides that move outwards follow [grow] and the others [shrink], so the glass stretches like a drop when the first is ahead.
 * Lines that only one of the two ayahs has grow out of the last line of the other.
 */
internal fun between(from: List<Rect>, to: List<Rect>, grow: Float, shrink: Float): List<Rect> {
    if (from.isEmpty()) return to
    return List(maxOf(from.size, to.size)) {
        val (start, stop) = from.line(it) to to.line(it)
        Rect(
            left = mix(start.left, stop.left, if (stop.left < start.left) grow else shrink),
            top = mix(start.top, stop.top, if (stop.top < start.top) grow else shrink),
            right = mix(start.right, stop.right, if (stop.right > start.right) grow else shrink),
            bottom = mix(start.bottom, stop.bottom, if (stop.bottom > start.bottom) grow else shrink),
        )
    }.filter { it.width > 0f && it.height > 0f }
}

private fun mix(start: Float, stop: Float, fraction: Float) = (1 - fraction) * start + fraction * stop

private fun List<Rect>.line(index: Int) = getOrNull(index) ?: last().let { it.copy(top = it.bottom) }

private fun DrawScope.drawGlass(parts: List<Rect>, tint: Color, dark: Boolean, alpha: Float) {
    val glass = glassPath(parts)
    val bounds = glass.getBounds()
    if (bounds.isEmpty) return
    val shine = if (dark) 0.45f else 0.95f

    clipPath(glass, ClipOp.Difference) {
        val shadow = Paint().apply { color = tint.copy(alpha = 0.2f * alpha) }
        shadow.asFrameworkPaint().setShadowLayer(8.dp.toPx(), 0f, 2.dp.toPx(), tint.copy(alpha = 0.3f * alpha).toArgb())
        drawIntoCanvas { it.drawPath(glass, shadow) }
    }
    drawPath(
        glass,
        Brush.verticalGradient(
            listOf(tint.copy(alpha = (if (dark) 0.34f else 0.12f) * alpha), tint.copy(alpha = (if (dark) 0.2f else 0.22f) * alpha)),
            startY = bounds.top,
            endY = bounds.bottom,
        ),
    )
    // Only the inner half of these strokes is seen.
    clipPath(glass) {
        drawPath(glass, tint.copy(alpha = 0.12f * alpha), style = Stroke(10.dp.toPx()))
        drawPath(glass, tint.copy(alpha = 0.14f * alpha), style = Stroke(6.dp.toPx()))
        drawPath(
            glass,
            Brush.linearGradient(
                0f to Color.White.copy(alpha = shine * alpha),
                0.45f to Color.White.copy(alpha = shine * 0.2f * alpha),
                1f to Color.White.copy(alpha = shine * 0.75f * alpha),
                start = bounds.topLeft,
                end = bounds.bottomRight,
            ),
            style = Stroke(3.dp.toPx()),
        )
    }
    drawPath(glass, tint.copy(alpha = 0.35f * alpha), style = Stroke(0.75.dp.toPx()))
}

private fun DrawScope.glassPath(parts: List<Rect>): Path {
    val space = 2.dp.toPx()
    val joined = Path()
    parts.forEach { part ->
        // The half pixel closes the gap between two lines.
        val line = Path().apply { addRect(Rect(part.left - space, part.top - 0.5f, part.right + space, part.bottom + 0.5f)) }
        joined.op(joined, line, PathOperation.Union)
    }
    val round = Paint().apply { pathEffect = PathEffect.cornerPathEffect(12.dp.toPx()) }
    return Path().also { round.asFrameworkPaint().getFillPath(joined.asAndroidPath(), it.asAndroidPath()) }
}
