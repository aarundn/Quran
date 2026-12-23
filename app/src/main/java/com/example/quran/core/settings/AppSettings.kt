package com.example.quran.core.settings

import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranFont
import com.example.quran.domain.model.Riwaya

data class AppSettings(
    val theme: AppTheme = AppTheme.System,
    val language: AppLanguage = AppLanguage.Arabic,
    val numbers: NumberStyle = NumberStyle.Arabic,
    val textSize: AyahTextSize = AyahTextSize.Medium,
    val riwaya: Riwaya = Riwaya.Hafs,
    val warshLetters: WarshLetters = WarshLetters.Eastern,
    val hafsRecitation: Int = 123, // Mishary Alafasy
    val warshRecitation: Int = 52, // Abdul Basit
    val welcomed: Boolean = false,
) {
    fun recitation(riwaya: Riwaya): Int = when (riwaya) {
        Riwaya.Hafs -> hafsRecitation
        Riwaya.Warsh -> warshRecitation
    }

    val quranFont: QuranFont
        get() = when (riwaya) {
            Riwaya.Hafs -> QuranFont.Hafs
            Riwaya.Warsh -> warshLetters.font
        }
}

enum class AppTheme { Light, Dark, System }

enum class AppLanguage(val code: String, val label: String) {
    Arabic("ar", "العربية"),
    English("en", "English"),
}

/** Two ways to write the same Warsh text: the Maghribi one puts the dots of fa and qaf differently. */
enum class WarshLetters(val font: QuranFont) {
    Eastern(QuranFont.WarshEastern),
    Maghribi(QuranFont.WarshMaghribi),
}

enum class NumberStyle(val sample: String) {
    Arabic("١٢٣"),
    Latin("123"),
}
