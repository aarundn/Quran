package com.example.quran.features.surah.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
) : ViewModel() {

    // TODO: use the riwaya the reader chose, once there is a screen to choose it
    private val riwaya = Riwaya.Hafs
    private val error = MutableStateFlow<HomeError?>(null)

    val state = combine(
        quranRepository.surahs(riwaya),
        quranRepository.lastRead(riwaya),
        error,
        ::HomeState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())

    init {
        load()
    }

    /** Downloads the text the first time. Also used to try again after an error. */
    fun load() {
        error.value = null
        viewModelScope.launch {
            try {
                quranRepository.ensureText(riwaya)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Could not load the $riwaya text", e)
                error.value = if (e is IOException) HomeError.Offline else HomeError.Other
            }
        }
    }
}
