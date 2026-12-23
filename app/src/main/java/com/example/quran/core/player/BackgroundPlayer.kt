package com.example.quran.core.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.quran.R
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.repository.DownloadRepository
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.domain.repository.RecitationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Recites the Mushaf from surah to surah through [PlaybackService], also when the app is closed. */
@Singleton
class BackgroundPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
    downloads: DownloadRepository,
    recitations: RecitationRepository,
    quran: QuranRepository,
    preferences: SettingsPreferences,
) : RecitationPlayer(downloads, recitations, quran, preferences) {

    private var sleepJob: Job? = null
    private val _sleepMinutes = MutableStateFlow<Int?>(null)
    val sleepMinutes = _sleepMinutes.asStateFlow()

    override val continuesAfterSurah = true

    // Android takes the colors of the notification from it.
    override val artwork: Uri get() = Uri.parse("android.resource://${context.packageName}/${R.drawable.recitation_artwork}")

    init {
        // Another reciter starts the surah again.
        scope.launch {
            preferences.settings.map { it.recitation(it.riwaya) }.distinctUntilChanged().drop(1).collectLatest {
                val open = state.value ?: return@collectLatest
                if (play(open.surah, start = open.playing) != null) stop()
            }
        }
    }

    fun next() {
        player?.seekToNextMediaItem()
        onMoved()
    }

    fun previous() {
        player?.seekToPreviousMediaItem()
        onMoved()
    }

    fun setSpeed(speed: Float) {
        player?.setPlaybackSpeed(speed)
    }

    /** Returns a message when the ayahs of this recording cannot be repeated. */
    @StringRes
    suspend fun toggleRepeat(): Int? {
        if (state.value == null) return null
        if (!repeating.value) return startRepeating()
        stopRepeating()
        return null
    }

    fun setSleepTimer(minutes: Int?) {
        sleepJob?.cancel()
        _sleepMinutes.value = minutes
        sleepJob = minutes?.let {
            scope.launch {
                delay(it * 60_000L)
                pause()
                _sleepMinutes.value = null
            }
        }
    }

    override fun stop() {
        super.stop()
        setSleepTimer(null)
    }

    override suspend fun open(): Player {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token)
            .setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) = onClosed()
            })
            .buildAsync()
        return suspendCancellableCoroutine<Player> { continuation ->
            future.addListener(
                {
                    try {
                        continuation.resume(future.get())
                    } catch (e: Exception) {
                        continuation.resumeWithException(e)
                    }
                },
                ContextCompat.getMainExecutor(context),
            )
        }
    }
}
