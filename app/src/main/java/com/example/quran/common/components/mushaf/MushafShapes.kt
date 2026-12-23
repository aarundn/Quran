package com.example.quran.common.components.mushaf

import android.content.Context
import android.graphics.Matrix
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.platform.LocalContext
import com.example.quran.core.ui.theme.QuranFont
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.Buffer
import java.nio.ByteBuffer
import android.graphics.Path as AndroidPath

/**
 * The words of a Mushaf as drawn shapes, because Android cannot stretch letters to fill a line as the print does.
 * Made from the Madina font of DigitalKhatt (SIL Open Font License) for the lines of `hafs_lines.txt` and `warsh_lines.txt`.
 *
 * The file holds the glyphs, then the words made of them, then the lines of the basmala and of pages 1 to 604.
 * Lengths are in units of which [WIDTH] fill a line, and heights go up from the baseline.
 */
class MushafShapes(file: ByteArray) {

    private val data = ByteBuffer.wrap(file)
    private val glyphStarts = IntArray(data.getShort().toInt()) { data.position().also { skipGlyph() } }
    private val wordStarts = IntArray(data.getShort().toInt()) { data.position().also { skip(data.get().toInt() * GLYPH_IN_WORD) } }
    private val pages = List(PAGES) { List(data.get().toInt()) { readLine() } }
    private val glyphs = arrayOfNulls<AndroidPath>(glyphStarts.size)

    val basmala: LineShape = pages[0].single()

    /** The lines with words of an ayah, so without titles and basmalas. */
    fun lines(page: Int): List<LineShape> = pages[page]

    /** Draws [word] on a line where one unit is [unit] pixels. */
    fun path(word: WordShape, line: LineShape, unit: Float, baseline: Float): Path {
        val path = AndroidPath()
        val matrix = Matrix()
        val start = wordStarts[word.id]
        repeat(data.get(start).toInt()) { index ->
            val at = start + 1 + index * GLYPH_IN_WORD
            val x = word.left + data.getShort(at + 2) * line.scaleX
            matrix.setScale(line.scaleX * unit, -unit)
            matrix.postTranslate(x * unit, baseline - data.getShort(at + 4) * unit)
            path.addPath(glyph(data.getShort(at).toInt()), matrix)
        }
        return path.asComposePath()
    }

    private fun glyph(id: Int): AndroidPath = glyphs[id] ?: readGlyph(glyphStarts[id]).also { glyphs[id] = it }

    private fun readGlyph(start: Int): AndroidPath {
        val path = Path()
        var at = start + 2
        fun next() = data.getShort(at).toFloat().also { at += 2 }
        repeat(data.getShort(start).toInt()) {
            when (data.get(at++).toInt()) {
                MOVE -> path.moveTo(next(), next())
                LINE -> path.lineTo(next(), next())
                CURVE -> path.cubicTo(next(), next(), next(), next(), next(), next())
                else -> path.close()
            }
        }
        return path.asAndroidPath()
    }

    private fun readLine(): LineShape {
        val scaleX = data.getShort() / 10_000f
        return LineShape(scaleX, List(data.get().toInt()) { WordShape(data.getShort().toInt(), data.getShort().toInt(), data.getShort().toInt()) })
    }

    private fun skipGlyph() = repeat(data.getShort().toInt()) {
        when (data.get().toInt()) {
            MOVE, LINE -> skip(4)
            CURVE -> skip(12)
            else -> Unit
        }
    }

    // ByteBuffer has its own position(Int) only since Android 9.
    private fun skip(bytes: Int) {
        (data as Buffer).position(data.position() + bytes)
    }

    companion object {
        const val WIDTH = 17_000f
        const val TEXT_SIZE = 1_000f
        private const val PAGES = 605
        private const val GLYPH_IN_WORD = 6
        private const val MOVE = 0
        private const val LINE = 1
        private const val CURVE = 2
    }
}

/** [width] is less than that of the print for larger text. */
class LineShape(val scaleX: Float, val words: List<WordShape>, val width: Float = MushafShapes.WIDTH)

class WordShape(val left: Int, val right: Int, val id: Int)

private const val WORD_GAP = 200f

/** Puts the words on new lines of [width], for larger text. The number of an ayah stays with its last word. */
fun List<LineShape>.wrapped(width: Float, centered: Boolean, isNumber: (word: Int) -> Boolean): List<LineShape> {
    val words = flatMap { line -> line.words.map { WordShape(0, ((it.right - it.left) / line.scaleX).toInt(), it.id) } }
    val rows = mutableListOf<MutableList<WordShape>>()
    var used = 0f
    var index = 0
    while (index < words.size) {
        val together = words.subList(index, if (index + 1 < words.size && isNumber(index + 1)) index + 2 else index + 1)
        val needed = together.sumOf { it.right } + WORD_GAP * together.size
        if (rows.isEmpty() || used + needed - WORD_GAP > width) {
            rows.add(mutableListOf())
            used = 0f
        }
        rows.last().addAll(together)
        used += needed
        index += together.size
    }
    return rows.mapIndexed { row, shapes ->
        val gaps = shapes.size - 1
        val ink = shapes.sumOf { it.right }
        val natural = ink + WORD_GAP * gaps
        val rowWidth = maxOf(width, natural)
        val fills = !centered && row < rows.lastIndex && gaps > 0
        val gap = if (fills) (rowWidth - ink) / gaps else WORD_GAP
        var right = if (centered) (rowWidth + natural) / 2 else rowWidth
        val placed = shapes.map { word ->
            WordShape((right - word.right).toInt(), right.toInt(), word.id).also { right -= word.right + gap }
        }
        LineShape(1f, placed, rowWidth)
    }
}

/** The same line in the middle of [width]. */
fun LineShape.centeredIn(width: Float): LineShape {
    val newWidth = maxOf(width, (words.first().right - words.last().left).toFloat())
    val shift = ((newWidth - this.width) / 2).toInt()
    return LineShape(scaleX, words.map { WordShape(it.left + shift, it.right + shift, it.id) }, newWidth)
}

private val QuranFont.shapesFile: String?
    get() = when (this) {
        QuranFont.Hafs -> "mushaf/hafs_shapes.bin"
        QuranFont.WarshEastern -> "mushaf/warsh_shapes.bin"
        QuranFont.WarshMaghribi -> null
    }

val QuranFont.hasShapes: Boolean get() = shapesFile != null

/** Null while loading, and for a font without shapes. */
@Composable
fun rememberMushafShapes(font: QuranFont): MushafShapes? {
    val context = LocalContext.current
    val shapes by produceState<MushafShapes?>(null, font) {
        value = null
        value = font.shapesFile?.let { context.readShapes(it) }
    }
    return shapes
}

private suspend fun Context.readShapes(file: String) = withContext(Dispatchers.IO) {
    MushafShapes(assets.open(file).use { it.readBytes() })
}
