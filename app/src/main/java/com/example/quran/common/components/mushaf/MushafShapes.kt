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
import androidx.compose.ui.text.style.TextAlign
import com.example.quran.core.ui.theme.QuranFont
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.Buffer
import java.nio.ByteBuffer
import java.util.zip.CRC32
import android.graphics.Path as AndroidPath

/**
 * The words of a Mushaf as drawn shapes, because Android cannot stretch letters to fill a line as the print does.
 * Made from the Madina font of DigitalKhatt (SIL Open Font License) for the lines of `hafs_lines.txt` and `warsh_lines.txt`.
 *
 * The file holds the glyphs, then the words made of them, then the lines of the basmala and of pages 1 to 604.
 * The one of Warsh ends with the words of its text, by the CRC-32 of their spelling, without stretched letters.
 * Lengths are in units of which [WIDTH] fill a line, and heights go up from the baseline.
 */
class MushafShapes(file: ByteArray) {

    private val data = ByteBuffer.wrap(file)
    private val glyphStarts = IntArray(data.getShort().toInt()) { data.position().also { skipGlyph() } }
    private val wordStarts = IntArray(data.getUnsignedShort()) { data.position().also { skip(data.get().toInt() * GLYPH_IN_WORD) } }
    private val pages = List(PAGES) { List(data.get().toInt()) { readLine() } }
    private val spellings: IntArray
    private val spelledWords: List<WordShape>
    private val glyphs = arrayOfNulls<AndroidPath>(glyphStarts.size)

    init {
        val count = if (data.hasRemaining()) data.getUnsignedShort() else 0
        spellings = IntArray(count)
        spelledWords = List(count) {
            spellings[it] = data.getInt()
            WordShape(0, data.getShort().toInt(), data.getUnsignedShort())
        }
    }

    val basmala: LineShape = pages[0].single()

    /** The lines with words of an ayah, so without titles and basmalas. */
    fun lines(page: Int): List<LineShape> = pages[page]

    /** The shape of a word of the text as it is spelled there, or null. */
    fun word(spelling: String): WordShape? {
        val crc = CRC32().apply { update(spelling.replace("\u200F", "").toByteArray()) }.value.toInt()
        return spelledWords.getOrNull(spellings.binarySearch(crc))
    }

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

    private fun ByteBuffer.getUnsignedShort(): Int = getShort().toInt() and 0xFFFF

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
class LineShape(val scaleX: Float, val words: List<WordShape>, val width: Float = MushafShapes.WIDTH) {

    /** The words in their full width, to put them on other lines. */
    fun looseWords(): List<WordShape> = words.map { WordShape(0, ((it.right - it.left) / scaleX).toInt(), it.id) }
}

class WordShape(val left: Int, val right: Int, val id: Int)

private const val WORD_GAP = 200f

/** Puts the words on lines of [width]. The number of an ayah stays with its last word. */
fun List<WordShape>.wrapped(width: Float, textAlign: TextAlign, isNumber: (word: Int) -> Boolean = { false }): List<LineShape> {
    val words = this
    val centered = textAlign == TextAlign.Center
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
        val fills = textAlign == TextAlign.Justify && row < rows.lastIndex && gaps > 0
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
    val shapes by produceState(font.shapesFile?.let(::loadedShapes), font) {
        value = font.shapesFile?.let(::loadedShapes)
        value = font.shapesFile?.let { context.readShapes(it) }
    }
    return shapes
}

// Every ayah on the screen asks for the same file.
@Volatile
private var loaded: Pair<String, MushafShapes>? = null
private val loading = Mutex()

private fun loadedShapes(file: String): MushafShapes? = loaded?.takeIf { it.first == file }?.second

private suspend fun Context.readShapes(file: String): MushafShapes = loading.withLock {
    loadedShapes(file) ?: withContext(Dispatchers.IO) {
        MushafShapes(assets.open(file).use { it.readBytes() })
    }.also { loaded = file to it }
}
