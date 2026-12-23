package com.example.quran.core.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.annotation.StringRes
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.example.quran.R
import com.example.quran.common.components.message
import com.example.quran.core.settings.AppLanguage
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.data.utils.resultOf
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.AyahTiming
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.model.at
import com.example.quran.domain.repository.DownloadRepository
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.domain.repository.RecitationRepository
import com.example.quran.features.surah.presentation.components.simpleArabic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val AYAH_INTERVAL_MS = 200L
private const val REPEAT_INTERVAL_MS = 100L
private const val REPEAT_MARGIN_MS = 200L

data class PlayerState(
    val recitationId: Int,
    val surah: Int,
    val title: String,
    val reciter: String,
    val playing: Boolean,
    val failed: Boolean = false,
    val speed: Float = 1f,
)

data class SurahTimings(val surah: Int, val ayahs: List<AyahTiming>)

/** What [SurahPlayer] and [BackgroundPlayer] share. Call it from the main thread, as Media3 requires. */
@kotlin.OptIn(ExperimentalCoroutinesApi::class)
abstract class RecitationPlayer(
    private val downloads: DownloadRepository,
    private val recitations: RecitationRepository,
    private val quran: QuranRepository,
    private val preferences: SettingsPreferences,
) {
    protected var player: Player? = null
        private set
    protected val scope = MainScope()
    private val opening = Mutex()
    private var repeatJob: Job? = null
    private var repeatedAyah: AyahTiming? = null
    private val _repeating = MutableStateFlow(false)
    val repeating = _repeating.asStateFlow()
    private val _state = MutableStateFlow<PlayerState?>(null)

    /** Null when nothing is open. */
    val state = _state.asStateFlow()

    protected val timings: Flow<SurahTimings?> = _state
        .distinctUntilChanged { old, new -> old?.recitationId == new?.recitationId && old?.surah == new?.surah }
        .transformLatest<PlayerState?, SurahTimings?> { open ->
            emit(null)
            if (open != null) emit(SurahTimings(open.surah, timingsOrEmpty(open.recitationId, open.surah)))
        }

    /** The ayah being recited, or null when it is not known. */
    val ayah: Flow<AyahRef?> = timings.transformLatest<SurahTimings?, AyahRef?> { timings ->
        emit(null)
        while (timings != null && timings.ayahs.isNotEmpty()) {
            emit(timings.ayahs.at(position)?.let { AyahRef(timings.surah, it.ayah) })
            delay(AYAH_INTERVAL_MS)
        }
    }.distinctUntilChanged()

    val position: Long get() = player?.currentPosition ?: 0
    val duration: Long get() = player?.duration ?: 0

    protected abstract val continuesAfterSurah: Boolean

    protected open val artwork: Uri? = null

    protected abstract suspend fun open(): Player

    /** Called when the listener moves to another place. */
    protected fun onMoved() {
        repeatedAyah = null
    }

    /** Plays with the reciter of the settings, and returns a message when something is wrong. */
    @StringRes
    suspend fun play(surah: Int, ayah: Int = 1, start: Boolean = true): Int? {
        val settings = preferences.settings.value
        val recitation = when (val result = recitations.recitation(settings.riwaya, settings.recitation(settings.riwaya))) {
            is DataResult.Failure -> return result.error.message
            is DataResult.Success -> result.data
        }
        if (surah !in recitation.surahs) return R.string.surah_not_recorded
        // The first ayah starts with the basmala before it.
        val timing = if (ayah == 1) null else when (val result = recitations.timings(recitation.id, surah)) {
            is DataResult.Failure -> return result.error.message
            is DataResult.Success -> result.data.find { it.ayah == ayah }
        }
        val position = timing?.startMs ?: 0L
        val result = resultOf {
            val player = openPlayer()
            if (player.currentMediaItem?.mediaId == mediaId(recitation, surah) && player.playerError == null) {
                player.seekTo(position)
            } else {
                val surahs = quran.surahs(settings.riwaya).first()
                    .filter { it.number in recitation.surahs && (continuesAfterSurah || it.number == surah) }
                player.setMediaItems(mediaItems(recitation, surahs, settings.language), surahs.indexOfFirst { it.number == surah }, position)
            }
            onMoved()
            player.prepare()
            player.playWhenReady = start
        }
        return when {
            result is DataResult.Failure -> result.error.message
            ayah > 1 && timing == null -> R.string.no_ayah_timings
            else -> null
        }
    }

    fun playPause() {
        val player = player ?: return
        if (player.isStarted()) {
            player.pause()
            return
        }
        when (player.playbackState) {
            Player.STATE_IDLE -> player.prepare()
            Player.STATE_ENDED -> player.seekTo(0L)
        }
        player.play()
    }

    fun pause() {
        player?.pause()
    }

    fun seekTo(position: Long) {
        player?.seekTo(position)
        onMoved()
    }

    /** Repeats the ayah being recited, or returns a message when this recording has no ayah timings. */
    @StringRes
    suspend fun startRepeating(): Int? {
        val open = state.filterNotNull().first()
        if (timingsOrEmpty(open.recitationId, open.surah).isEmpty()) return R.string.no_ayah_timings
        _repeating.value = true
        repeatJob?.cancel()
        repeatJob = scope.launch { repeatAyah() }
        return null
    }

    fun stopRepeating() {
        repeatJob?.cancel()
        _repeating.value = false
    }

    private suspend fun repeatAyah() = timings.collectLatest { surah ->
        repeatedAyah = null
        while (surah != null && surah.ayahs.isNotEmpty()) {
            val now = position
            // The position may pass the end a little before it is checked.
            val ayah = repeatedAyah?.takeIf { now in it.startMs..it.endMs + 1_000 } ?: surah.ayahs.at(now)
            repeatedAyah = ayah
            val finished = ayah != null && now >= ayah.endMs - REPEAT_MARGIN_MS || player?.playbackState == Player.STATE_ENDED
            if (ayah != null && finished) player?.seekTo(ayah.startMs)
            delay(REPEAT_INTERVAL_MS)
        }
    }

    open fun stop() {
        stopRepeating()
        player?.let {
            it.stop()
            it.clearMediaItems()
        }
    }

    protected fun onClosed() {
        player = null
        _state.value = null
    }

    private suspend fun openPlayer(): Player = opening.withLock {
        player ?: open().also { opened ->
            opened.addListener(object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    _state.value = player.toState()
                }
            })
            player = opened
        }
    }

    private suspend fun timingsOrEmpty(recitationId: Int, surah: Int): List<AyahTiming> =
        when (val result = recitations.timings(recitationId, surah)) {
            is DataResult.Failure -> emptyList()
            is DataResult.Success -> result.data
        }

    private suspend fun mediaItems(recitation: Recitation, surahs: List<SurahInfo>, language: AppLanguage): List<MediaItem> {
        val files = downloads.downloadedFiles(recitation)
        return surahs.map { surah ->
            MediaItem.Builder()
                .setMediaId(mediaId(recitation, surah.number))
                .setUri(files[surah.number]?.let(Uri::fromFile) ?: Uri.parse(recitation.audioUrl(surah.number)))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(surah.title(language))
                        .setArtist(if (language == AppLanguage.Arabic) recitation.reciter else recitation.englishReciter)
                        .setArtworkUri(artwork)
                        .build()
                )
                .build()
        }
    }
}

