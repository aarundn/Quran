package com.example.quran.common.components.mushaf

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Test

class RecitedGlassTest {

    private val short = listOf(Rect(0f, 0f, 100f, 40f))
    private val long = listOf(Rect(0f, 40f, 300f, 80f), Rect(200f, 80f, 300f, 120f))

    @Test
    fun endsOnTheNextAyah() {
        assertEquals(long, between(short, long, 1f, 1f))
        assertEquals(short, between(long, short, 1f, 1f))
        assertEquals(long, between(emptyList(), long, 0f, 0f))
    }

    @Test
    fun growsTheNewLineOutOfTheLastOne() {
        assertEquals(short, between(short, long, 0f, 0f))
        assertEquals(listOf(Rect(0f, 20f, 200f, 60f), Rect(100f, 60f, 200f, 80f)), between(short, long, 0.5f, 0.5f))
    }

    @Test
    fun stretchesOverBothAyahsOnTheWay() {
        assertEquals(listOf(Rect(0f, 0f, 300f, 80f)), between(short, long.take(1), grow = 1f, shrink = 0f))
    }

    @Test
    fun joinsTheLinesOfAnAyah() {
        assertEquals(listOf(Rect(0f, 40f, 300f, 80f), Rect(200f, 40f, 300f, 120f)), long.widest())
        val apart = listOf(Rect(0f, 0f, 100f, 40f), Rect(200f, 40f, 300f, 80f))
        assertEquals(apart, apart.widest())
    }
}
