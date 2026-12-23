package com.example.quran.features

import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.AyahBookmark
import com.example.quran.domain.model.AyahMatch
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.repository.QuranRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

private val fatihah = SurahInfo(1, "الفَاتِحة", "Al-Fātiḥah", 7, medinan = false)

internal class FakeQuranRepository : QuranRepository {
    var failure: DataError? = null
    val loaded = mutableListOf<Riwaya>()
    val shown = mutableListOf<Riwaya>()

    override fun surahs(riwaya: Riwaya): Flow<List<SurahInfo>> {
        shown += riwaya
        return flowOf(listOf(fatihah))
    }
    override fun ayahs(riwaya: Riwaya, surahNumber: Int): Flow<List<Ayah>> = flowOf(emptyList())
    override fun lastRead(riwaya: Riwaya): Flow<LastRead?> = flowOf(null)
    override suspend fun saveLastRead(riwaya: Riwaya, surahNumber: Int, ayahNumber: Int) = Unit
    override fun bookmarks(riwaya: Riwaya): Flow<List<AyahBookmark>> = flowOf(emptyList())
    override suspend fun setBookmark(riwaya: Riwaya, ayah: AyahRef, marked: Boolean) = Unit
    override suspend fun search(riwaya: Riwaya, query: String): List<AyahMatch> =
        listOf(AyahMatch(fatihah, Ayah(1, "ٱلۡحَمۡدُ لِلَّهِ", juz = 1, page = 1), 0..9))
    override suspend fun ensureText(riwaya: Riwaya): DataResult<Unit> {
        loaded += riwaya
        failure?.let { return DataResult.Failure(it) }
        return DataResult.Success(Unit)
    }
}
