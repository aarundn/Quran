package com.example.quran.features.surah.presentation.details

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    @ApplicationContext val context: Context,
): ViewModel() {


    private val _state = MutableStateFlow(DetailsState())
    val state = _state.asStateFlow()
    private var _exoPlayer: ExoPlayer? = null
    val exoPlayer: ExoPlayer
        get() = _exoPlayer ?: createPlayer().also { _exoPlayer = it }

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration


    suspend fun getSurahDetails(surahNumber: Int) {
        _state.update { it.copy(isLoading = true) }
        // TODO: use the riwaya the reader chose, once there is a screen to choose it
        val surah = quranRepository.surahs(Riwaya.Hafs).first().find { it.number == surahNumber }
        val ayahs = quranRepository.ayahs(Riwaya.Hafs, surahNumber).first()
        _state.update { it.copy(surah = surah, ayahs = ayahs, isLoading = false) }
    }

    private fun createPlayer(): ExoPlayer {
        return ExoPlayer.Builder(context)
            .build()
            .apply {
                playWhenReady = false
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        when (state) {
                            Player.STATE_READY -> {
                                _duration.value = exoPlayer.duration
                            }
                            Player.STATE_IDLE -> {
                                _duration.value = 0
                            }
                            Player.STATE_BUFFERING -> {
                                _state.update {
                                    it.copy(
                                        isPlaying = false
                                    )
                                }
                            }
                        }
                        if (state == Player.STATE_ENDED) {
                            pause()
                            _state.update {
                                it.copy(
                                    isPlaying = false
                                )
                            }
                            exoPlayer.seekTo(0)
                            exoPlayer.pause()
                        }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        _state.update { state ->
                            state.copy(
                                isPlaying = isPlaying,
                                duration = exoPlayer.duration.toFloat()
                            )
                        }
                        if (isPlaying) {
                            startTrackingProgress()
                        }
                    }
                })
            }
    }

    // TODO: nothing calls this until the recitations come from the audio API
    fun setMedia(url: String) {
        val item = MediaItem.fromUri(url)
        exoPlayer.setMediaItem(item)
        exoPlayer.prepare()
        _duration.value = exoPlayer.duration
    }

    fun togglePlayback() {
            if (exoPlayer.isPlaying) {
                exoPlayer.pause()
            } else {
                exoPlayer.play()
            }
            _state.update { state ->
                state.copy(
                    isPlaying = exoPlayer.isPlaying
                )
            }
    }

    private fun startTrackingProgress() {
        viewModelScope.launch {
            while (exoPlayer.isPlaying) {
                _currentPosition.value = exoPlayer.currentPosition
                _duration.value = exoPlayer.duration
                delay(10)
            }
        }
    }
    override fun onCleared() {
        super.onCleared()
        exoPlayer.release()
    }

}