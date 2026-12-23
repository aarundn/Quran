package com.example.quran.features.surah.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.quran.common.navigation.Destination.Details
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val quranRepository: QuranRepository,
) : ViewModel() {

    // TODO: use the riwaya the reader chose, once there is a screen to choose it
    private val riwaya = Riwaya.Hafs
    private val route = savedStateHandle.toRoute<Details>()
    val startAyah = route.ayah

    val state = combine(
        quranRepository.surahs(riwaya),
        quranRepository.ayahs(riwaya, route.surahId),
    ) { surahs, ayahs ->
        DetailsState(surahs.find { it.number == route.surahId }, ayahs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailsState())

    fun saveLastRead(ayah: Int) {
        viewModelScope.launch { quranRepository.saveLastRead(riwaya, route.surahId, ayah) }
    }
}
