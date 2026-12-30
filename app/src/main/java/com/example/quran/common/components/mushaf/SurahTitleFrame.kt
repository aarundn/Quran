package com.example.quran.common.components.mushaf

import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.quran.core.ui.theme.SurahTitlesFont
import com.example.quran.domain.model.SurahInfo
import android.graphics.Path as AndroidPath

internal const val MUSHAF_WIDTH = 362f
private const val TITLE_HEIGHT = 44f
private const val NAME_SIZE = 24f
private const val NAME_WIDTH = 160f
private const val NAME_HEIGHT = 29f

/** [SurahTitlesFont] holds the written title of each surah as one letter, from here on. */
private const val FIRST_TITLE = 0xF100

/** The title of a surah as in the Madinah Mushaf: the name in a plaque, between two medallions and two panels of leaves. */
@Composable
fun SurahTitleFrame(surah: SurahInfo, modifier: Modifier = Modifier) {
    val title = "سُورَةُ ${surah.name}"
    val colors = MaterialTheme.colorScheme
    val typeface by LocalFontFamilyResolver.current.resolve(SurahTitlesFont)
    val name = remember(surah.number, typeface) { namePath(surah.number, typeface as Typeface) }
    val ornament = remember { TitleOrnament() }
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(MUSHAF_WIDTH / TITLE_HEIGHT)
            .semantics { contentDescription = title; heading() }
            .drawBehind {
                scale(size.width / MUSHAF_WIDTH, pivot = Offset.Zero) {
                    with(ornament) { draw(colors.primary, colors.surface) }
                    drawPath(name, colors.onSurface)
                }
            }
    )
}

/** The name in the middle of the plaque. It is a shape, because only its real bounds keep high and deep letters off the lines. */
private fun namePath(surah: Int, typeface: Typeface): Path {
    val title = (FIRST_TITLE + surah - 1).toChar().toString()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textSize = 100f
    }
    val path = AndroidPath().also { paint.getTextPath(title, 0, title.length, 0f, 0f, it) }
    val bounds = RectF().also { path.computeBounds(it, true) }
    if (bounds.isEmpty) return path.asComposePath()
    val scale = minOf(NAME_SIZE / paint.textSize, NAME_WIDTH / bounds.width(), NAME_HEIGHT / bounds.height())
    path.transform(
        Matrix().apply {
            setTranslate(-bounds.centerX(), -bounds.centerY())
            postScale(scale, scale)
            postTranslate(MUSHAF_WIDTH / 2, TITLE_HEIGHT / 2)
        }
    )
    return path.asComposePath()
}

