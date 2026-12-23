package com.example.quran.domain.repository

import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SurahInfo
import kotlinx.coroutines.flow.Flow

/** The Quran text, kept on the phone once it has been downloaded. */
interface QuranRepository {
    /** All 114 surahs, or an empty list until the text is on the phone. */
    fun surahs(riwaya: Riwaya): Flow<List<SurahInfo>>

    /** The ayahs of one surah in order, or an empty list until the text is on the phone. */
    fun ayahs(riwaya: Riwaya, surahNumber: Int): Flow<List<Ayah>>

    /** Null until something has been read in this riwaya. */
    fun lastRead(riwaya: Riwaya): Flow<LastRead?>

    suspend fun saveLastRead(riwaya: Riwaya, surahNumber: Int, ayahNumber: Int)

    /** Downloads the text unless it is already on the phone. Throws an IOException when offline. */
    suspend fun ensureText(riwaya: Riwaya)
}
