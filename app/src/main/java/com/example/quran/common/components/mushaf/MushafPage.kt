package com.example.quran.common.components.mushaf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quran.common.components.quran.toArabicDigits
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.quranText

/** One of the 15 lines of a printed page. */
@Immutable
sealed interface MushafLine {
    data class Title(val text: String) : MushafLine
    data class Bismillah(val text: String) : MushafLine
    /** Words in reading order. The number of an ayah counts as a word: "۝١". */
    data class Words(val words: List<String>) : MushafLine
}

@Immutable
data class MushafPageContent(
    val number: Int,
    val surahName: String,
    val juzName: String,
    val lines: List<MushafLine>,
)

/**
 * A page with the same lines as the printed Mushaf. The longest line decides the size of the text,
 * so no line ever wraps, and the other lines spread their words until both edges meet.
 * Place pages under each other in a LazyColumn for vertical reading.
 */
@Composable
fun MushafPage(page: MushafPageContent, modifier: Modifier = Modifier) {
    val type = MaterialTheme.typography
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer(cacheSize = 0)
    // Width of the longest line for text of size 1, with an ordinary space between words.
    val widest = remember(page, measurer) {
        val sample = quranText(100, 200)
        page.lines.filterIsInstance<MushafLine.Words>().maxOfOrNull { line ->
            measurer.measure(line.words.joinToString(" "), sample, softWrap = false).let { it.size.width / with(it.layoutInput.density) { 100.sp.toPx() } }
        } ?: (MUSHAF_WIDTH / 17)
    }
    Column(
        modifier = modifier.fillMaxWidth().background(colors.surface).padding(horizontal = 14.dp, vertical = QuranSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(page.surahName, style = type.bodySmall, color = colors.onSurfaceVariant)
            Text(page.juzName, style = type.bodySmall, color = colors.onSurfaceVariant)
        }
        Column {
            page.lines.forEach { line ->
                when (line) {
                    is MushafLine.Title -> SurahTitleFrame(line.text)
                    is MushafLine.Bismillah -> PageLine(listOf(line.text), line.text, measurer, colors.onSurface) { 20f * it / MUSHAF_WIDTH }
                    is MushafLine.Words -> PageLine(line.words, line.words.joinToString(" "), measurer, colors.onSurface) { it / widest }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md), verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), color = colors.outlineVariant)
            Text(page.number.toArabicDigits(), style = type.bodySmall, color = colors.onSurface)
            HorizontalDivider(Modifier.weight(1f), color = colors.outlineVariant)
        }
    }
}

/** Draws words from the right edge to the left edge; a single text is centered. */
@Composable
private fun PageLine(
    words: List<String>,
    description: String,
    measurer: TextMeasurer,
    color: Color,
    fontPx: (width: Float) -> Float,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(MUSHAF_WIDTH / 40f)
            .semantics { contentDescription = description }
            .drawWithCache {
                val style = quranText(17, 40).copy(
                    fontSize = fontPx(size.width).toSp(),
                    lineHeight = size.height.toSp(),
                    color = color,
                )
                val parts = words.map { measurer.measure(it, style, softWrap = false) }
                val free = size.width - parts.sumOf { it.size.width }
                val gap = if (parts.size > 1) free / (parts.size - 1) else 0f
                onDrawBehind {
                    var right = if (parts.size > 1) size.width else size.width - free / 2
                    for (part in parts) {
                        right -= part.size.width
                        drawText(part, topLeft = Offset(right, (size.height - part.size.height) / 2))
                        right -= gap
                    }
                }
            }
    )
}
