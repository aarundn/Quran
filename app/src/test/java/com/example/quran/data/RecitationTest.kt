package com.example.quran.data

import com.example.quran.data.remote.AyahTimingDto
import com.example.quran.data.remote.RecitationDto
import com.example.quran.data.remote.ReciterDto
import com.example.quran.data.repository.recitationEntities
import com.example.quran.data.repository.toRecitation
import com.example.quran.data.repository.toTimings
import com.example.quran.domain.model.AyahTiming
import com.example.quran.domain.model.Riwaya
import org.junit.Assert.assertEquals
import org.junit.Test

class RecitationTest {

    private val arabic = listOf(
        ReciterDto("الحصري ", listOf(recitation(1, "حفص عن عاصم - مرتل", 1), recitation(2, "ورش عن نافع - مرتل", 2))),
        ReciterDto("ديبان", listOf(recitation(3, "ورش عن نافع من طريق الأزرق - مرتل", 18))),
        ReciterDto("عبدالكريم", listOf(recitation(4, "ورش عن نافع من طريق أبي بكر الأصبهاني - مرتل", 10))),
    )
    private val english = listOf(ReciterDto("Al-Hussary", listOf(recitation(1, "Rewayat Hafs A'n Assem - Murattal", 1))))

    @Test
    fun keepsTheRecordingsOfOurTwoTexts() {
        val entities = recitationEntities(arabic, english)
        assertEquals(listOf(1 to Riwaya.Hafs, 2 to Riwaya.Warsh, 3 to Riwaya.Warsh), entities.map { it.id to it.riwaya })
    }

    @Test
    fun usesTheArabicNameWhenThereIsNoEnglishOne() {
        val (hafs, warsh) = recitationEntities(arabic, english).map { it.toRecitation() }
        assertEquals(listOf("الحصري", "Al-Hussary", "مرتل", "Murattal"), listOf(hafs.reciter, hafs.englishReciter, hafs.style, hafs.englishStyle))
        assertEquals(listOf("الحصري", "مرتل"), listOf(warsh.englishReciter, warsh.englishStyle))
    }

    @Test
    fun knowsTheFileOfEachSurah() {
        val recitation = recitationEntities(arabic, english).first().toRecitation()
        assertEquals(setOf(1, 67), recitation.surahs)
        assertEquals("https://example.com/r1/067.mp3", recitation.audioUrl(67))
    }

    @Test
    fun timingsBeginWithTheFirstAyah() =
        assertEquals(listOf(AyahTiming(1, 900, 2000)), listOf(AyahTimingDto(0, 0, 900), AyahTimingDto(1, 900, 2000)).toTimings())

    private fun recitation(id: Int, name: String, riwaya: Int) = RecitationDto(id, name, riwaya, "https://example.com/r1/", "1,67")
}
