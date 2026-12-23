package com.example.quran.core

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.example.quran.common.components.quran.toLatinDigits
import com.example.quran.core.settings.AppLanguage
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.settings.AppTheme
import com.example.quran.core.settings.NumberStyle
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.core.ui.theme.AyahTextSize
import org.junit.Assert.assertEquals
import org.junit.Test
import java.lang.reflect.Proxy

class MainViewModelTest {

    private val saved = mutableMapOf<String, String?>()
    private val context: Context = object : ContextWrapper(null) {
        override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = fakePreferences(saved)
    }

    @Test
    fun startsInArabicWithTheThemeOfThePhone() =
        assertEquals(AppSettings(AppTheme.System, AppLanguage.Arabic, NumberStyle.Arabic, AyahTextSize.Medium), reopened())

    @Test
    fun keepsTheSettings() {
        MainViewModel(SettingsPreferences(context)).run {
            setTheme(AppTheme.Dark)
            setLanguage(AppLanguage.English)
            setTextSize(AyahTextSize.Large)
        }
        assertEquals(AppSettings(AppTheme.Dark, AppLanguage.English, NumberStyle.Latin, AyahTextSize.Large), reopened())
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

private fun fakePreferences(saved: MutableMap<String, String?>): SharedPreferences {
    val editor = fake<SharedPreferences.Editor> { proxy, name, args ->
        if (name == "putString") saved[args[0] as String] = args[1] as String?
        if (name == "putString") proxy else null
    }
    return fake { _, name, args -> if (name == "getString") saved[args[0]] ?: args[1] else editor }
}

private inline fun <reified T> fake(crossinline answer: (proxy: Any, name: String, args: Array<Any?>) -> Any?): T =
    Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { proxy, method, args ->
        answer(proxy, method.name, args ?: emptyArray())
    } as T
