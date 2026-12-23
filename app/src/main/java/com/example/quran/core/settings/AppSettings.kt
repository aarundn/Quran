package com.example.quran.core.settings

import com.example.quran.core.ui.theme.AyahTextSize

data class AppSettings(
    val theme: AppTheme = AppTheme.System,
    val language: AppLanguage = AppLanguage.Arabic,
    val numbers: NumberStyle = NumberStyle.Arabic,
    val textSize: AyahTextSize = AyahTextSize.Medium,
)

enum class AppTheme { Light, Dark, System }

enum class AppLanguage(val code: String, val label: String) {
    Arabic("ar", "العربية"),
    English("en", "English"),
}

enum class NumberStyle(val sample: String) {
    Arabic("١٢٣"),
    Latin("123"),
}
