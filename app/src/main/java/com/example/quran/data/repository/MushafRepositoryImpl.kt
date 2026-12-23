package com.example.quran.data.repository

import com.example.quran.data.local.LineLayout
import com.example.quran.data.local.MushafLayout
import com.example.quran.data.local.PageLayout
import com.example.quran.data.local.QuranAyahEntity
import com.example.quran.data.local.QuranDao
import com.example.quran.data.utils.resultOf
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.MushafLine
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.MushafWord
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.repository.MushafRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MushafRepositoryImpl @Inject constructor(
    private val layout: MushafLayout,
    private val dao: QuranDao,
) : MushafRepository {

    override suspend fun page(riwaya: Riwaya, number: Int): DataResult<MushafPage> = withContext(Dispatchers.IO) {
        resultOf {
            val surahs = dao.surahs(riwaya).first().map { it.toInfo() }
            buildMushafPage(number, layout.page(riwaya, number), dao.pageAyahs(riwaya, number), surahs)
        }
    }
}

private val space = Regex("[\\s\u00A0]+")

internal fun buildMushafPage(
    number: Int,
    layout: PageLayout,
    ayahs: List<QuranAyahEntity>,
    surahs: List<SurahInfo>,
): MushafPage {
    val wordsOfAyahs = ayahs.flatMap { ayah ->
        ayah.text.trim().split(space).map { MushafWord(it, ayah.surah, ayah.number) }
    }.drop(layout.skippedWords)
    val wordsInLayout = layout.lines.sumOf { if (it is LineLayout.Words) it.count else 0 }
    val endsOnNextPage = ayahs.last().let { it.page == number && it.lineEnd < it.lineStart }
    val words = if (endsOnNextPage) wordsOfAyahs.take(wordsInLayout) else wordsOfAyahs
    check(words.size == wordsInLayout) { "Page $number has ${words.size} words, its layout $wordsInLayout" }

    var next = 0
    val lines = layout.lines.map { line ->
        when (line) {
            is LineLayout.SurahTitle -> MushafLine.SurahTitle(surahs[line.surah - 1])
            LineLayout.Basmala -> MushafLine.Basmala
            is LineLayout.Words -> {
                val start = next
                next += line.count
                MushafLine.Words(words.subList(start, next), line.centered)
            }
        }
    }
    val first = ayahs.first { it.page == number }
    return MushafPage(number, surahs[first.surah - 1], first.number, first.juz, lines)
}
