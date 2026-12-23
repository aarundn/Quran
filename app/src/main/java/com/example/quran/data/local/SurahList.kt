package com.example.quran.data.local

import android.content.Context
import com.example.quran.domain.model.Riwaya
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** The names come with the app, so the home screen never waits for the text. */
@Singleton
class SurahList @Inject constructor(@ApplicationContext private val context: Context) {

    fun of(riwaya: Riwaya): List<QuranSurahEntity> =
        context.assets.open("quran/surahs.txt").bufferedReader().useLines { parseSurahs(it, riwaya) }
}

internal fun parseSurahs(lines: Sequence<String>, riwaya: Riwaya): List<QuranSurahEntity> =
    lines.filterNot { it.startsWith("#") || it.isBlank() }.mapIndexed { index, line ->
        val (name, englishName, hafsAyahs, warshAyahs) = line.split('|')
        val ayahCount = when (riwaya) {
            Riwaya.Hafs -> hafsAyahs
            Riwaya.Warsh -> warshAyahs
        }
        QuranSurahEntity(riwaya, index + 1, name, englishName, ayahCount.toInt())
    }.toList()
