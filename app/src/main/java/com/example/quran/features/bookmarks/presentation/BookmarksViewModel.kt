package com.example.quran.features.bookmarks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.AyahBookmark
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.MushafPlace
import com.example.quran.domain.repository.MushafRepository
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookmarksState(val ayahs: List<AyahBookmark>, val pages: List<MushafPlace>)

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val mushafRepository: MushafRepository,
    preferences: SettingsPreferences,
) : ViewModel() {

    private val riwaya = preferences.settings.value.riwaya

    /** Null while it loads. */
    val state = combine(
        quranRepository.bookmarks(riwaya),
        mushafRepository.bookmarks(riwaya).map { places(it) },
    ) { ayahs, pages -> BookmarksState(ayahs, pages) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setBookmark(ayah: AyahRef, marked: Boolean) {
        viewModelScope.launch { quranRepository.setBookmark(riwaya, ayah, marked) }
    }

    private suspend fun places(pages: List<Int>): List<MushafPlace> {
        if (pages.isEmpty()) return emptyList()
        return when (val result = mushafRepository.index(riwaya)) {
            is DataResult.Failure -> emptyList()
            is DataResult.Success -> pages.map { result.data.pages[it - 1] }
        }
    }
}
