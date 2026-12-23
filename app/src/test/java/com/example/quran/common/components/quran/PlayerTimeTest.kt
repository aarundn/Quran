package com.example.quran.common.components.quran

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerTimeTest {
    @Test
    fun formatsMinutesAndHours() {
        assertEquals("0:06", formatTime(6_999))
        assertEquals("1:15", formatTime(75_000))
        assertEquals("1:02:05", formatTime(3_725_000))
    }

    @Test
    fun unknownLengthIsZero() = assertEquals("0:00", formatTime(Long.MIN_VALUE + 1))

    @Test
    fun arabicDigitsKeepTheRest() = assertEquals("١:٠٥", "1:05".toArabicDigits())
}
