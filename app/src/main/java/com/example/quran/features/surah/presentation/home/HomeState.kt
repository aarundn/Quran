package com.example.quran.features.surah.presentation.home

import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.model.SurahInfo

data class HomeState(
    val surahs: List<SurahInfo> = emptyList(),
    val lastRead: LastRead? = null,
    val recitation: Recitation? = null,
)
