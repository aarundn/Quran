package com.example.quran.data

import com.example.quran.data.local.QuranAyahEntity
import com.example.quran.data.local.parseSurahs
import com.example.quran.data.remote.AyahDto
import com.example.quran.data.repository.toAyah
import com.example.quran.data.repository.toEntity
import com.example.quran.data.repository.toInfo
import com.example.quran.domain.model.Riwaya
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class QuranTextTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun readsHafs() {
        val ayah = json.decodeFromString<AyahDto>(
            """{"id":8,"jozz":1,"sora":2,"sora_name_en":"Al-Baqarah","sora_name_ar":"البَقَرَة","page":2,
            "line_start":3,"line_end":3,"aya_no":1,"aya_text":"الٓمٓ","aya_text_emlaey":"الم"}"""
        )
        val entity = ayah.toEntity(Riwaya.Hafs)
        assertEquals(listOf(2, 1, 1, 2), listOf(entity.surah, entity.number, entity.juz, entity.page))
        assertEquals("الٓمٓ", entity.text)
    }

    @Test
    fun readsWarshAyahOverTwoPages() {
        val ayah = json.decodeFromString<AyahDto>(
            """{"id":500,"jozz":5,"page":"85-86","sura_no":4,"sura_name_en":"An-Nisā’","sura_name_ar":"النِّسَاء ",
            "line_start":15,"line_end":1,"aya_no":42,"aya_text":"text"}"""
        )
        assertEquals(85, ayah.toEntity(Riwaya.Warsh).page)
    }

    @Test
    fun readsTheSurahsOfEachRiwaya() {
        val lines = File("src/main/assets/quran/surahs.txt").readLines()
        val hafs = parseSurahs(lines.asSequence(), Riwaya.Hafs)
        val warsh = parseSurahs(lines.asSequence(), Riwaya.Warsh)
        assertEquals(listOf(114, 114), listOf(hafs.size, warsh.size))
        assertEquals(listOf(6236, 6214), listOf(hafs.sumOf { it.ayahCount }, warsh.sumOf { it.ayahCount }))
        assertEquals("الشُّورى", hafs[41].name)
        assertEquals(true, hafs[1].toInfo().medinan)
    }

    @Test
    fun leavesOutTheNumberAtTheEndOfAnAyah() {
        val entity = QuranAyahEntity(Riwaya.Hafs, 112, 2, "ٱللَّهُ ٱلصَّمَدُ\u00A0٢", 30, 604, 5, 5)
        assertEquals("ٱللَّهُ ٱلصَّمَدُ", entity.toAyah().text)
    }
}
