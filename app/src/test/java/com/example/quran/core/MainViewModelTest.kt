package com.example.quran.core

import com.example.quran.common.components.quran.toLatinDigits
import com.example.quran.core.settings.AppLanguage
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.settings.AppTheme
import com.example.quran.core.settings.NumberStyle
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.contextWithPreferences
import com.example.quran.core.settings.WarshLetters
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.domain.model.Riwaya
import org.junit.Assert.assertEquals
import org.junit.Test

class MainViewModelTest {

    private val saved = mutableMapOf<String, String?>()
    private val context = contextWithPreferences(saved)

    @Test
    fun startsInArabicWithTheThemeOfThePhone() =
        assertEquals(AppSettings(AppTheme.System, AppLanguage.Arabic, NumberStyle.Arabic, AyahTextSize.Medium), reopened())

    @Test
    fun keepsTheSettings() {
        MainViewModel(SettingsPreferences(context)).run {
            setTheme(AppTheme.Dark)
            setLanguage(AppLanguage.English)
            setTextSize(AyahTextSize.Large)
            setRiwaya(Riwaya.Warsh)
            setWarshLetters(WarshLetters.Maghribi)
            setRecitation(Riwaya.Warsh, 7)
        }
        assertEquals(AppSettings(AppTheme.Dark, AppLanguage.English, NumberStyle.Latin, AyahTextSize.Large, Riwaya.Warsh, WarshLetters.Maghribi, warshRecitation = 7), reopened())
    }

    @Test
    fun welcomesOnlyOnce() {
        assertEquals(false, reopened().welcomed)
        MainViewModel(SettingsPreferences(context)).setWelcomed()
        assertEquals(true, reopened().welcomed)
    }

    @Test
    fun choosingTheSameLanguageKeepsTheNumbers() {
        MainViewModel(SettingsPreferences(context)).run {
            setNumbers(NumberStyle.Latin)
            setLanguage(AppLanguage.Arabic)
        }
        assertEquals(NumberStyle.Latin, reopened().numbers)
    }

    @Test
    fun ignoresAnUnknownSavedValue() {
        saved["theme"] = "Sepia"
        assertEquals(AppTheme.System, reopened().theme)
    }

    @Test
    fun turnsArabicDigitsIntoLatinOnes() = assertEquals("604 صفحات", "٦٠٤ صفحات".toLatinDigits())

    private fun reopened() = SettingsPreferences(context).settings.value
}
