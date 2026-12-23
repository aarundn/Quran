package com.example.quran.core.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val THEME = "theme"
private const val LANGUAGE = "language"
private const val NUMBERS = "numbers"
private const val TEXT_SIZE = "text_size"
private const val RIWAYA = "riwaya"
private const val WARSH_LETTERS = "warsh_letters"
private const val HAFS_RECITATION = "hafs_recitation"
private const val WARSH_RECITATION = "warsh_recitation"
private const val WELCOMED = "welcomed"

@Singleton
class SettingsPreferences @Inject constructor(@ApplicationContext context: Context) {

    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings = _settings.asStateFlow()

    fun save(settings: AppSettings) {
        _settings.value = settings
        preferences.edit {
            putString(THEME, settings.theme.name)
            putString(LANGUAGE, settings.language.name)
            putString(NUMBERS, settings.numbers.name)
            putString(TEXT_SIZE, settings.textSize.name)
            putString(RIWAYA, settings.riwaya.name)
            putString(WARSH_LETTERS, settings.warshLetters.name)
            putString(HAFS_RECITATION, settings.hafsRecitation.toString())
            putString(WARSH_RECITATION, settings.warshRecitation.toString())
            putString(WELCOMED, settings.welcomed.toString())
        }
    }

    private fun read() = AppSettings().let { default ->
        AppSettings(
            theme = preferences.enum(THEME, default.theme),
            language = preferences.enum(LANGUAGE, default.language),
            numbers = preferences.enum(NUMBERS, default.numbers),
            textSize = preferences.enum(TEXT_SIZE, default.textSize),
            riwaya = preferences.enum(RIWAYA, default.riwaya),
            warshLetters = preferences.enum(WARSH_LETTERS, default.warshLetters),
            hafsRecitation = preferences.int(HAFS_RECITATION, default.hafsRecitation),
            warshRecitation = preferences.int(WARSH_RECITATION, default.warshRecitation),
            welcomed = preferences.getString(WELCOMED, null)?.toBoolean() ?: default.welcomed,
        )
    }
}

private fun SharedPreferences.int(key: String, default: Int): Int = getString(key, null)?.toIntOrNull() ?: default

private inline fun <reified T : Enum<T>> SharedPreferences.enum(key: String, default: T): T {
    val name = getString(key, null)
    return enumValues<T>().find { it.name == name } ?: default
}
