package com.example.quran.domain.repository

import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.AyahBookmark
import com.example.quran.domain.model.AyahMatch
import com.example.quran.domain.model.AyahRef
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

    fun bookmarks(riwaya: Riwaya): Flow<List<AyahBookmark>>

    suspend fun setBookmark(riwaya: Riwaya, ayah: AyahRef, marked: Boolean)

    suspend fun search(riwaya: Riwaya, query: String): List<AyahMatch>

    suspend fun ensureText(riwaya: Riwaya): DataResult<Unit>
}
