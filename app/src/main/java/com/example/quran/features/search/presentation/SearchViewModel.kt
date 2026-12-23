package com.example.quran.features.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.common.components.quran.toLatinDigits
import com.example.quran.core.settings.RecentSearches
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.AyahMatch
import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.domain.search.matches
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

private const val TYPING_DELAY_MS = 250L
private const val MIN_LETTERS_FOR_AYAHS = 2

data class SearchResults(val surahs: List<SurahInfo>, val ayahs: List<AyahMatch>) {
    val isEmpty get() = surahs.isEmpty() && ayahs.isEmpty()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val recentSearches: RecentSearches,
    preferences: SettingsPreferences,
) : ViewModel() {

    private val riwaya = preferences.settings.value.riwaya
    private val query = MutableStateFlow("")
    val recent = recentSearches.searches

    /** Null before the first search. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val results = query.mapLatest { query ->
        if (query.isEmpty()) return@mapLatest null
        delay(TYPING_DELAY_MS)
        val number = query.toLatinDigits().toIntOrNull()
        SearchResults(
            surahs = quranRepository.surahs(riwaya).first().filter { it.number == number || it.matches(query) },
            ayahs = if (query.length < MIN_LETTERS_FOR_AYAHS) emptyList() else quranRepository.search(riwaya, query),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun search(text: String) {
        query.value = text.trim()
    }

    fun saveSearch() = recentSearches.add(query.value)
    fun clearRecent() = recentSearches.clear()
}
