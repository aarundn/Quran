package com.example.quran.data

import com.example.quran.domain.model.AyahTiming
import com.example.quran.domain.model.at
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AyahTimingTest {
    private val timings = listOf(AyahTiming(1, 5_000, 9_000), AyahTiming(2, 9_000, 14_000))

    @Test
    fun findsTheAyahBeingRecited() {
        assertNull(timings.at(4_999))
        assertEquals(1, timings.at(5_000)?.ayah)
        assertEquals(2, timings.at(9_000)?.ayah)
        assertEquals(2, timings.at(60_000)?.ayah)
    }
}
