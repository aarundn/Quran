package com.example.quran.data

import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.search.SearchableText
import com.example.quran.domain.search.matches
import com.example.quran.domain.search.searchPattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranSearchTest {

    @Test
    fun ordinarySpellingFindsUthmaniText() {
        assertEquals("ٱلۡكِتَٰبُ", found("الكتاب", "ذَٰلِكَ ٱلۡكِتَٰبُ لَا رَيۡبَۛ"))
        assertEquals("ٱلصَّلَوٰةَ", found("الصلاة", "وَيُقِيمُونَ ٱلصَّلَوٰةَ وَمِمَّا"))
        assertEquals("ٱلَّيۡلِ", found("الليل", "وَٱخۡتِلَٰفِ ٱلَّيۡلِ وَٱلنَّهَارِ"))
        assertEquals("إِسۡرَٰٓءِيلَ", found("إسرائيل", "يَٰبَنِيٓ إِسۡرَٰٓءِيلَ ٱذۡكُرُواْ"))
        assertEquals("يَٰٓأَيُّهَا ٱلَّذِينَ", found("يا أيها الذين", "يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُواْ"))
    }

    @Test
    fun differentWordsAreNotFound() {
        assertNull(found("قال", "قُلۡ هُوَ ٱللَّهُ أَحَدٌ"))
        assertNull(found("الله", "لَا إِلَٰهَ"))
        assertNull(searchPattern("Allah"))
        assertNull(found("ء", "قُلۡ هُوَ"))
    }

    @Test
    fun findsASurahByEitherName() {
        val fatihah = SurahInfo(1, "الفَاتِحة", "Al-Fātiḥah", 7, medinan = false)
        assertTrue(fatihah.matches("سورة الفاتحة"))
        assertTrue(fatihah.matches("al fatiha"))
        assertFalse(fatihah.matches("الملك"))
    }

    private fun found(query: String, text: String) = SearchableText(text).find(searchPattern(query)!!)?.let { text.substring(it) }
}
