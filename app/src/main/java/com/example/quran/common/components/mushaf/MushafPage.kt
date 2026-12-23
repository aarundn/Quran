package com.example.quran.common.components.mushaf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quran.R
import com.example.quran.common.components.quran.AyahText
import com.example.quran.common.components.quran.basmala
import com.example.quran.common.components.quran.forQuranFont
import com.example.quran.common.components.quran.toArabicDigits
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.LocalQuranFont
import com.example.quran.core.ui.theme.QuranFont
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.quranText
import com.example.quran.domain.model.MushafLine
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.MushafWord

private const val LINE_HEIGHT = 40f
private const val LINES_PER_PAGE = 15
private const val LARGEST_TEXT = 20f

/**
 * Shows the page as printed, so always from right to left and with Arabic digits. Null keeps the space of a page that is loading.
 * The printed lines fill the width at the medium size, so larger text runs on without them.
 */
@Composable
fun MushafPage(
    number: Int,
    page: MushafPage?,
    surahTitle: String,
    modifier: Modifier = Modifier,
    textSize: AyahTextSize = AyahTextSize.Medium,
    bookmarked: Boolean = false,
) {
    val type = MaterialTheme.typography
    val colors = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier.fillMaxWidth().background(colors.surface).padding(horizontal = 14.dp, vertical = QuranSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(surahTitle, style = type.bodySmall, color = colors.onSurfaceVariant)
                if (bookmarked) Ribbon()
                Text(
                    page?.let { stringResource(R.string.mushaf_juz, it.juz.toArabicDigits()) }.orEmpty(),
                    style = type.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            val width = when (textSize) {
                AyahTextSize.ExtraSmall -> 0.8f
                AyahTextSize.Small -> 0.9f
                else -> 1f
            }
            if (page == null) {
                Spacer(Modifier.fillMaxWidth(width).aspectRatio(MUSHAF_WIDTH / (LINE_HEIGHT * LINES_PER_PAGE)))
            } else if (textSize > AyahTextSize.Medium) {
                RunningText(page.lines, textSize)
            } else {
                PageLines(page.lines, Modifier.fillMaxWidth(width))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md), verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(Modifier.weight(1f), color = colors.outlineVariant)
                Text(number.toArabicDigits(), style = type.bodySmall, color = colors.onSurface)
                HorizontalDivider(Modifier.weight(1f), color = colors.outlineVariant)
            }
        }
    }
}

@Composable
private fun Ribbon() {
    val color = MaterialTheme.colorScheme.primary
    val description = stringResource(R.string.page_marked)
    Spacer(
        Modifier.size(12.dp, 18.dp).semantics { contentDescription = description }.drawBehind {
            val ribbon = Path().apply {
                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(size.width / 2, size.height - size.width / 2)
                lineTo(0f, size.height)
                close()
            }
            drawPath(ribbon, color)
        }
    )
}

@Composable
private fun RunningText(lines: List<MushafLine>, textSize: AyahTextSize) {
    val font = LocalQuranFont.current
    lines.forEachIndexed { index, line ->
        when (line) {
            is MushafLine.SurahTitle -> SurahTitleFrame("سُورَةُ ${line.surah.name}")
            MushafLine.Basmala -> AyahText(basmala(), textSize, textAlign = TextAlign.Center)
            is MushafLine.Words -> if (lines.getOrNull(index - 1) !is MushafLine.Words) {
                val text = remember(lines, font) {
                    lines.drop(index).takeWhile { it is MushafLine.Words }.filterIsInstance<MushafLine.Words>()
                        .flatMap { it.words }
                        // The number of an ayah stays on the line of its last word.
                        .fold("") { text, word -> text + (if (word.isNumber) "\u00A0" else " ") + word.printed(font) }
                        .trim()
                }
                AyahText(text, textSize, textAlign = if (line.centered) TextAlign.Center else TextAlign.Justify)
            }
        }
    }
}

@Composable
private fun PageLines(lines: List<MushafLine>, modifier: Modifier) {
    val color = MaterialTheme.colorScheme.onSurface
    val font = LocalQuranFont.current
    val basmala = basmala()
    val measurer = rememberTextMeasurer(cacheSize = 0)
    // Width of the longest line for text of size 1, with an ordinary space between words.
    val widest = remember(lines, measurer, font) {
        val sample = quranText(100, 200).copy(fontFamily = font.family)
        lines.filterIsInstance<MushafLine.Words>().maxOf { line ->
            measurer.measure(line.words.joinToString(" ") { it.printed(font) }, sample, softWrap = false)
                .let { it.size.width / with(it.layoutInput.density) { 100.sp.toPx() } }
        }
    }
    Column(modifier) {
        lines.forEach { line ->
            when (line) {
                is MushafLine.SurahTitle -> SurahTitleFrame("سُورَةُ ${line.surah.name}")
                MushafLine.Basmala -> PageLine(listOf(basmala.forQuranFont(font)), basmala, true, font, measurer, color) { LARGEST_TEXT * it / MUSHAF_WIDTH }
                is MushafLine.Words -> PageLine(
                    words = line.words.map { it.printed(font) },
                    description = line.words.joinToString(" ") { it.text },
                    centered = line.centered,
                    font = font,
                    measurer = measurer,
                    color = color,
                ) { minOf(it / widest, LARGEST_TEXT * it / MUSHAF_WIDTH) }
            }
        }
    }
}

// The Maghribi font draws the ornament of an ayah number around any digits, the others around digits that follow U+06DD.
private fun MushafWord.printed(font: QuranFont): String =
    (if (isNumber && font != QuranFont.WarshMaghribi) "\u06DD$text" else text).forQuranFont(font)

private val MushafWord.isNumber get() = text.all { it in '٠'..'٩' }

@Composable
private fun PageLine(
    words: List<String>,
    description: String,
    centered: Boolean,
    font: QuranFont,
    measurer: TextMeasurer,
    color: Color,
    fontPx: (width: Float) -> Float,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(MUSHAF_WIDTH / LINE_HEIGHT)
            .semantics { contentDescription = description }
            .drawWithCache {
                val style = quranText(17, 40).copy(
                    fontFamily = font.family,
                    fontSize = fontPx(size.width).toSp(),
                    lineHeight = size.height.toSp(),
                    color = color,
                )
                val parts = words.map { measurer.measure(it, style, softWrap = false) }
                val free = size.width - parts.sumOf { it.size.width }
                val gaps = (parts.size - 1).coerceAtLeast(1)
                val gap = if (centered) measurer.measure(" ", style).size.width.toFloat() else free / gaps
                val margin = if (centered) (free - gap * (parts.size - 1)) / 2 else 0f
                onDrawBehind {
                    var right = size.width - margin
                    for (part in parts) {
                        right -= part.size.width
                        drawText(part, topLeft = Offset(right, (size.height - part.size.height) / 2))
                        right -= gap
                    }
                }
            }
    )
}
