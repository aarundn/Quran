package com.example.quran.features.surah.presentation.home

import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.SurahInfo

data class HomeState(
    /** Empty while the text is being downloaded for the first time. */
    val surahs: List<SurahInfo> = emptyList(),
    /** Null until something has been read; the last read card is hidden then. */
    val lastRead: LastRead? = null,
    val error: HomeError? = null,
)

enum class HomeError { Offline, Other }
