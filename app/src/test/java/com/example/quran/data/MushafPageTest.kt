package com.example.quran.data

import androidx.compose.ui.text.style.TextAlign
import com.example.quran.common.components.mushaf.MushafShapes
import com.example.quran.common.components.mushaf.wrapped
import com.example.quran.data.local.AyahPlace
import com.example.quran.data.local.LineLayout
import com.example.quran.data.local.PageLayout
import com.example.quran.data.local.QuranAyahEntity
import com.example.quran.data.local.parseMushafLayout
import com.example.quran.data.repository.buildMushafIndex
import com.example.quran.data.repository.buildMushafPage
import com.example.quran.domain.model.MUSHAF_PAGE_COUNT
import com.example.quran.domain.model.MushafLine
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SurahInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MushafPageTest {

    private val layout = layoutOf("hafs")
    private val surahs = List(114) { SurahInfo(it + 1, "", "", 0, medinan = false) }

    @Test
    fun layoutsAreComplete() = listOf(layout to 112, layoutOf("warsh") to 113).forEach { (pages, basmalas) ->
        assertEquals(MUSHAF_PAGE_COUNT, pages.size)
        assertEquals(setOf(8, 15), pages.map { it.lines.size }.toSet())
        val lines = pages.flatMap { it.lines }
        assertEquals((1..114).toList(), lines.filterIsInstance<LineLayout.SurahTitle>().map { it.surah })
        assertEquals(basmalas, lines.count { it == LineLayout.Basmala })
    }

    @Test
    fun shapesFitTheLines() = listOf("hafs", "warsh").forEach { name ->
        val shapes = MushafShapes(File("src/main/assets/mushaf/${name}_shapes.bin").readBytes())
        layoutOf(name).forEachIndexed { index, page ->
            val words = page.lines.filterIsInstance<LineLayout.Words>().map { it.count }
            assertEquals(words, shapes.lines(index + 1).map { it.words.size })
        }
        assertEquals(4, shapes.basmala.words.size)
    }

    @Test
    fun largerTextKeepsAllWordsInOrder() {
        val shapes = MushafShapes(File("src/main/assets/mushaf/warsh_shapes.bin").readBytes())
        (1..MUSHAF_PAGE_COUNT).forEach { page ->
            val printed = shapes.lines(page).flatMap { it.looseWords() }
            val larger = printed.wrapped(width = 10_000f, TextAlign.Justify)
            assertEquals(printed.map { it.id }, larger.flatMap { it.words }.map { it.id })
            larger.forEach { line ->
                assertTrue(line.words.zipWithNext().all { (word, next) -> next.right < word.left })
                assertTrue(line.words.last().left >= -1)
            }
        }
    }

    @Test
    fun findsTheShapeOfAWord() {
        val shapes = MushafShapes(File("src/main/assets/mushaf/warsh_shapes.bin").readBytes())
        assertTrue("مَلِكِ يَوْمِ اِ۬لدِّينِۖ".split(" ").all { shapes.word(it) != null })
        assertEquals(null, shapes.word("كلمة"))
    }

    @Test
    fun indexGivesTheFirstPageOfEachSurahAndJuz() {
        // Surah 2 begins in the middle of page 2.
        val ayahs = listOf(AyahPlace(1, 1, 1), AyahPlace(1, 1, 2)) + (2..MUSHAF_PAGE_COUNT).map { AyahPlace(2, 1, it) }
        val index = buildMushafIndex(ayahs, surahs)
        assertEquals(MUSHAF_PAGE_COUNT, index.pages.size)
        assertEquals(1, index.pages[1].surah.number)
        assertEquals(listOf(1, 2), index.surahs.map { it.page })
        assertEquals((1..30).toList(), index.juzs.map { it.juz })
        assertEquals(201, index.juzs[10].page)
    }

    @Test
    fun splitsAnAyahThatRunsOverTwoPages() {
        val lines = listOf(LineLayout.Words(2, centered = false))
        val long = ayah(1, 2, "ب ٢").copy(page = 1, lineStart = 15, lineEnd = 1)
        val firstPage = buildMushafPage(1, PageLayout(lines), listOf(ayah(1, 1, "١").copy(page = 1), long), surahs)
        val secondPage = buildMushafPage(2, PageLayout(lines, skippedWords = 1), listOf(long, ayah(1, 3, "ج").copy(page = 2)), surahs)

        assertEquals(listOf("١", "ب"), firstPage.words())
        assertEquals(listOf("٢", "ج"), secondPage.words())
        assertEquals(3, secondPage.firstAyah)
    }

    @Test
    fun putsTheWordsOfTheLastPageOnTheirLines() {
        val page = buildMushafPage(604, layout[603], lastPage, surahs)

        assertEquals(112, page.surah.number)
        assertEquals(30, page.juz)
        assertEquals(MushafLine.SurahTitle(surahs[111]), page.lines[0])
        assertEquals(MushafLine.Basmala, page.lines[1])
        val lastLine = page.lines.last() as MushafLine.Words
        assertEquals("ٱلۡجِنَّةِ وَٱلنَّاسِ ٦", lastLine.words.takeLast(3).joinToString(" ") { it.text })
        assertEquals(6, lastLine.words.last().ayah)
    }

    @Test
    fun refusesAPageWithMissingWords() {
        assertThrows(IllegalStateException::class.java) {
            buildMushafPage(604, layout[603], lastPage.drop(1), surahs)
        }
    }

    private fun layoutOf(riwaya: String) = File("src/main/assets/mushaf/${riwaya}_lines.txt").useLines { parseMushafLayout(it) }

    private fun MushafPage.words() = lines.flatMap { (it as MushafLine.Words).words }.map { it.text }

    private val lastPage get() = listOf(
        ayah(112, 1, "قُلۡ هُوَ ٱللَّهُ أَحَدٌ\u00A0١"),
        ayah(112, 2, "ٱللَّهُ ٱلصَّمَدُ\u00A0٢"),
        ayah(112, 3, "لَمۡ يَلِدۡ وَلَمۡ يُولَدۡ\u00A0٣"),
        ayah(112, 4, "وَلَمۡ يَكُن لَّهُۥ كُفُوًا أَحَدُۢ\u00A0٤"),
        ayah(113, 1, "قُلۡ أَعُوذُ بِرَبِّ ٱلۡفَلَقِ\u00A0١"),
        ayah(113, 2, "مِن شَرِّ مَا خَلَقَ\u00A0٢"),
        ayah(113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ\u00A0٣"),
        ayah(113, 4, "وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِي ٱلۡعُقَدِ\u00A0٤"),
        ayah(113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ\u00A0٥"),
        ayah(114, 1, "قُلۡ أَعُوذُ بِرَبِّ ٱلنَّاسِ\u00A0١"),
        ayah(114, 2, "مَلِكِ ٱلنَّاسِ\u00A0٢"),
        ayah(114, 3, "إِلَٰهِ ٱلنَّاسِ\u00A0٣"),
        ayah(114, 4, "مِن شَرِّ ٱلۡوَسۡوَاسِ ٱلۡخَنَّاسِ\u00A0٤"),
        ayah(114, 5, "ٱلَّذِي يُوَسۡوِسُ فِي صُدُورِ ٱلنَّاسِ\u00A0٥"),
        ayah(114, 6, "مِنَ ٱلۡجِنَّةِ وَٱلنَّاسِ\u00A0٦"),
    )

    private fun ayah(surah: Int, number: Int, text: String) =
        QuranAyahEntity(Riwaya.Hafs, surah, number, text, juz = 30, page = 604, lineStart = 0, lineEnd = 0)
}
