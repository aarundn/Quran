package com.example.quran.domain.repository

import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.MushafPage

interface MushafRepository {
    suspend fun page(number: Int): DataResult<MushafPage>
}
