package com.example.quran.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MushafLayout @Inject constructor(@ApplicationContext context: Context) {

    private val pages by lazy {
        context.assets.open("mushaf/hafs_lines.txt").bufferedReader().useLines(::parseMushafLayout)
    }

    fun page(number: Int): List<LineLayout> = pages[number - 1]
}

sealed interface LineLayout {
    data class SurahTitle(val surah: Int) : LineLayout
    data object Basmala : LineLayout
    data class Words(val count: Int, val centered: Boolean) : LineLayout
}

internal fun parseMushafLayout(lines: Sequence<String>): List<List<LineLayout>> =
    lines.filterNot { it.startsWith("#") }.map { page -> page.split(" ").map(::parseLine) }.toList()

private fun parseLine(line: String): LineLayout = when {
    line == "B" -> LineLayout.Basmala
    line.startsWith("S") -> LineLayout.SurahTitle(line.drop(1).toInt())
    else -> LineLayout.Words(line.removeSuffix("C").toInt(), centered = line.endsWith("C"))
}
