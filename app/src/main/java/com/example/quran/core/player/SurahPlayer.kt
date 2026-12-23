package com.example.quran.core.player

import android.content.Context
import androidx.media3.common.Player
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.repository.DownloadRepository
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.domain.repository.RecitationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.cancel

/** Recites one surah for a screen that follows it. It has no notification, and the screen must [release] it. */
class SurahPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
    downloads: DownloadRepository,
    recitations: RecitationRepository,
    quran: QuranRepository,
    preferences: SettingsPreferences,
) : RecitationPlayer(downloads, recitations, quran, preferences) {

    override val continuesAfterSurah = false

    override suspend fun open(): Player = recitationExoPlayer(context)

    fun release() {
        scope.cancel()
        player?.release()
        onClosed()
    }
}
