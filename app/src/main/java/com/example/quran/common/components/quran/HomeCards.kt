package com.example.quran.common.components.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quran.R
import com.example.quran.common.components.QuranButton
import com.example.quran.common.components.QuranButtonSize
import com.example.quran.common.components.QuranButtonType
import com.example.quran.common.components.QuranIcon
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranShapes
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.QuranTheme

/** Blue card on the home screen that continues from the last ayah read. */
@Composable
fun LastReadCard(surahName: String, ayah: String, onContinue: () -> Unit, modifier: Modifier = Modifier) {
    val white = QuranTheme.colors.onPrimary
    Box(modifier.fillMaxWidth().clip(QuranShapes.lg).background(QuranTheme.colors.primary)) {
        QuranIcon(
            QuranIcons.StarFrame,
            tint = white.copy(alpha = 0.15f),
            size = 170.dp,
            modifier = Modifier.align(Alignment.CenterEnd).offset(x = 36.dp, y = 28.dp),
        )
        Column(Modifier.padding(QuranSpacing.lg), verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
                QuranIcon(QuranIcons.Book, tint = white, size = 20.dp)
                Text(stringResource(R.string.last_read), style = QuranTheme.typography.small, color = white)
            }
            Text(surahName, style = QuranTheme.typography.h5, color = white)
            Text(ayah, style = QuranTheme.typography.small, color = white)
            QuranButton(
                stringResource(R.string.continue_reading),
                onContinue,
                type = QuranButtonType.Secondary,
                size = QuranButtonSize.Medium,
            )
        }
    }
}

/** Opens the full Mushaf from the home screen. */
@Composable
fun MushafEntryCard(title: String, details: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(QuranShapes.lg)
            .background(QuranTheme.colors.primaryContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = QuranSpacing.lg, vertical = QuranSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuranIcon(QuranIcons.Mushaf, tint = QuranTheme.colors.primary)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs)) {
            Text(title, style = QuranTheme.typography.mediumStrong, color = QuranTheme.colors.heading)
            Text(details, style = QuranTheme.typography.small, color = QuranTheme.colors.muted)
        }
        QuranIcon(QuranIcons.Forward, tint = QuranTheme.colors.muted, size = 20.dp)
    }
}

/** Blue header of a surah page. Pass null for [bismillah] where it is not read, as in At-Tawbah. */
@Composable
fun SurahBanner(
    surahName: String,
    details: String,
    bismillah: String?,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val white = QuranTheme.colors.onPrimary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(QuranShapes.lg)
            .background(QuranTheme.colors.primary)
            .padding(horizontal = QuranSpacing.lg, vertical = QuranSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(surahName, style = QuranTheme.typography.surahName, color = white, textAlign = TextAlign.Center)
        Text(details, style = QuranTheme.typography.small, color = white)
        if (bismillah != null) {
            // The Quran font has fixed colors for its marks, which would be hard to read on blue.
            Text(bismillah, style = QuranTheme.typography.surahName.copy(fontSize = 24.sp, lineHeight = 40.sp), color = white, textAlign = TextAlign.Center)
        }
        QuranButton(
            stringResource(R.string.play_surah),
            onPlay,
            type = QuranButtonType.Secondary,
            size = QuranButtonSize.Medium,
            leadingIcon = QuranIcons.Play,
        )
    }
}
