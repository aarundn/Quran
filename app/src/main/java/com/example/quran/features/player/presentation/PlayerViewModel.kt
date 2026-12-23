package com.example.quran.features.player.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quran.core.player.BackgroundPlayer
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecitedAyah(val ref: AyahRef, val ayah: Ayah, val ayahCount: Int, val bookmarked: Boolean = false)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val player: BackgroundPlayer,
    private val quranRepository: QuranRepository,
    private val preferences: SettingsPreferences,
) : ViewModel() {
    private val _messages = Channel<Int>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()
    private val riwaya get() = preferences.settings.value.riwaya
    val state = player.state
    val repeating = player.repeating
    val sleepMinutes = player.sleepMinutes
    val position get() = player.position
    val duration get() = player.duration

    @OptIn(ExperimentalCoroutinesApi::class)
    val ayah = player.ayah.flatMapLatest { ref ->
        if (ref == null) flowOf(null)
        else combine(quranRepository.ayahs(riwaya, ref.surah), quranRepository.bookmarks(riwaya)) { ayahs, bookmarks ->
            ayahs.find { it.number == ref.ayah }?.let { ayah ->
                RecitedAyah(ref, ayah, ayahs.size, bookmarked = bookmarks.any { it.ref == ref })
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun listen(from: AyahRef) = launchWithMessage { player.play(from.surah, from.ayah) }
    fun toggleRepeat() = launchWithMessage { player.toggleRepeat() }
    fun toggleBookmark() {
        val ayah = ayah.value ?: return
        viewModelScope.launch { quranRepository.setBookmark(riwaya, ayah.ref, marked = !ayah.bookmarked) }
    }

    fun playPause() = player.playPause()
    fun next() = player.next()
    fun previous() = player.previous()
    fun seekTo(position: Long) = player.seekTo(position)
    fun setSpeed(speed: Float) = player.setSpeed(speed)
    fun setSleepTimer(minutes: Int?) = player.setSleepTimer(minutes)
    fun stop() = player.stop()

    private fun launchWithMessage(action: suspend () -> Int?) {
        viewModelScope.launch { action()?.let { _messages.send(it) } }
    }
}
