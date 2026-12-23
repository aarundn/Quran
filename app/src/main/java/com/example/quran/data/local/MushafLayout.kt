package com.example.quran.data.local

import android.content.Context
import com.example.quran.domain.model.Riwaya
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MushafLayout @Inject constructor(@ApplicationContext context: Context) {

    private val hafs by lazy { context.readLayout("mushaf/hafs_lines.txt") }
    private val warsh by lazy { context.readLayout("mushaf/warsh_lines.txt") }

    fun page(riwaya: Riwaya, number: Int): PageLayout = when (riwaya) {
        Riwaya.Hafs -> hafs
        Riwaya.Warsh -> warsh
    }[number - 1]

    private fun Context.readLayout(path: String) = assets.open(path).bufferedReader().useLines { parseMushafLayout(it) }
}

/** [skippedWords] are the words of the first ayah that the page before already shows. */
data class PageLayout(val lines: List<LineLayout>, val skippedWords: Int = 0)

sealed interface LineLayout {
    data class SurahTitle(val surah: Int) : LineLayout
    data object Basmala : LineLayout
    data class Words(val count: Int, val centered: Boolean) : LineLayout
}

internal fun parseMushafLayout(lines: Sequence<String>): List<PageLayout> =
    lines.filterNot { it.startsWith("#") }.map(::parsePage).toList()

private fun parsePage(page: String): PageLayout {
    val (skipped, lines) = page.split(" ").partition { it.startsWith("-") }
    return PageLayout(lines.map(::parseLine), skipped.sumOf { it.drop(1).toInt() })
}

private fun parseLine(line: String): LineLayout = when {
    line == "B" -> LineLayout.Basmala
    line.startsWith("S") -> LineLayout.SurahTitle(line.drop(1).toInt())
    else -> LineLayout.Words(line.removeSuffix("C").toInt(), centered = line.endsWith("C"))
}
