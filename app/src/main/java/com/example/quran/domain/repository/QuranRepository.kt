package com.example.quran.domain.repository

import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SurahInfo
import kotlinx.coroutines.flow.Flow

interface QuranRepository {
    fun surahs(riwaya: Riwaya): Flow<List<SurahInfo>>

    fun ayahs(riwaya: Riwaya, surahNumber: Int): Flow<List<Ayah>>

    fun lastRead(riwaya: Riwaya): Flow<LastRead?>

    suspend fun saveLastRead(riwaya: Riwaya, surahNumber: Int, ayahNumber: Int)

    suspend fun ensureText(riwaya: Riwaya): DataResult<Unit>
}
