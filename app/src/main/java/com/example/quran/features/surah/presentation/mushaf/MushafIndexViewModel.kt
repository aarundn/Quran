package com.example.quran.features.surah.presentation.mushaf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.MushafIndex
import com.example.quran.domain.repository.MushafRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MushafIndexState(
    val index: MushafIndex? = null,
    val error: DataError? = null,
)

@HiltViewModel
class MushafIndexViewModel @Inject constructor(
    private val mushafRepository: MushafRepository,
    preferences: SettingsPreferences,
) : ViewModel() {

    private val riwaya = preferences.settings.value.riwaya
    private val _state = MutableStateFlow(MushafIndexState())
    val state = _state.asStateFlow()
    val bookmarks = mushafRepository.bookmarks(riwaya)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = when (val result = mushafRepository.index(riwaya)) {
                is DataResult.Failure -> MushafIndexState(error = result.error)
                is DataResult.Success -> MushafIndexState(result.data)
            }
        }
    }
}
