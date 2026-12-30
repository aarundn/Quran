package com.example.quran.common.components.mushaf

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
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
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.MushafLine
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.MushafWord

private const val LINE_HEIGHT = 40f
private const val LINES_PER_PAGE = 15
private const val LARGEST_TEXT = 20f
internal const val BASELINE = 0.625f

/**
 * Shows the page as printed, so always from right to left and with Arabic digits. Null keeps the space of a page that is loading.
 * The printed lines fill the width at the medium size, so larger text runs on without them.
 * [recited] lies under glass, and [follow] scrolls to it. The printed lines are drawn with [shapes], or with the font without them.
 */
@Composable
fun MushafPage(
    number: Int,
    page: MushafPage?,
    surahTitle: String,
    modifier: Modifier = Modifier,
    textSize: AyahTextSize = AyahTextSize.Medium,
    bookmarked: Boolean = false,
    recited: AyahRef? = null,
    follow: Boolean = false,
    shapes: MushafShapes? = null,
    onTap: () -> Unit = {},
    onAyahLongPress: (AyahRef) -> Unit = {},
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
            } else if (textSize > AyahTextSize.Medium && shapes != null && LocalQuranFont.current == QuranFont.WarshEastern) {
                // The font of this text looks unlike the shapes. The one of Hafs looks the same.
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val fontSize = with(LocalDensity.current) { textSize.style.fontSize.toDp() }
                    val lineWidth = maxWidth / fontSize * MushafShapes.TEXT_SIZE
                    val lines = remember(page, shapes, lineWidth) { page.drawnLines(shapes).wrapped(lineWidth) }
                    PageLines(lines, shapes, recited, follow, onTap, onAyahLongPress)
                }
            } else if (textSize > AyahTextSize.Medium) {
                RunningText(page.lines, textSize, recited, follow, onTap, onAyahLongPress)
            } else {
                val lines = remember(page, shapes) { page.drawnLines(shapes) }
                PageLines(lines, shapes, recited, follow, onTap, onAyahLongPress, Modifier.fillMaxWidth(width))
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
private fun RunningText(
    lines: List<MushafLine>,
    textSize: AyahTextSize,
    recited: AyahRef?,
    follow: Boolean,
    onTap: () -> Unit,
    onAyahLongPress: (AyahRef) -> Unit,
) {
    val font = LocalQuranFont.current
    lines.forEachIndexed { index, line ->
        when (line) {
            is MushafLine.SurahTitle -> SurahTitleFrame("سُورَةُ ${line.surah.name}")
            MushafLine.Basmala -> AyahText(basmala(), textSize, textAlign = TextAlign.Center)
            is MushafLine.Words -> if (lines.getOrNull(index - 1) !is MushafLine.Words) {
                val words = remember(lines) {
                    lines.drop(index).takeWhile { it is MushafLine.Words }.filterIsInstance<MushafLine.Words>().flatMap { it.words }
                }
                RunningWords(words, font, textSize, line.centered, recited, follow, onTap, onAyahLongPress)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RunningWords(
    words: List<MushafWord>,
    font: QuranFont,
    textSize: AyahTextSize,
    centered: Boolean,
    recited: AyahRef?,
    follow: Boolean,
    onTap: () -> Unit,
    onAyahLongPress: (AyahRef) -> Unit,
) {
    val requester = remember { BringIntoViewRequester() }
    val density = LocalDensity.current
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val (text, starts) = remember(words, font) {
        val starts = mutableListOf<Int>()
        val text = buildString {
            words.forEach { word ->
                // The number of an ayah stays on the line of its last word.
                if (isNotEmpty()) append(if (word.isNumber) '\u00A0' else ' ')
                starts += length
                append(word.printed(font))
            }
        }
        text to starts.toList()
    }
    val first = words.indexOfFirst { it.ref == recited }
    val last = words.indexOfLast { it.ref == recited }
    val parts = remember(layout, text, first, last) {
        // The layout can still be the one of the text before.
        layout?.takeIf { first >= 0 && it.layoutInput.text.text == text }
            ?.lineParts(starts[first], starts.getOrNull(last + 1)?.minus(1) ?: text.length)
            .orEmpty()
    }
    LaunchedEffect(recited, follow) {
        if (!follow || first < 0) return@LaunchedEffect
        withFrameNanos { }
        layout?.let { requester.showLine(it.getLineTop(it.getLineForOffset(starts[first])), density) }
    }
    Text(
        text = text,
        style = textSize.style.copy(fontFamily = font.family),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = if (centered) TextAlign.Center else TextAlign.Justify,
        onTextLayout = { layout = it },
        modifier = Modifier
            .fillMaxWidth()
            .recitedGlass(parts)
            .bringIntoViewRequester(requester)
            .pointerInput(words, starts) {
                detectTapGestures(
                    onTap = { onTap() },
                    onLongPress = { touch ->
                        val offset = layout?.getOffsetForPosition(touch) ?: return@detectTapGestures
                        words.getOrNull(starts.indexOfLast { it <= offset })?.let { onAyahLongPress(it.ref) }
                    },
                )
            },
    )
}

private fun TextLayoutResult.lineParts(start: Int, end: Int): List<Rect> =
    (getLineForOffset(start)..getLineForOffset(end - 1)).map { line ->
        val words = getPathForRange(maxOf(start, getLineStart(line)), minOf(end, getLineEnd(line, visibleEnd = true))).getBounds()
        Rect(words.left, getLineTop(line), words.right, getLineBottom(line))
    }

private class DrawnLine(val line: MushafLine, val shape: LineShape?)

private fun MushafPage.drawnLines(shapes: MushafShapes?): List<DrawnLine> {
    val left = shapes?.lines(number).orEmpty().iterator()
    return lines.map { line ->
        val shape = when (line) {
            is MushafLine.SurahTitle -> null
            MushafLine.Basmala -> shapes?.basmala
            is MushafLine.Words -> if (left.hasNext()) left.next() else null
        }
        DrawnLine(line, shape)
    }
}

private fun List<DrawnLine>.wrapped(width: Float): List<DrawnLine> = flatMapIndexed { index, drawn ->
    when (val line = drawn.line) {
        is MushafLine.SurahTitle -> listOf(drawn)
        MushafLine.Basmala -> listOf(DrawnLine(line, drawn.shape?.centeredIn(width)))
        is MushafLine.Words -> if (getOrNull(index - 1)?.line is MushafLine.Words) {
            emptyList()
        } else {
            val block = drop(index).takeWhile { it.line is MushafLine.Words }
            val words = block.flatMap { (it.line as MushafLine.Words).words }
            val left = words.iterator()
            val textAlign = if (line.centered) TextAlign.Center else TextAlign.Justify
            block.flatMap { it.shape?.looseWords().orEmpty() }.wrapped(width, textAlign) { words[it].isNumber }.map { shape ->
                DrawnLine(MushafLine.Words(List(shape.words.size) { left.next() }, line.centered), shape)
            }
        }
    }
}

@Composable
private fun PageLines(
    drawnLines: List<DrawnLine>,
    shapes: MushafShapes?,
    recited: AyahRef?,
    follow: Boolean,
    onTap: () -> Unit,
    onAyahLongPress: (AyahRef) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lines = remember(drawnLines) { drawnLines.map { it.line } }
    val color = MaterialTheme.colorScheme.onSurface
    val font = LocalQuranFont.current
    val basmala = basmala()
    val measurer = rememberTextMeasurer(cacheSize = 0)
    // Width of the longest line for text of size 1, with an ordinary space between words.
    val widest = remember(lines, measurer, font, shapes) {
        if (shapes != null) return@remember 1f
        val sample = quranText(100, 200).copy(fontFamily = font.family)
        lines.filterIsInstance<MushafLine.Words>().maxOf { line ->
            measurer.measure(line.words.joinToString(" ") { it.printed(font) }, sample, softWrap = false)
                .let { it.size.width / with(it.layoutInput.density) { 100.sp.toPx() } }
        }
    }
    val recitedLines = lines.indices.filter { index -> (lines[index] as? MushafLine.Words)?.words.orEmpty().any { it.ref == recited } }
    val parts = remember(lines) { mutableStateMapOf<Int, Rect>() }
    Column(modifier.recitedGlass(recitedLines.mapNotNull { parts[it] })) {
        lines.forEachIndexed { index, line ->
            when (line) {
                is MushafLine.SurahTitle -> SurahTitleFrame("سُورَةُ ${line.surah.name}")
                MushafLine.Basmala -> PageLine(
                    words = listOf(basmala.forQuranFont(font)),
                    description = basmala,
                    centered = true,
                    font = font,
                    measurer = measurer,
                    color = color,
                    shapes = shapes,
                    line = drawnLines[index].shape,
                ) { LARGEST_TEXT * it / MUSHAF_WIDTH }
                is MushafLine.Words -> PageLine(
                    words = line.words.map { it.printed(font) },
                    description = line.words.joinToString(" ") { it.text },
                    centered = line.centered,
                    font = font,
                    measurer = measurer,
                    color = color,
                    shapes = shapes,
                    line = drawnLines[index].shape,
                    ayahs = line.words.map { it.ref },
                    recited = recited,
                    follow = follow && index == recitedLines.firstOrNull(),
                    onRecitedPlaced = { parts[index] = it },
                    onTap = onTap,
                    onAyahLongPress = onAyahLongPress,
                ) { minOf(it / widest, LARGEST_TEXT * it / MUSHAF_WIDTH) }
            }
        }
    }
}

// The King Fahd fonts draw the ornament of an ayah number around any digits, the other one around digits that follow U+06DD.
private fun MushafWord.printed(font: QuranFont): String =
    (if (isNumber && font == QuranFont.WarshEastern) "\u06DD$text" else text).forQuranFont(font)

private val MushafWord.ref get() = AyahRef(surah, ayah)

private val MushafWord.isNumber get() = text.all { it in '٠'..'٩' }

// Leaves room for the bars over the page.
@OptIn(ExperimentalFoundationApi::class)
private suspend fun BringIntoViewRequester.showLine(top: Float, density: Density) = with(density) {
    bringIntoView(Rect(0f, top - 80.dp.toPx(), 1f, top + 280.dp.toPx()))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PageLine(
    words: List<String>,
    description: String,
    centered: Boolean,
    font: QuranFont,
    measurer: TextMeasurer,
    color: Color,
    shapes: MushafShapes?,
    line: LineShape?,
    ayahs: List<AyahRef> = emptyList(),
    recited: AyahRef? = null,
    follow: Boolean = false,
    onRecitedPlaced: (Rect) -> Unit = {},
    onTap: () -> Unit = {},
    onAyahLongPress: (AyahRef) -> Unit = {},
    fontPx: (width: Float) -> Float,
) {
    val requester = remember { BringIntoViewRequester() }
    val density = LocalDensity.current
    val lineWidth = line?.width ?: MushafShapes.WIDTH
    val lefts = remember(words) { FloatArray(words.size) }
    val rights = remember(words) { FloatArray(words.size) }
    var top by remember { mutableFloatStateOf(0f) }
    val first = ayahs.indexOfFirst { it == recited }
    val last = ayahs.indexOfLast { it == recited }
    LaunchedEffect(recited, follow) {
        if (!follow) return@LaunchedEffect
        withFrameNanos { }
        requester.showLine(0f, density)
    }
    val touch = if (ayahs.isEmpty()) Modifier else Modifier.pointerInput(ayahs, lefts) {
        detectTapGestures(
            onTap = { onTap() },
            onLongPress = { touch ->
                // The words go from right to left.
                val word = lefts.indexOfFirst { it <= touch.x }
                onAyahLongPress(ayahs.getOrElse(word) { ayahs.last() })
            },
        )
    }
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(MUSHAF_WIDTH / LINE_HEIGHT * lineWidth / MushafShapes.WIDTH)
            .onPlaced { top = it.positionInParent().y }
            .bringIntoViewRequester(requester)
            .then(touch)
            .semantics { contentDescription = description }
            .drawWithCache {
                val drawWords: DrawScope.() -> Unit
                if (shapes != null && line != null) {
                    val unit = size.width / lineWidth
                    if (ayahs.isNotEmpty()) line.words.forEachIndexed { index, word ->
                        lefts[index] = word.left * unit
                        rights[index] = word.right * unit
                    }
                    val paths = line.words.map { shapes.path(it, line, unit, baseline = size.height * BASELINE) }
                    drawWords = { paths.forEach { drawPath(it, color) } }
                } else {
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
                    var right = size.width - margin
                    parts.forEachIndexed { index, part ->
                        rights[index] = right
                        lefts[index] = right - part.size.width
                        right = lefts[index] - gap
                    }
                    drawWords = {
                        parts.forEachIndexed { index, part ->
                            drawText(part, topLeft = Offset(lefts[index], (size.height - part.size.height) / 2))
                        }
                    }
                }
                // The places of the words are only known here.
                if (first >= 0) onRecitedPlaced(Rect(lefts[last], top, rights[first], top + size.height))
                onDrawBehind { drawWords() }
            }
    )
}
