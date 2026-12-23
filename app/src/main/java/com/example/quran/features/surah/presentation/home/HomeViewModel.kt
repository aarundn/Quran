package com.example.quran.features.surah.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.core.network.NetworkMonitor
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    // TODO: use the riwaya the reader chose, once there is a screen to choose it
    private val riwaya = Riwaya.Hafs
    private val error = MutableStateFlow<DataError?>(null)

    val state = combine(
        quranRepository.surahs(riwaya),
        quranRepository.lastRead(riwaya),
        error,
        ::HomeState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())

    init {
        load()
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online && error.value == DataError.Offline) load()
            }
        }
    }

    fun load() {
        error.value = null
        viewModelScope.launch {
            val result = quranRepository.ensureText(riwaya)
            if (result is DataResult.Failure) error.value = result.error
        }
    }
}
