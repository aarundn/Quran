package com.example.quran.domain.model

const val SURAH_COUNT = 114

enum class Riwaya(val ayahCount: Int) {
    Hafs(6236),
    Warsh(6214),
}

data class SurahInfo(
    val number: Int,
    val name: String,
    val englishName: String,
    val ayahCount: Int,
    val medinan: Boolean,
)

data class Ayah(
    val number: Int,
    val text: String,
    val juz: Int,
    val page: Int,
)

data class AyahRef(val surah: Int, val ayah: Int)

data class AyahBookmark(val surah: SurahInfo, val ayah: Ayah) {
    val ref get() = AyahRef(surah.number, ayah.number)
}

/** [words] is the place of the found words in the text of the ayah. */
data class AyahMatch(val surah: SurahInfo, val ayah: Ayah, val words: IntRange)

data class LastRead(
    val surahNumber: Int,
    val surahName: String,
    val surahEnglishName: String,
    val ayahNumber: Int,
    val ayahCount: Int,
    val page: Int,
)
