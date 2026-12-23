package com.example.quran.data.remote

import com.example.quran.di.TextApi
import com.example.quran.domain.model.Riwaya
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames
import kotlinx.serialization.json.JsonPrimitive
import javax.inject.Inject

/** One ayah as the files hold it. The Hafs file writes "sora" where the Warsh file writes "sura". */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class AyahDto(
    @JsonNames("sora") @SerialName("sura_no") val surah: Int,
    @JsonNames("sora_name_ar") @SerialName("sura_name_ar") val surahName: String,
    @JsonNames("sora_name_en") @SerialName("sura_name_en") val surahEnglishName: String,
    @SerialName("aya_no") val number: Int,
    @SerialName("aya_text") val text: String,
    @SerialName("jozz") val juz: Int,
    /** A number in one file and text in the other, such as "85-86" for an ayah that runs over two pages. */
    val page: JsonPrimitive,
    @SerialName("line_start") val lineStart: Int,
    @SerialName("line_end") val lineEnd: Int,
) {
    val firstPage: Int get() = page.content.substringBefore('-').trim().toInt()
}

class QuranTextApi @Inject constructor(@TextApi private val client: HttpClient) {

    suspend fun ayahs(riwaya: Riwaya): List<AyahDto> = client.get(
        when (riwaya) {
            Riwaya.Hafs -> "hafs/data/hafsData_v18.json"
            Riwaya.Warsh -> "warsh/data/warshData_v10.json"
        }
    ).body()
}
