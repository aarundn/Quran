package com.example.quran.data.repository

import com.example.quran.data.local.AyahBookmarkEntity
import com.example.quran.data.local.LastReadEntity
import com.example.quran.data.local.QuranAyahEntity
import com.example.quran.data.local.QuranDao
import com.example.quran.data.local.QuranSurahEntity
import com.example.quran.data.remote.AyahDto
import com.example.quran.data.remote.QuranTextApi
import com.example.quran.data.utils.resultOf
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.AyahBookmark
import com.example.quran.domain.model.AyahMatch
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SURAH_COUNT
import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.domain.search.SearchableText
import com.example.quran.domain.search.searchPattern
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class QuranRepositoryImpl @Inject constructor(
    private val api: QuranTextApi,
    private val dao: QuranDao,
) : QuranRepository {

    @Volatile
    private var searchable: Pair<Riwaya, List<SearchableAyah>>? = null

    override fun surahs(riwaya: Riwaya): Flow<List<SurahInfo>> =
        dao.surahs(riwaya).map { surahs -> surahs.map { it.toInfo() } }

    override fun ayahs(riwaya: Riwaya, surahNumber: Int): Flow<List<Ayah>> =
        dao.ayahs(riwaya, surahNumber).map { ayahs -> ayahs.map { it.toAyah() } }

    override fun lastRead(riwaya: Riwaya): Flow<LastRead?> = dao.lastRead(riwaya)

    override suspend fun saveLastRead(riwaya: Riwaya, surahNumber: Int, ayahNumber: Int) =
        dao.saveLastRead(LastReadEntity(riwaya, surahNumber, ayahNumber))

    override fun bookmarks(riwaya: Riwaya): Flow<List<AyahBookmark>> =
        combine(dao.ayahBookmarks(riwaya), dao.surahs(riwaya)) { ayahs, surahs ->
            val infos = surahs.associate { it.number to it.toInfo() }
            ayahs.mapNotNull { ayah -> infos[ayah.surah]?.let { AyahBookmark(it, ayah.toAyah()) } }
        }

    override suspend fun setBookmark(riwaya: Riwaya, ayah: AyahRef, marked: Boolean) {
        val bookmark = AyahBookmarkEntity(riwaya, ayah.surah, ayah.ayah)
        if (marked) dao.addAyahBookmark(bookmark) else dao.removeAyahBookmark(bookmark)
    }

    override suspend fun search(riwaya: Riwaya, query: String): List<AyahMatch> = withContext(Dispatchers.Default) {
        val pattern = searchPattern(query) ?: return@withContext emptyList()
        val surahs = dao.surahs(riwaya).first().associate { it.number to it.toInfo() }
        searchableAyahs(riwaya).mapNotNull { (surah, ayah, text) ->
            ensureActive()
            val words = text.find(pattern) ?: return@mapNotNull null
            surahs[surah]?.let { AyahMatch(it, ayah, words) }
        }
    }

    // The text never changes once saved, so it is prepared only once.
    private suspend fun searchableAyahs(riwaya: Riwaya): List<SearchableAyah> {
        searchable?.let { (prepared, ayahs) -> if (prepared == riwaya) return ayahs }
        return dao.allAyahs(riwaya).map { entity ->
            val ayah = entity.toAyah()
            SearchableAyah(entity.surah, ayah, SearchableText(ayah.text))
        }.also { if (it.isNotEmpty()) searchable = riwaya to it }
    }

    override suspend fun ensureText(riwaya: Riwaya): DataResult<Unit> = withContext(Dispatchers.IO) {
        if (dao.hasText(riwaya)) return@withContext DataResult.Success(Unit)
        when (val ayahs = api.ayahs(riwaya)) {
            is DataResult.Failure -> ayahs
            is DataResult.Success -> resultOf { saveText(riwaya, ayahs.data) }
        }
    }

    private suspend fun saveText(riwaya: Riwaya, ayahs: List<AyahDto>) {
        val surahs = ayahs.toSurahs(riwaya)
        check(ayahs.size == riwaya.ayahCount && surahs.size == SURAH_COUNT) {
            "Incomplete $riwaya text: ${surahs.size} surahs, ${ayahs.size} ayahs"
        }
        dao.saveText(surahs, ayahs.map { it.toEntity(riwaya) })
    }
}

private data class SearchableAyah(val surah: Int, val ayah: Ayah, val text: SearchableText)

private val medinanSurahs = setOf(
    2, 3, 4, 5, 8, 9, 13, 22, 24, 33, 47, 48, 49, 55, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 76, 98, 99, 110,
)

// The text ends with the number of the ayah, which the app shows by itself.
private val endNumber = Regex("[\\s\u00A0]*[٠-٩]+$")

internal fun QuranAyahEntity.toAyah() = Ayah(number, text.replace(endNumber, ""), juz, page)

internal fun QuranSurahEntity.toInfo() =
    SurahInfo(number, name, englishName, ayahCount, medinan = number in medinanSurahs)

internal fun List<AyahDto>.toSurahs(riwaya: Riwaya): List<QuranSurahEntity> =
    groupBy { it.surah }.map { (number, ayahs) ->
        val first = ayahs.first()
        // Both files misspell Ash-Shura, with a ya at the end.
        val name = if (number == 42) "الشُّورى" else first.surahName.trim()
        QuranSurahEntity(riwaya, number, name, first.surahEnglishName.trim(), ayahs.size)
    }

internal fun AyahDto.toEntity(riwaya: Riwaya) =
    QuranAyahEntity(riwaya, surah, number, text, juz, firstPage, lineStart, lineEnd)
