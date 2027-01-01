package com.example.quran.features.welcome.presentation.getstarted

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.glassPaint
import com.example.quran.common.components.quran.AyahCard
import com.example.quran.common.components.quran.MiniPlayer
import com.example.quran.common.components.quran.ReciterRow
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.SurahInfo
import com.example.quran.features.surah.presentation.components.surahTitle

private const val ART_HEIGHT = 420f

/** The pictures are drawn for a height of 420 dp and scale with the screen. Their text does not follow the font size of the phone. */
@Composable
fun WelcomeArt(page: WelcomePage, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.joiningLine(page).clearAndSetSemantics {}) {
        val scale = maxHeight.value / ART_HEIGHT
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density * scale, fontScale = 1f)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when (page) {
                    WelcomePage.Read -> MushafPages()
                    WelcomePage.Listen -> Listening()
                    WelcomePage.Prayer -> Hearts()
                }
            }
        }
    }
}

/** One line through all pages, from the Mushaf to the small heart. Each page draws its part, so they meet while swiping. */
@Composable
private fun Modifier.joiningLine(page: WelcomePage): Modifier {
    val color = MaterialTheme.colorScheme.primary
    return drawWithCache {
        val rtl = layoutDirection == LayoutDirection.Rtl
        val (width, height) = size
        // Counted in pages from the first one, in the direction of swiping.
        fun x(pages: Float) = (pages - page.ordinal).let { if (rtl) 1 - it else it } * width
        fun y(part: Float) = part * height
        val heart = (0.5f + 88f / ART_HEIGHT * height / width).let { if (rtl) 1 - it else it }
        val line = Path().apply {
            moveTo(x(0.5f), y(0.75f))
            cubicTo(x(0.15f), y(0.98f), x(0.6f), y(1.08f), x(1f), y(0.94f))
            cubicTo(x(1.3f), y(0.835f), x(1.6f), y(1.06f), x(2f), y(0.94f))
            cubicTo(x(2 + heart * 0.45f), y(0.94f - heart * 0.135f), x(2 + heart), y(1.05f), x(2 + heart), y(0.79f))
        }
        val glow = Stroke(12.dp.toPx(), cap = StrokeCap.Round)
        val core = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
        onDrawBehind {
            clipRect(bottom = height + 24.dp.toPx()) {
                drawPath(line, color, alpha = 0.15f, style = glow)
                drawPath(line, color, alpha = 0.7f, style = core)
            }
        }
    }
}

/** The same page in both riwayat, in front of the sun. */
@Composable
private fun MushafPages() {
    val paint = glassPaint()
    Box(
        Modifier.fillMaxSize().drawBehind {
            val sun = center.copy(y = center.y - 5.dp.toPx())
            with(paint) { light(sun, 190.dp.toPx()) }
            drawCircle(paint.primary, 135.dp.toPx(), sun)
        }
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(Brush.verticalGradient(0.72f to Color.Black, 0.97f to Color.Transparent), blendMode = BlendMode.DstIn)
            },
        contentAlignment = Alignment.Center,
    ) {
        PrintedPage(R.drawable.onboarding_page_warsh, x = (-77).dp, degrees = 9f)
        PrintedPage(R.drawable.onboarding_page_hafs, x = 37.dp, degrees = -5f)
    }
}

@Composable
private fun PrintedPage(@DrawableRes image: Int, x: Dp, degrees: Float) {
    val shape = RoundedCornerShape(14.dp)
    Image(
        painter = painterResource(image),
        contentDescription = null,
        modifier = Modifier
            .absoluteOffset(x, 22.dp)
            .rotate(degrees)
            .size(226.dp, 396.dp)
            .shadow(16.dp, shape)
            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), shape),
    )
}

private val listenedSurah = SurahInfo(112, "الإِخلَاص", "Al-Ikhlāṣ", 4, medinan = false)
private const val LISTENED_AYAH = "قُلۡ هُوَ ٱللَّهُ أَحَدٌ"

/** The real components of the app: the chosen reciter, the ayah being recited and the player. */
@Composable
private fun Listening() {
    val paint = glassPaint()
    val reciter = stringResource(R.string.welcome_reciter)
    val surah = surahTitle(listenedSurah.name, listenedSurah.englishName)
    val card = MaterialTheme.shapes.large
    Box(Modifier.fillMaxSize().drawBehind { with(paint) { light(center, 190.dp.toPx()) } })
    Column(Modifier.width(342.dp), verticalArrangement = Arrangement.spacedBy(QuranSpacing.md)) {
        ReciterRow(reciter, stringResource(R.string.riwaya_hafs), selected = true, onSelect = {})
        AyahCard(1, LISTENED_AYAH, onPlayPause = {}, onBookmark = {}, onShare = {}, playing = true)
        MiniPlayer(
            title = stringResource(R.string.ayah_reference, surah, localizedDigits(1)),
            reciter = reciter,
            playing = true,
            progress = { 0.4f },
            onPlayPause = {},
            onPrevious = {},
            onNext = {},
            onOpen = {},
            modifier = Modifier.clip(card).border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), card),
        )
    }
    // Takes the taps, because this is only a picture. Swiping to the next page still works.
    Box(Modifier.fillMaxSize().pointerInput(Unit) {})
}

private const val HEART = "M100 176C38 134 0 98 0 55C0 23 24 0 53 0C73 0 91 11 100 29C109 11 127 0 147 0C176 0 200 23 200 55C200 98 162 134 100 176Z"

/** A heart of glass in front of the sun, with a small one beside it. */
@Composable
private fun Hearts() {
    val paint = glassPaint()
    Box(
        Modifier.fillMaxSize().drawWithCache {
            val middle = size.width / 2
            val sun = Offset(middle + 58.dp.toPx(), 145.dp.toPx())
            val large = heart(Offset(middle - 27.dp.toPx(), 220.dp.toPx()), 236.dp.toPx(), -8f)
            val small = heart(Offset(middle + 97.dp.toPx(), 292.dp.toPx()), 96.dp.toPx(), 12f)
            onDrawBehind {
                with(paint) {
                    light(sun, 130.dp.toPx())
                    sunBehindGlass(large, sun, 95.dp.toPx())
                }
                drawPath(small, paint.primary)
            }
        }
    )
}

private fun heart(center: Offset, width: Float, degrees: Float): Path {
    val scale = width / 200f
    return PathParser().parsePathString(HEART).toPath().apply {
        transform(
            Matrix().apply {
                translate(center.x, center.y)
                rotateZ(degrees)
                scale(scale, scale)
                translate(-100f, -88f)
            }
        )
    }
}
