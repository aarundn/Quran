package com.example.quran.common.components.quran

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.quran.common.components.QuranIcon
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.OnBlueCard
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Outlines of the star that spread out from a point and fade, behind the content of a blue card. */
@Composable
internal fun Modifier.starRipple(vararg rings: Pair<Dp, Float>, centerFromCorner: Dp? = null): Modifier {
    // One painter for each ring: a painter keeps only the last size it was drawn at.
    val stars = rings.map { painterResource(QuranIcons.StarFrame) }
    return drawBehind {
        // The number sits in the top corner on the far side of the text, so on the left in Arabic.
        val corner = centerFromCorner?.toPx()
        val x = when {
            corner == null -> size.width / 2
            layoutDirection == LayoutDirection.Rtl -> corner
            else -> size.width - corner
        }
        val y = corner ?: (size.height / 2)
        rings.forEachIndexed { i, (diameter, alpha) ->
            val star = Size(diameter.toPx(), diameter.toPx() * 36 / 37)
            translate(x - star.width / 2, y - star.height / 2) {
                with(stars[i]) { draw(star, alpha, ColorFilter.tint(OnBlueCard)) }
            }
        }
    }
}

/** Ripple around the surah number of a card, whose padding is 16 and whose star is 72 wide. */
@Composable
internal fun Modifier.numberRipple(): Modifier =
    starRipple(112.dp to 0.28f, 176.dp to 0.16f, 256.dp to 0.09f, centerFromCorner = 52.dp)

/** Surah number inside the star, on a blue card. */
@Composable
internal fun SurahNumberStar(number: Int, modifier: Modifier = Modifier) {
    Box(modifier.size(72.dp), contentAlignment = Alignment.Center) {
        QuranIcon(QuranIcons.StarFrame, tint = OnBlueCard, size = 72.dp)
        Text(localizedDigits(number), style = MaterialTheme.typography.titleLarge, color = OnBlueCard)
    }
}

private const val BOOK_COVER = "M4 14C24 4 52 4 70 13C88 4 116 4 136 14V120H4Z"
private const val BOOK_RIGHT = "M132 10C112 1 86 2 70 11V120H132Z"
private const val BOOK_LEFT = "M8 10C28 1 54 2 70 11V120H8Z"
private const val BOOK_WIDTH = 140
private const val BOOK_SHOWN = 104

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

/** Open Mushaf that rises from the bottom edge of a card. Its pages are framed like the opening pages of a printed one. */
@Composable
internal fun OpenMushafArt(modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.primary
    val paper = MaterialTheme.colorScheme.surface
    val cover = remember { path(BOOK_COVER) }
    val pages = remember { listOf(path(BOOK_LEFT), path(BOOK_RIGHT)) }
    val star = remember { starPath() }
    Spacer(
        modifier
            .size(BOOK_WIDTH.dp, BOOK_SHOWN.dp)
            .drawBehind {
                scale(1.dp.toPx(), pivot = Offset.Zero) {
                    drawPath(cover, ink, alpha = 0.25f)
                    pages.forEach {
                        drawPath(it, paper)
                        drawPath(it, ink, style = Stroke(1.5f))
                    }
                    for (x in listOf(16f, 78f)) {
                        drawRect(ink, Offset(x, 19f), Size(46f, 101f), style = Stroke(1.5f))
                        drawRect(ink, Offset(x + 3, 22f), Size(40f, 98f), alpha = 0.12f)
                        drawRect(ink, Offset(x + 3, 22f), Size(40f, 11f))
                        drawRect(paper, Offset(x + 13, 26f), Size(20f, 3f))
                        translate(x + 23, 66f) {
                            scale(21f, pivot = Offset.Zero) { drawPath(star, ink) }
                            scale(18f, pivot = Offset.Zero) { drawPath(star, paper) }
                            for ((y, width) in listOf(-7f to 14f, -2.5f to 20f, 2f to 20f, 6.5f to 14f)) {
                                drawRect(ink, Offset(-width / 2, y), Size(width, 2f), alpha = 0.5f)
                            }
                        }
                        drawRect(ink, Offset(x + 3, 99f), Size(40f, 11f))
                    }
                }
            }
    )
}

/** Solid eight-pointed star with a radius of 1, around the origin. */
private fun starPath() = Path().apply {
    for (i in 0 until 16) {
        val radius = if (i % 2 == 0) 1f else 0.765f
        val angle = i * PI.toFloat() / 8
        val x = radius * sin(angle)
        val y = -radius * cos(angle)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
