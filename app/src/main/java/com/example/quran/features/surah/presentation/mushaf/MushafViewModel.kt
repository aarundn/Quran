package com.example.quran.features.surah.presentation.mushaf

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.common.navigation.LAST_READ_PAGE
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.repository.MushafRepository
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MushafViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val mushafRepository: MushafRepository,
    preferences: SettingsPreferences,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val riwaya = preferences.settings.value.riwaya
    private val chosenPage = savedStateHandle.get<Int>("page")?.takeIf { it != LAST_READ_PAGE }
    private val _state = MutableStateFlow(MushafState())
    val state = _state.asStateFlow()
    val bookmarks = mushafRepository.bookmarks(riwaya)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        load()
    }

    fun load() {
        _state.value = MushafState()
        viewModelScope.launch {
            _state.value = when (val result = quranRepository.ensureText(riwaya)) {
                is DataResult.Failure -> MushafState(error = result.error)
                is DataResult.Success -> MushafState(startPage = chosenPage ?: quranRepository.lastRead(riwaya).first()?.page ?: 1)
            }
        }
    }

    suspend fun page(number: Int): MushafPage? = when (val result = mushafRepository.page(riwaya, number)) {
        is DataResult.Success -> result.data
        is DataResult.Failure -> {
            _state.value = MushafState(error = result.error)
            null
        }
    }

    fun toggleBookmark(page: Int) {
        viewModelScope.launch { mushafRepository.setBookmark(riwaya, page, marked = page !in bookmarks.value) }
    }

    fun saveLastRead(pageNumber: Int) {
        viewModelScope.launch {
            // The surah screen may have saved a later ayah of this same page.
            if (quranRepository.lastRead(riwaya).first()?.page == pageNumber) return@launch
            val page = page(pageNumber) ?: return@launch
            quranRepository.saveLastRead(riwaya, page.surah.number, page.firstAyah)
        }
    }
}
