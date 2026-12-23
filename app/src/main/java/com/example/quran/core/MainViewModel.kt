package com.example.quran.core

import androidx.lifecycle.ViewModel
import com.example.quran.core.settings.AppLanguage
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.settings.AppTheme
import com.example.quran.core.settings.NumberStyle
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.core.settings.WarshLetters
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.domain.model.Riwaya
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val preferences: SettingsPreferences,
) : ViewModel() {

    val settings = preferences.settings

    fun setWelcomed() = update { copy(welcomed = true) }

    fun setTheme(theme: AppTheme) = update { copy(theme = theme) }

    fun setLanguage(language: AppLanguage) = update {
        val numbers = if (language == AppLanguage.Arabic) NumberStyle.Arabic else NumberStyle.Latin
        if (language == this.language) this else copy(language = language, numbers = numbers)
    }

    fun setNumbers(numbers: NumberStyle) = update { copy(numbers = numbers) }

    fun setTextSize(textSize: AyahTextSize) = update { copy(textSize = textSize) }

    fun setRiwaya(riwaya: Riwaya) = update { copy(riwaya = riwaya) }

    fun setWarshLetters(letters: WarshLetters) = update { copy(warshLetters = letters) }

    fun setRecitation(riwaya: Riwaya, id: Int) = update {
        when (riwaya) {
            Riwaya.Hafs -> copy(hafsRecitation = id)
            Riwaya.Warsh -> copy(warshRecitation = id)
        }
    }

    private fun update(change: AppSettings.() -> AppSettings) = preferences.save(settings.value.change())
}
