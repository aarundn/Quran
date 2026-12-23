package com.example.quran.data.remote

import com.example.quran.di.AudioApi
import com.example.quran.domain.model.DataResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
data class RecitersDto(val reciters: List<ReciterDto>)

@Serializable
data class ReciterDto(
    val name: String,
    @SerialName("moshaf") val recitations: List<RecitationDto>,
)

@Serializable
data class RecitationDto(
    val id: Int,
    val name: String,
    @SerialName("rewaya_id") val riwayaId: Int,
    val server: String,
    @SerialName("surah_list") val surahs: String,
)

@Serializable
data class AyahTimingDto(
    val ayah: Int,
    @SerialName("start_time") val start: Long,
    @SerialName("end_time") val end: Long,
)

enum class ApiLanguage(val code: String) { Arabic("ar"), English("eng") }

class RecitationApi @Inject constructor(@AudioApi private val client: ApiClient) {

    suspend fun reciters(language: ApiLanguage): DataResult<RecitersDto> =
        client.get("reciters", "language" to language.code)

    suspend fun timings(recitationId: Int, surah: Int): DataResult<List<AyahTimingDto>> =
        client.get("ayat_timing", "read" to recitationId, "surah" to surah)
}