/** Stops for calls, other audio and unplugged headphones. */
@OptIn(UnstableApi::class)
internal fun recitationExoPlayer(context: Context): ExoPlayer {
    val speech = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
        .build()
    return ExoPlayer.Builder(context)
        .setAudioAttributes(speech, true)
        .setHandleAudioBecomingNoisy(true)
        .setWakeMode(C.WAKE_MODE_NETWORK)
        .build()
}

fun SurahInfo.title(language: AppLanguage): String =
    if (language == AppLanguage.Arabic) "سورة ${simpleArabic(name)}" else englishName

private fun mediaId(recitation: Recitation, surah: Int) = "${recitation.id}/$surah"

// True while it loads, unlike Player.isPlaying.
private fun Player.isStarted() =
    playWhenReady && (playbackState == Player.STATE_READY || playbackState == Player.STATE_BUFFERING)

private fun Player.toState(): PlayerState? {
    val item = currentMediaItem ?: return null
    val (recitation, surah) = item.mediaId.split('/').map { it.toInt() }
    return PlayerState(
        recitationId = recitation,
        surah = surah,
        title = item.mediaMetadata.title?.toString().orEmpty(),
        reciter = item.mediaMetadata.artist?.toString().orEmpty(),
        playing = isStarted(),
        failed = playerError != null,
        speed = playbackParameters.speed,
    )
}
