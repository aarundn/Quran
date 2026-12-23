package com.example.quran.features

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.quran.core.player.PlayerState
import com.example.quran.core.ui.theme.QuranTheme
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.AyahRef
import com.example.quran.features.player.presentation.PlayerContent
import com.example.quran.features.player.presentation.RecitedAyah

@Preview(name = "Player", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun PlayerPreview() = QuranTheme {
    PlayerContent(
        state = PlayerState(123, 112, "سورة الإخلاص", "مشاري راشد العفاسي", playing = true),
        ayah = RecitedAyah(AyahRef(112, 2), Ayah(2, "ٱللَّهُ ٱلصَّمَدُ", juz = 30, page = 604), 4),
        position = 6_000,
        duration = 15_000,
        repeating = false,
        timerOn = false,
        onBack = {}, onChangeReciter = {}, onSeek = {}, onPlayPause = {}, onPrevious = {}, onNext = {},
        onSpeed = {}, onRepeat = {}, onTimer = {}, onBookmark = {},
    )
}
