package com.example.quran.features.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.common.components.quran.toLatinDigits
import com.example.quran.core.settings.RecentSearches
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.AyahMatch
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.domain.search.matches
import com.example.quran.domain.search.searchPattern
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlinx.coroutines.launch

private const val TYPING_DELAY_MS = 250L
private const val MIN_LETTERS_FOR_AYAHS = 2

/** [loading] and [error] are about the text of the ayahs. The surahs are always there. */
data class SearchResults(
    val surahs: List<SurahInfo>,
    val ayahs: List<AyahMatch>,
    val loading: Boolean = false,
    val error: DataError? = null,
) {
    val isEmpty get() = surahs.isEmpty() && ayahs.isEmpty() && !loading && error == null
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val recentSearches: RecentSearches,
    preferences: SettingsPreferences,
) : ViewModel() {

    private val riwaya = preferences.settings.value.riwaya
    private val query = MutableStateFlow("")
    private val text = MutableStateFlow<DataResult<Unit>?>(null)
    val recent = recentSearches.searches

    /** Null before the first search. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val results = combine(query, text, ::Pair).mapLatest { (query, text) ->
        if (query.isEmpty()) return@mapLatest null
        delay(TYPING_DELAY_MS)
        val number = query.toLatinDigits().toIntOrNull()
        val surahs = quranRepository.surahs(riwaya).first().filter { it.number == number || it.matches(query) }
        when {
            query.length < MIN_LETTERS_FOR_AYAHS || searchPattern(query) == null -> SearchResults(surahs, emptyList())
            text == null -> SearchResults(surahs, emptyList(), loading = true)
            text is DataResult.Failure -> SearchResults(surahs, emptyList(), error = text.error)
            else -> SearchResults(surahs, quranRepository.search(riwaya, query))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        load()
    }

    fun load() {
        text.value = null
        viewModelScope.launch { text.value = quranRepository.ensureText(riwaya) }
    }

    fun search(text: String) {
        query.value = text.trim()
    }

    fun saveSearch() = recentSearches.add(query.value)
    fun clearRecent() = recentSearches.clear()
}