/** Holds the upper half of the left end, with heights from the middle line. The rest is this mirrored. */
private class TitleOrnament {
    private val vine = path("M57 0C52 -1 53 -8 47.5 -11.5C42 -15 33 -15.5 29 -10C25 -4.5 24 3.5 18.5 7C13.5 10 8.5 7.5 9 3.5")
    private val leaves = listOf(
        "M27 -10.5C23 -9.5 21.5 -6.5 17 -6.5C14 -6.5 12.5 -8.5 10.5 -8C8.5 -7.5 9 -5 7 -4.5C5 -4.2 4.8 -7 6.3 -8.5C4.6 -9.8 4.6 -12.3 6.5 -13" +
            "C5 -14.5 5.5 -16.8 8 -16.8C10.5 -16.8 11 -14.5 13 -14.3C15 -14.2 16 -16.8 19 -16.8C22.5 -16.8 22 -13.5 27 -10.5Z",
        "M31 -12.5C32 -16 36 -17 40 -16.8C44 -16.6 46 -15 49 -15.3C51.5 -15.5 53 -17 56 -16.8C55.5 -14.5 54 -13 52 -12.5" +
            "C53.5 -11.5 55.5 -11.5 57 -12C56 -9 53 -7.5 50 -8.8C46 -10.5 42 -13 38 -13C35 -13 33 -12.5 31 -12.5Z",
        "M10.5 0.2C12.5 -4 17 -4.3 21 0.2Z",
        "M5.2 0.2C5.2 -1.5 6 -2.8 7.8 -3.3C8 -1.8 8.5 -0.8 9.5 0.2Z",
        "M57.5 -16.8C57 -14 58 -12 60.5 -10.5C62 -13.5 65 -15.5 69.5 -16.8Z",
        "M50.5 -6.8C52.5 -7.8 55 -7.8 57.8 -9.5C58 -6.5 57 -4.3 54.5 -3.2C53.5 -4.8 52.5 -6 50.5 -6.8Z",
        "M84.5 -16.8C82.5 -13.5 84.5 -10 87.5 -7.5C88.5 -11 91.5 -14.5 97.5 -16.8Z",
    ).map(::path)
    private val veins = path("M10 -12C14 -10 19 -12 23 -11.5M36 -15C41 -15.2 45 -13 50 -11.5")
    private val petals = listOf(
        "M38 0C33.5 -4.5 34.5 -11 39.5 -12C44.5 -11.5 47 -8 45.5 -5C44.5 -2.5 41.5 -1 38 0Z",
        "M38 0C34.5 -1.5 31 -4.5 31.5 -8C34 -9 37 -7 38.3 -4Z",
        "M38 0.2C41.5 -4 45.5 -5.8 49.5 -4.3C49 -2.3 50 -1 52.5 0.2Z",
        "M38 0.2C34.5 -3.2 31 -2.9 28 0.2Z",
    ).map(::path)
    private val collar = path(
        "M55.5 0C58 -1.5 58 -4 58.7 -6.5C59.8 -8.2 60 -10.5 59.8 -13C62.5 -12.8 64.5 -13.4 66.5 -14.5C70 -16 71.5 -16 74.8 -17.5" +
            "C78 -16 79.5 -16 83 -14.5C85 -11 88 -7 90.5 0.2L55.5 0.2Z"
    )
    private val plaqueEdge = "M181 -20L108 -20C105 -20 105 -17 101.5 -16.5C94 -15 89 -8 89 0.2"
    private val plaque = path(plaqueEdge + "L181 0.2Z")
    private val plaqueLines = path(plaqueEdge + "M181 -17.1L109.7 -17.1C106.7 -17.1 106.2 -14.1 103 -13.6C96.9 -12.1 91.9 -5.1 91.9 0.2")

    fun DrawScope.draw(ink: Color, paper: Color) {
        drawRect(paper, size = Size(MUSHAF_WIDTH, TITLE_HEIGHT))
        translate(top = TITLE_HEIGHT / 2) {
            drawEnd(ink, paper)
            scale(-1f, 1f, Offset(MUSHAF_WIDTH / 2, 0f)) { drawEnd(ink, paper) }
        }
        drawRect(ink, Offset(1f, 1f), Size(MUSHAF_WIDTH - 2, TITLE_HEIGHT - 2), style = Stroke(2f))
    }

    private fun DrawScope.drawEnd(ink: Color, paper: Color) {
        drawRect(ink, Offset(4.5f, -17.3f), Size(104f, 34.6f))
        mirrored {
            drawPath(vine, ink, style = line(4.4f))
            drawPath(vine, paper, style = line(2.8f))
        }
        mirrored {
            leaves.forEach { drawOutlined(it, ink, paper, 0.9f) }
            drawPath(veins, ink, style = line(0.6f))
        }
        mirrored { petals.forEach { drawOutlined(it, ink, paper, 0.8f) } }
        drawCircle(ink, 1.7f, Offset(38f, 0f))
        mirrored { drawPath(collar, ink, style = line(1.8f)) }
        mirrored { drawPath(collar, paper) }
        drawCircle(ink, 13.4f, Offset(74.8f, 0f), style = Stroke(1f))
        mirrored { drawPath(plaque, paper) }
        mirrored { drawPath(plaqueLines, ink, style = line(1f)) }
    }

    private fun DrawScope.drawOutlined(path: Path, ink: Color, paper: Color, width: Float) {
        drawPath(path, paper)
        drawPath(path, ink, style = line(width))
    }

    private inline fun DrawScope.mirrored(draw: DrawScope.() -> Unit) {
        draw()
        scale(1f, -1f, Offset.Zero) { draw() }
    }

    private fun line(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

    private fun path(data: String) = PathParser().parsePathString(data).toPath()
}
