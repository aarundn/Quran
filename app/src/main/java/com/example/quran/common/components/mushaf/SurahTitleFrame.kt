package com.example.quran.common.components.mushaf

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import com.example.quran.core.ui.theme.quranText
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Every measure of a Mushaf page is relative to a text width of 362, as drawn in the design. */
internal const val MUSHAF_WIDTH = 362f
private const val TITLE_HEIGHT = 44f

/**
 * Title of a surah, laid out like the Madinah Mushaf: as wide as the text, with arabesque at both
 * ends, a medallion on each side and the name on a plaque. It scales with its width.
 */
@Composable
fun SurahTitleFrame(title: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val ornament = remember { TitleOrnament() }
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(MUSHAF_WIDTH / TITLE_HEIGHT)
            .semantics { contentDescription = title; heading() }
            .drawWithCache {
                val unit = size.width / MUSHAF_WIDTH
                val style = quranText(18, 32)
                // The name follows the frame, not the font scale of the phone, or it would leave the plaque.
                val name = measurer.measure(
                    title,
                    style.copy(fontSize = (18 * unit).toSp(), lineHeight = (32 * unit).toSp(), color = colors.onSurface),
                    softWrap = false,
                )
                onDrawBehind {
                    scale(unit, pivot = Offset.Zero) { with(ornament) { draw(colors.primary, colors.surface) } }
                    drawText(name, topLeft = Offset((size.width - name.size.width) / 2, (size.height - name.size.height) / 2 - 4 * unit))
                }
            }
    )
}

private class TitleOrnament {
    private val w = MUSHAF_WIDTH
    private val h = TITLE_HEIGHT
    private val cx = w / 2
    private val cy = h / 2
    private val medallion = 112f
    private val radius = 13.5f
    private val sides = listOf(-1, 1).map { Side(it) }
    private val plaque = plaque(0f)
    private val plaqueLine = plaque(1.8f)

    fun DrawScope.draw(ink: Color, paper: Color) {
        drawRect(paper)
        drawRect(ink, Offset(0.75f, 0.75f), Size(w - 1.5f, h - 1.5f), style = Stroke(1.5f))
        drawRect(ink, Offset(3.5f, 3.5f), Size(w - 7f, h - 7f))
        for (side in sides) {
            drawPath(side.vines, paper, style = Stroke(1.1f))
            drawPath(side.leaves, paper)
            drawCircle(ink, 7.6f, Offset(side.flowerX, cy))
            drawPath(side.flower, paper)
            val center = Offset(cx + side.sign * medallion, cy)
            drawCircle(paper, radius + 1.6f, center)
            drawCircle(ink, radius, center, style = Stroke(1f))
            drawCircle(ink, radius - 2.5f, center, style = Stroke(0.5f))
        }
        drawPath(plaque, paper)
        drawPath(plaqueLine, ink, style = Stroke(1f))
    }

    /** Arabesque at one end: four curling vines around a flower. */
    private inner class Side(val sign: Int) {
        val vines = Path()
        val leaves = Path()
        val flower = Path()
        private val from = medallion + radius + 2
        private val to = w / 2 - 5
        private val mid = (from + to) / 2
        private val step = (to - from) / 4
        val flowerX = x(mid)

        private fun x(v: Float) = cx + sign * v

        init {
            for (sx in listOf(-1, 1)) {
                for (sy in listOf(-1, 1)) {
                    var position = mid + sx * 1.5f
                    val y = cy + sy * 8
                    vines.moveTo(x(position), cy)
                    vines.lineTo(x(position), y)
                    var direction = sx
                    var up = sy
                    for (part in listOf(0.92f, 0.62f, 0.36f)) {
                        val r = step * part
                        val next = position + direction * 2 * r
                        val clockwise = direction * up * sign <= 0
                        val center = (x(position) + x(next)) / 2
                        vines.arcTo(
                            Rect(center - r, y - r, center + r, y + r),
                            startAngleDegrees = if (x(position) < x(next)) 180f else 0f,
                            sweepAngleDegrees = if (clockwise) 180f else -180f,
                            forceMoveTo = false,
                        )
                        position = next
                        direction = -direction
                        up = -up
                    }
                    fun angle(degrees: Int): Float {
                        val t = degrees * PI / 180
                        return atan2(sy * sin(t), sign * sx * cos(t)).toFloat()
                    }
                    leaves.leaf(x(mid + sx * step * 1.9f), cy + sy * 5f, angle(-60), 6.5f, 2f)
                    leaves.leaf(x(mid + sx * step * 1.75f), cy + sy * 12.5f, angle(35), 5.5f, 1.8f)
                    leaves.leaf(x(mid + sx * 2.5f), cy + sy * 13f, angle(125), 4.5f, 1.6f)
                }
                leaves.leaf(x(mid + sx * 5), cy, if (sign * sx > 0) 0f else PI.toFloat(), step * 2 - 6, 2.2f)
            }
            for (k in 0 until 8) flower.leaf(x(mid), cy, ((k + 0.5) * PI / 4).toFloat(), 7f, 2.1f)
        }
    }

    private fun Path.leaf(x: Float, y: Float, angle: Float, length: Float, width: Float) {
        val c = cos(angle)
        val s = sin(angle)
        fun px(u: Float, v: Float) = x + u * c - v * s
        fun py(u: Float, v: Float) = y + u * s + v * c
        fun curve(u1: Float, v1: Float, u2: Float, v2: Float, u3: Float) =
            cubicTo(px(u1, v1), py(u1, v1), px(u2, v2), py(u2, v2), px(u3, 0f), py(u3, 0f))
        moveTo(x, y)
        curve(length * 0.3f, width, length * 0.7f, width * 0.8f, length)
        curve(length * 0.7f, -width * 0.8f, length * 0.3f, -width, 0f)
        close()
    }

    /** Straight top and bottom with stepped, rounded ends. */
    private fun plaque(inset: Float) = Path().apply {
        val top = 3.5f + inset
        val bottom = h - 3.5f - inset
        val shoulder = 86f - inset
        val tip = 95f - inset
        fun end(side: Int, y0: Float, y1: Float, down: Int) {
            cubicTo(cx + side * shoulder, y0 + down * 5, cx + side * (shoulder + 4), y0 + down * 7, cx + side * tip, y0 + down * 8)
            lineTo(cx + side * tip, y1 - down * 8)
            cubicTo(cx + side * (shoulder + 4), y1 - down * 7, cx + side * shoulder, y1 - down * 5, cx + side * (shoulder - 3), y1)
        }
        moveTo(cx - shoulder + 3, top)
        lineTo(cx + shoulder - 3, top)
        end(1, top, bottom, 1)
        lineTo(cx - shoulder + 3, bottom)
        end(-1, bottom, top, -1)
        close()
    }
}
