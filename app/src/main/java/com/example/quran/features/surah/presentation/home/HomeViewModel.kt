package com.example.quran.features.surah.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    quranRepository: QuranRepository,
    preferences: SettingsPreferences,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val state = preferences.settings.map { it.riwaya }.distinctUntilChanged().flatMapLatest { riwaya ->
        combine(quranRepository.surahs(riwaya), quranRepository.lastRead(riwaya), ::HomeState)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())
}
