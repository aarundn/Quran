package com.example.quran.features.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.repository.RecitationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecitersState(
    val hafs: List<Recitation> = emptyList(),
    val warsh: List<Recitation> = emptyList(),
    val error: DataError? = null,
) {
    fun recitations(riwaya: Riwaya) = when (riwaya) {
        Riwaya.Hafs -> hafs
        Riwaya.Warsh -> warsh
    }
}

@HiltViewModel
class RecitersViewModel @Inject constructor(
    private val recitationRepository: RecitationRepository,
) : ViewModel() {

    private val error = MutableStateFlow<DataError?>(null)

    val state = combine(
        recitationRepository.recitations(Riwaya.Hafs),
        recitationRepository.recitations(Riwaya.Warsh),
        error,
        ::RecitersState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecitersState())

    init {
        load()
    }

    fun load() {
        error.value = null
        viewModelScope.launch {
            val result = recitationRepository.refresh()
            if (result is DataResult.Failure) error.value = result.error
        }
    }
}

/** Finds a name however its hamzas and spaces are typed. */
fun Recitation.matches(query: String): Boolean =
    query.searchKey().let { it in reciter.searchKey() || it in englishReciter.searchKey() }

private fun String.searchKey() = lowercase()
    .filter { it.isLetterOrDigit() }
    .replace(Regex("[أإآٱ]"), "ا")
    .replace('ة', 'ه')
    .replace('ى', 'ي')
