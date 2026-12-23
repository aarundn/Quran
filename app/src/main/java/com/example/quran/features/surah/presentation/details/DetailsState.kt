package com.example.quran.features.surah.presentation.details

import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.SurahInfo

data class DetailsState(
    val surah: SurahInfo? = null,
    val ayahs: List<Ayah> = emptyList(),
    val error: DataError? = null,
)
