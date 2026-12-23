package com.example.quran.domain.repository

import com.example.quran.domain.model.AyahTiming
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.model.Riwaya
import kotlinx.coroutines.flow.Flow

interface RecitationRepository {
    fun recitations(riwaya: Riwaya): Flow<List<Recitation>>

    suspend fun refresh(): DataResult<Unit>

    /** Empty when the recording has no timings. */
    suspend fun timings(recitationId: Int, surah: Int): DataResult<List<AyahTiming>>
}
