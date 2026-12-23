package com.example.quran.features.surah.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.quran.R
import com.example.quran.common.components.message
import com.example.quran.common.navigation.Destination.Details
import com.example.quran.core.network.NetworkMonitor
import com.example.quran.core.player.SurahPlayer
import com.example.quran.core.player.title
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.DownloadState
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.repository.DownloadRepository
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.domain.repository.RecitationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val quranRepository: QuranRepository,
    private val recitationRepository: RecitationRepository,
    private val downloads: DownloadRepository,
    private val player: SurahPlayer,
    private val preferences: SettingsPreferences,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val riwaya = preferences.settings.value.riwaya
    private val route = savedStateHandle.toRoute<Details>()
    private val _messages = Channel<Int>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()
    val startAyah = route.ayah
    private val error = MutableStateFlow<DataError?>(null)
    private var loading: Job? = null
    private var starting: Job? = null
    private val _repeatingAyah = MutableStateFlow<Int?>(null)
    val repeatingAyah = _repeatingAyah.asStateFlow()

    val state = combine(
        quranRepository.surahs(riwaya),
        quranRepository.ayahs(riwaya, route.surahId),
        error,
    ) { surahs, ayahs, error ->
        DetailsState(surahs.find { it.number == route.surahId }, ayahs, error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailsState())

    val playing = player.state.map { it != null && it.playing }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val playingAyah = combine(player.state, player.ayah) { state, ayah ->
        ayah?.ayah?.takeIf { state != null && state.playing }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val download = combine(recitationRepository.recitations(riwaya), preferences.settings) { recitations, settings ->
        recitations.find { it.id == settings.recitation(riwaya) }
    }.distinctUntilChanged().flatMapLatest { recitation ->
        if (recitation == null) flowOf(DownloadState.NotDownloaded) else downloads.state(recitation, route.surahId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DownloadState.NotDownloaded)

    val bookmarks = quranRepository.bookmarks(riwaya).map { bookmarks ->
        bookmarks.filter { it.surah.number == route.surahId }.map { it.ayah.number }.toSet()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        load()
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online -> if (online && error.value == DataError.Offline) load() }
        }
        viewModelScope.launch {
            player.state.map { it != null && it.failed }.distinctUntilChanged().filter { it }
                .collect { _messages.send(R.string.playback_failed) }
        }
    }

    fun load() {
        error.value = null
        loading?.cancel()
        loading = viewModelScope.launch {
            val result = quranRepository.ensureText(riwaya)
            if (result is DataResult.Failure) error.value = result.error
        }
    }

    fun saveLastRead(ayah: Int) {
        viewModelScope.launch { quranRepository.saveLastRead(riwaya, route.surahId, ayah) }
    }

    fun toggleBookmark(ayah: Int) {
        viewModelScope.launch {
            quranRepository.setBookmark(riwaya, AyahRef(route.surahId, ayah), marked = ayah !in bookmarks.value)
        }
    }

    fun playPause() {
        val open = player.state.value
        if (open != null && !open.failed) player.playPause() else playFrom(1)
    }

    fun playPauseAyah(ayah: Int) {
        if (playingAyah.value == ayah) player.pause() else playFrom(ayah)
    }

    /** Repeats the ayah until it is called again or another ayah is played. */
    fun toggleRepeat(ayah: Int) {
        if (repeatingAyah.value == ayah) {
            stopRepeating()
            return
        }
        val reciting = playingAyah.value == ayah
        starting?.cancel()
        stopRepeating()
        starting = viewModelScope.launch {
            val message = (if (reciting) null else player.play(route.surahId, ayah)) ?: player.startRepeating()
            if (message == null) _repeatingAyah.value = ayah else _messages.send(message)
        }
    }

    private fun stopRepeating() {
        _repeatingAyah.value = null
        player.stopRepeating()
    }

    fun pause() {
        starting?.cancel()
        player.pause()
    }

    private fun playFrom(ayah: Int) {
        starting?.cancel()
        if (repeatingAyah.value != ayah) stopRepeating()
        starting = viewModelScope.launch { player.play(route.surahId, ayah)?.let { _messages.send(it) } }
    }

    override fun onCleared() = player.release()

    fun download() = withRecitation { recitation ->
        val surah = quranRepository.surahs(riwaya).first().first { it.number == route.surahId }
        // Saved with the audio, to follow the ayahs offline.
        recitationRepository.timings(recitation.id, route.surahId)
        downloads.download(recitation, route.surahId, surah.title(preferences.settings.value.language))
    }

    fun deleteDownload() = withRecitation {
        stopRepeating()
        player.stop()
        downloads.delete(it, route.surahId)
    }

    private fun withRecitation(action: suspend (Recitation) -> DataResult<Unit>) {
        viewModelScope.launch {
            val result = when (val recitation = recitationRepository.recitation(riwaya, preferences.settings.value.recitation(riwaya))) {
                is DataResult.Failure -> recitation
                is DataResult.Success -> {
                    if (route.surahId !in recitation.data.surahs) {
                        _messages.send(R.string.surah_not_recorded)
                        return@launch
                    }
                    action(recitation.data)
                }
            }
            if (result is DataResult.Failure) _messages.send(result.error.message)
        }
    }
}
