package com.example.quran.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.quran.domain.model.Riwaya

@Entity(tableName = "quran_surah", primaryKeys = ["riwaya", "number"])
data class QuranSurahEntity(
    val riwaya: Riwaya,
    val number: Int,
    val name: String,
    val englishName: String,
    val ayahCount: Int,
)

@Entity(tableName = "quran_ayah", primaryKeys = ["riwaya", "surah", "number"])
data class QuranAyahEntity(
    val riwaya: Riwaya,
    val surah: Int,
    val number: Int,
    val text: String,
    val juz: Int,
    val page: Int,
    val lineStart: Int,
    val lineEnd: Int,
)

@Entity(tableName = "last_read")
data class LastReadEntity(
    @PrimaryKey val riwaya: Riwaya,
    val surah: Int,
    val ayah: Int,
)

data class AyahPlace(val surah: Int, val juz: Int, val page: Int)

@Entity(tableName = "page_bookmark", primaryKeys = ["riwaya", "page"])
data class PageBookmarkEntity(val riwaya: Riwaya, val page: Int)

@Entity(tableName = "ayah_bookmark", primaryKeys = ["riwaya", "surah", "ayah"])
data class AyahBookmarkEntity(val riwaya: Riwaya, val surah: Int, val ayah: Int)

@Entity(tableName = "recitation")
data class RecitationEntity(
    @PrimaryKey val id: Int,
    val riwaya: Riwaya,
    val reciter: String,
    val englishReciter: String,
    val style: String,
    val englishStyle: String,
    val server: String,
    val surahs: String,
)

@Entity(tableName = "ayah_timing", primaryKeys = ["recitationId", "surah", "ayah"])
data class AyahTimingEntity(
    val recitationId: Int,
    val surah: Int,
    val ayah: Int,
    val startMs: Long,
    val endMs: Long,
)
