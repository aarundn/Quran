package com.example.quran.features.surah.presentation.home


data class HomeState(
    /** Null until something has been read; the last read card is hidden then. */
    val lastRead: LastRead? = null
)

data class LastRead(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val ayahCount: Int,
    /** Mushaf page of that ayah. */
    val page: Int,
)
