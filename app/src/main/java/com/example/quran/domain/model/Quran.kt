package com.example.quran.domain.model

/** A way of reciting the Quran. The two number some ayahs differently, so never mix their ayah numbers. */
enum class Riwaya(val ayahCount: Int) {
    Hafs(6236),
    Warsh(6214),
}

data class SurahInfo(
    val number: Int,
    /** Arabic name without the word surah. */
    val name: String,
    val englishName: String,
    val ayahCount: Int,
    val medinan: Boolean,
)

data class Ayah(
    val number: Int,
    val text: String,
    val juz: Int,
    /** Mushaf page where the ayah starts. */
    val page: Int,
)

data class LastRead(
    val surahNumber: Int,
    val surahName: String,
    val surahEnglishName: String,
    val ayahNumber: Int,
    val ayahCount: Int,
    /** Mushaf page of that ayah. */
    val page: Int,
)
