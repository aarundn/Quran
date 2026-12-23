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
    /** Where the ayah starts in the printed Mushaf, and the lines it covers. */
    val page: Int,
    val lineStart: Int,
    val lineEnd: Int,
)

/** Kept for each riwaya, because the same ayah number can be another ayah in the other one. */
@Entity(tableName = "last_read")
data class LastReadEntity(
    @PrimaryKey val riwaya: Riwaya,
    val surah: Int,
    val ayah: Int,
)
