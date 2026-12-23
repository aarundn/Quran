package com.example.quran.domain.model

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

data class LastRead(
    val surahNumber: Int,
    val surahName: String,
    val surahEnglishName: String,
    val ayahNumber: Int,
    val ayahCount: Int,
    val page: Int,
)
