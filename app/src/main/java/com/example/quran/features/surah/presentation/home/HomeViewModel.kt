package com.example.quran.features.surah.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.domain.repository.RecitationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
    quranRepository: QuranRepository,
    recitationRepository: RecitationRepository,
    preferences: SettingsPreferences,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val state = preferences.settings.map { it.riwaya to it.recitation(it.riwaya) }.distinctUntilChanged().flatMapLatest { (riwaya, id) ->
        combine(
            quranRepository.surahs(riwaya),
            quranRepository.lastRead(riwaya),
            recitationRepository.recitations(riwaya).map { recitations -> recitations.find { it.id == id } },
            ::HomeState,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())

    init {
        // The menu shows the name of the reciter, which is only known once the list was downloaded.
        viewModelScope.launch {
            val settings = preferences.settings.value
            recitationRepository.recitation(settings.riwaya, settings.recitation(settings.riwaya))
        }
    }
}
