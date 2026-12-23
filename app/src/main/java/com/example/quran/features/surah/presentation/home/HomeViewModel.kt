package com.example.quran.features.surah.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.core.network.NetworkMonitor
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    networkMonitor: NetworkMonitor,
    preferences: SettingsPreferences,
) : ViewModel() {

    private val riwaya = preferences.settings.map { it.riwaya }.distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, preferences.settings.value.riwaya)
    private val error = MutableStateFlow<DataError?>(null)
    private var loading: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val state = riwaya.flatMapLatest { riwaya ->
        combine(quranRepository.surahs(riwaya), quranRepository.lastRead(riwaya), error, ::HomeState)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())

    init {
        viewModelScope.launch { riwaya.collect { load() } }
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online && error.value == DataError.Offline) load()
            }
        }
    }

    fun load() {
        error.value = null
        loading?.cancel()
        loading = viewModelScope.launch {
            val result = quranRepository.ensureText(riwaya.value)
            if (result is DataResult.Failure) error.value = result.error
        }
    }
}
