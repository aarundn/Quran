package com.example.quran.features.surah.presentation.mushaf

import com.example.quran.domain.model.DataError

data class MushafState(
    val startPage: Int? = null,
    val error: DataError? = null,
)
