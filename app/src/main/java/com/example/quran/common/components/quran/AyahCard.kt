package com.example.quran.common.components.quran

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.QuranIconButton
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.QuranTheme

/** One ayah with its actions. [playing] marks the ayah being recited. */
@Composable
fun AyahCard(
    number: Int,
    text: String,
    onPlayPause: () -> Unit,
    onBookmark: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    playing: Boolean = false,
    bookmarked: Boolean = false,
    textSize: AyahTextSize = AyahTextSize.Medium,
) {
    val colors = QuranTheme.colors
    Column(
        modifier = modifier.fillMaxWidth().cardSurface(playing).padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StarNumber(number, size = 40.dp)
            Text(
                text = if (playing) stringResource(R.string.ayah_playing) else "",
                style = QuranTheme.typography.small,
                color = colors.primary,
                modifier = Modifier.weight(1f).padding(horizontal = QuranSpacing.lg),
            )
            QuranIconButton(
                icon = if (playing) QuranIcons.Pause else QuranIcons.Play,
                contentDescription = stringResource(if (playing) R.string.action_pause else R.string.action_play),
                onClick = onPlayPause,
                tint = colors.primary,
            )
            QuranIconButton(
                icon = QuranIcons.Bookmark,
                contentDescription = stringResource(if (bookmarked) R.string.action_remove_bookmark else R.string.action_bookmark),
                onClick = onBookmark,
                tint = if (bookmarked) colors.primary else colors.muted,
            )
            QuranIconButton(QuranIcons.Share, stringResource(R.string.action_share), onShare, tint = colors.muted)
        }
        AyahText(text, textSize)
    }
}

/** A saved ayah. Tapping the card opens it; the icon removes it. */
@Composable
fun BookmarkCard(
    reference: String,
    text: String,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    textSize: AyahTextSize = AyahTextSize.Medium,
) {
    Column(
        modifier = modifier.fillMaxWidth().cardSurface().clickable(onClick = onClick).padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(reference, style = QuranTheme.typography.smallStrong, color = QuranTheme.colors.primary, modifier = Modifier.weight(1f))
            QuranIconButton(QuranIcons.Bookmark, stringResource(R.string.action_remove_bookmark), onRemove, tint = QuranTheme.colors.primary)
        }
        AyahText(text, textSize)
    }
}

/** Quran text always reads from the right, whatever the language of the phone. */
@Composable
fun AyahText(
    text: String,
    textSize: AyahTextSize,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Right,
) {
    Text(
        text = text,
        style = textSize.style,
        color = QuranTheme.colors.heading,
        textAlign = textAlign,
        modifier = modifier.fillMaxWidth(),
    )
}
