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
    /** The names come with the app and need no connection. */
    fun surahs(riwaya: Riwaya): Flow<List<SurahInfo>>

    fun ayahs(riwaya: Riwaya, surahNumber: Int): Flow<List<Ayah>>

    fun lastRead(riwaya: Riwaya): Flow<LastRead?>

    suspend fun saveLastRead(riwaya: Riwaya, surahNumber: Int, ayahNumber: Int)

    fun bookmarks(riwaya: Riwaya): Flow<List<AyahBookmark>>

    suspend fun setBookmark(riwaya: Riwaya, ayah: AyahRef, marked: Boolean)

    suspend fun search(riwaya: Riwaya, query: String): List<AyahMatch>

    /** Downloads the text once, before the ayahs are read for the first time. */
    suspend fun ensureText(riwaya: Riwaya): DataResult<Unit>
}
