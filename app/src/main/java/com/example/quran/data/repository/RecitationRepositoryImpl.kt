package com.example.quran.data.repository

import com.example.quran.data.local.AyahTimingEntity
import com.example.quran.data.local.RecitationDao
import com.example.quran.data.local.RecitationEntity
import com.example.quran.data.remote.ApiLanguage
import com.example.quran.data.remote.AyahTimingDto
import com.example.quran.data.remote.ReciterDto
import com.example.quran.data.remote.RecitationApi
import com.example.quran.data.utils.resultOf
import com.example.quran.domain.model.AyahTiming
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.repository.RecitationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RecitationRepositoryImpl @Inject constructor(
    private val api: RecitationApi,
    private val dao: RecitationDao,
) : RecitationRepository {

    override fun recitations(riwaya: Riwaya): Flow<List<Recitation>> =
        dao.recitations(riwaya).map { recitations -> recitations.map { it.toRecitation() } }

    override suspend fun recitation(riwaya: Riwaya, id: Int): DataResult<Recitation> {
        saved(riwaya, id)?.let { return DataResult.Success(it) }
        return when (val result = refresh()) {
            is DataResult.Failure -> result
            is DataResult.Success -> saved(riwaya, id)?.let { DataResult.Success(it) } ?: DataResult.Failure(DataError.Other)
        }
    }

    private suspend fun saved(riwaya: Riwaya, id: Int) = recitations(riwaya).first().find { it.id == id }

    override suspend fun refresh(): DataResult<Unit> {
        val arabic = when (val result = api.reciters(ApiLanguage.Arabic)) {
            is DataResult.Failure -> return result
            is DataResult.Success -> result.data.reciters
        }
        val english = when (val result = api.reciters(ApiLanguage.English)) {
            is DataResult.Failure -> return result
            is DataResult.Success -> result.data.reciters
        }
        return resultOf {
            val recitations = recitationEntities(arabic, english)
            check(recitations.isNotEmpty()) { "No recitations" }
            dao.replaceAll(recitations)
        }
    }

    override suspend fun timings(recitationId: Int, surah: Int): DataResult<List<AyahTiming>> {
        val saved = dao.timings(recitationId, surah)
        if (saved.isNotEmpty()) return DataResult.Success(saved.map { AyahTiming(it.ayah, it.startMs, it.endMs) })
        return when (val result = api.timings(recitationId, surah)) {
            is DataResult.Failure -> result
            is DataResult.Success -> resultOf {
                val timings = result.data.toTimings()
                dao.insertTimings(timings.map { AyahTimingEntity(recitationId, surah, it.ayah, it.startMs, it.endMs) })
                timings
            }
        }
    }
}

// The API also has Warsh by the route of Al-Asbahani (10), which differs from our text by the route of Al-Azraq.
private val riwayas = mapOf(1 to Riwaya.Hafs, 2 to Riwaya.Warsh, 18 to Riwaya.Warsh)

internal fun recitationEntities(arabic: List<ReciterDto>, english: List<ReciterDto>): List<RecitationEntity> {
    val englishNames = english.flatMap { reciter -> reciter.recitations.map { it.id to (reciter.name to it.name) } }.toMap()
    return arabic.flatMap { reciter ->
        reciter.recitations.mapNotNull { recitation ->
            val riwaya = riwayas[recitation.riwayaId] ?: return@mapNotNull null
            val (englishReciter, englishName) = englishNames[recitation.id] ?: (reciter.name to recitation.name)
            RecitationEntity(
                id = recitation.id,
                riwaya = riwaya,
                reciter = reciter.name.trim(),
                englishReciter = englishReciter.trim(),
                style = recitation.name.style(),
                englishStyle = englishName.style(),
                server = recitation.server,
                surahs = recitation.surahs,
            )
        }
    }
}

// The name begins with the riwaya, as in "حفص عن عاصم - مرتل".
private fun String.style() = substringAfter(" - ").trim()

internal fun RecitationEntity.toRecitation() = Recitation(
    id = id,
    reciter = reciter,
    englishReciter = englishReciter,
    style = style,
    englishStyle = englishStyle,
    surahs = surahs.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet(),
    server = server,
)

// Ayah 0 is what the reciter says before the first ayah.
internal fun List<AyahTimingDto>.toTimings() = filter { it.ayah > 0 }.map { AyahTiming(it.ayah, it.start, it.end) }
