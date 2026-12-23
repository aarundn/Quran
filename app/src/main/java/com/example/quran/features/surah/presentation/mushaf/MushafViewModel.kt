package com.example.quran.features.surah.presentation.mushaf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.MushafLine
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.repository.MushafRepository
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MushafViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val mushafRepository: MushafRepository,
) : ViewModel() {

    private val riwaya = Riwaya.Hafs
    private val _state = MutableStateFlow(MushafState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = MushafState()
        viewModelScope.launch {
            _state.value = when (val result = quranRepository.ensureText(riwaya)) {
                is DataResult.Failure -> MushafState(error = result.error)
                is DataResult.Success -> MushafState(startPage = quranRepository.lastRead(riwaya).first()?.page ?: 1)
            }
        }
    }

    suspend fun page(number: Int): MushafPage? = when (val result = mushafRepository.page(number)) {
        is DataResult.Success -> result.data
        is DataResult.Failure -> {
            _state.value = MushafState(error = result.error)
            null
        }
    }

    fun saveLastRead(pageNumber: Int) {
        viewModelScope.launch {
            // The surah screen may have saved a later ayah of this same page.
            if (quranRepository.lastRead(riwaya).first()?.page == pageNumber) return@launch
            val firstWord = page(pageNumber)?.lines?.filterIsInstance<MushafLine.Words>()?.first()?.words?.first() ?: return@launch
            quranRepository.saveLastRead(riwaya, firstWord.surah, firstWord.ayah)
        }
    }
}
