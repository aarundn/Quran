package com.example.quran.common.components.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.QuranButton
import com.example.quran.common.components.QuranButtonSize
import com.example.quran.common.components.QuranButtonType
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.QuranProgressBar
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.BlueCard
import com.example.quran.core.ui.theme.OnBlueCard
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.QuranTheme
import com.example.quran.domain.model.DownloadState

@Composable
fun LastReadCard(
    surahNumber: Int,
    surahName: String,
    position: String,
    progress: Float,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.blueCard().numberRipple().padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs)) {
                Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    QuranIcon(QuranIcons.Book, tint = OnBlueCard, size = 20.dp)
                    Text(stringResource(R.string.last_read), style = MaterialTheme.typography.bodyMedium, color = OnBlueCard)
                }
                Text(surahName, style = MaterialTheme.typography.headlineSmall, color = OnBlueCard)
            }
            SurahNumberStar(surahNumber)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.lg), verticalAlignment = Alignment.CenterVertically) {
            QuranButton(
                stringResource(R.string.continue_reading),
                onContinue,
                Modifier.weight(1f),
                type = QuranButtonType.OnBlueCard,
                size = QuranButtonSize.Medium,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
                Text(position, style = MaterialTheme.typography.bodyMedium, color = OnBlueCard)
                QuranProgressBar({ progress }, height = 4.dp, color = OnBlueCard, trackColor = OnBlueCard.copy(alpha = 0.35f))
            }
        }
    }
}

@Composable
fun MushafEntryCard(title: String, details: String, action: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(onClick = onClick)
    ) {
        OpenMushafArt(Modifier.align(Alignment.BottomEnd).padding(end = QuranSpacing.lg))
        Column(
            Modifier.padding(start = QuranSpacing.lg, top = QuranSpacing.lg, end = 172.dp, bottom = QuranSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                Modifier.padding(top = QuranSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(QuranSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    action,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f, fill = false),
                )
                QuranIcon(QuranIcons.Forward, tint = MaterialTheme.colorScheme.primary, size = 16.dp)
            }
        }
    }
}

@Composable
fun SurahBanner(
    surahNumber: Int,
    surahName: String,
    details: String,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    playing: Boolean = false,
    download: DownloadState = DownloadState.NotDownloaded,
    onDownload: () -> Unit = {},
) {
    Column(
        modifier = modifier.blueCard().numberRipple().padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs)) {
                Text(surahName, style = QuranTheme.typography.surahName, color = OnBlueCard, modifier = Modifier.semantics { heading() })
                Text(details, style = MaterialTheme.typography.bodyMedium, color = OnBlueCard)
            }
            SurahNumberStar(surahNumber)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            QuranButton(
                stringResource(if (playing) R.string.action_pause else R.string.play_surah),
                onPlay,
                Modifier.weight(1f),
                type = QuranButtonType.OnBlueCard,
                size = QuranButtonSize.Medium,
                leadingIcon = if (playing) QuranIcons.Pause else QuranIcons.Play,
            )
            DownloadButton(download, onDownload)
        }
    }
}

@Composable
private fun DownloadButton(state: DownloadState, onClick: () -> Unit) = QuranButton(
    text = when (state) {
        DownloadState.NotDownloaded -> stringResource(R.string.action_download)
        is DownloadState.Downloading -> state.percent?.let { stringResource(R.string.percent, localizedDigits(it)) }
            ?: stringResource(R.string.download_waiting)
        DownloadState.Downloaded -> stringResource(R.string.downloaded)
        DownloadState.Failed -> stringResource(R.string.action_retry)
    },
    onClick = onClick,
    type = QuranButtonType.OnBlueCard,
    size = QuranButtonSize.Medium,
    leadingIcon = when (state) {
        is DownloadState.Downloading -> QuranIcons.Close
        DownloadState.Downloaded -> QuranIcons.Check
        else -> QuranIcons.Download
    },
)

/**
 * Stands above the first ayah, as in a printed Mushaf. Leave it out for At-Tawbah, and for
 * Al-Fatihah in Hafs, where it is the first ayah.
 */
@Composable
fun Basmala(modifier: Modifier = Modifier) {
    AyahText(basmala(), AyahTextSize.Medium, modifier, TextAlign.Center)
}

@Composable
private fun Modifier.blueCard(): Modifier = fillMaxWidth().clip(MaterialTheme.shapes.large).background(BlueCard)
