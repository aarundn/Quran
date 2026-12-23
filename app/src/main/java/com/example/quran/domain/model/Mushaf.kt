package com.example.quran.domain.model

const val MUSHAF_PAGE_COUNT = 604

data class MushafPage(
    val number: Int,
    val surah: SurahInfo,
    val firstAyah: Int,
    val juz: Int,
    val lines: List<MushafLine>,
)

sealed interface MushafLine {
    data class SurahTitle(val surah: SurahInfo) : MushafLine
    data object Basmala : MushafLine
    data class Words(val words: List<MushafWord>, val centered: Boolean) : MushafLine
}

data class MushafIndex(
    val surahs: List<MushafPlace>,
    val juzs: List<MushafPlace>,
    val pages: List<MushafPlace>,
)

data class MushafPlace(val surah: SurahInfo, val juz: Int, val page: Int)

data class MushafWord(val text: String, val surah: Int, val ayah: Int)
