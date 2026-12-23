package com.example.quran.common.components.quran

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.QuranIconButton
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.LocalQuranFont
import com.example.quran.core.ui.theme.LocalRiwaya
import com.example.quran.core.ui.theme.QuranFont
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.Riwaya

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
    repeating: Boolean = false,
    onRepeat: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth().cardSurface(playing).padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StarNumber(number, size = 40.dp)
            Text(
                text = if (playing) stringResource(R.string.ayah_playing) else "",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.primary,
                modifier = Modifier.weight(1f).padding(horizontal = QuranSpacing.sm),
            )
            QuranIconButton(
                icon = if (playing) QuranIcons.Pause else QuranIcons.Play,
                contentDescription = stringResource(if (playing) R.string.action_pause else R.string.action_play),
                onClick = onPlayPause,
                tint = colors.primary,
            )
            QuranIconButton(
                icon = QuranIcons.Repeat,
                contentDescription = stringResource(if (repeating) R.string.stop_repeating else R.string.repeat_ayah),
                onClick = onRepeat,
                tint = if (repeating) colors.primary else colors.onSurfaceVariant,
            )
            QuranIconButton(
                icon = if (bookmarked) QuranIcons.BookmarkFilled else QuranIcons.Bookmark,
                contentDescription = stringResource(if (bookmarked) R.string.action_remove_bookmark else R.string.action_bookmark),
                onClick = onBookmark,
                tint = if (bookmarked) colors.primary else colors.onSurfaceVariant,
            )
            QuranIconButton(QuranIcons.Share, stringResource(R.string.action_share), onShare, tint = colors.onSurfaceVariant)
        }
        AyahText(text, textSize)
    }
}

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
            Text(reference, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            QuranIconButton(QuranIcons.BookmarkFilled, stringResource(R.string.action_remove_bookmark), onRemove, tint = MaterialTheme.colorScheme.primary)
        }
        AyahText(text, textSize)
    }
}

@Composable
fun AyahText(
    text: String,
    textSize: AyahTextSize,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Right,
    font: QuranFont = LocalQuranFont.current,
    highlighted: IntRange? = null,
) {
    val highlight = MaterialTheme.colorScheme.primary
    Text(
        // The text for the font keeps every letter at its place.
        text = buildAnnotatedString {
            append(text.forQuranFont(font))
            if (highlighted != null) addStyle(SpanStyle(color = highlight), highlighted.first, highlighted.last + 1)
        },
        style = textSize.style.copy(fontFamily = font.family),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = textAlign,
        modifier = modifier.fillMaxWidth(),
    )
}

// The King Fahd texts write some marks with codes that only its own fonts draw as intended.
fun String.forQuranFont(font: QuranFont): String = when (font) {
    QuranFont.Hafs -> withStandardTanween()
    QuranFont.WarshEastern -> withStandardTanween()
        .replace('\u06EA', '\u065C') // dot below
        .replace('\u06DF', '\u0888') // dot in the middle
        .replace('\u06D2', '\u064A') // the Maghribi shape of a final ya
    QuranFont.WarshMaghribi -> this
}

private fun String.withStandardTanween() =
    replace('\u0657', '\u08F0').replace('\u065E', '\u08F1').replace('\u0656', '\u08F2')

@Composable
fun basmala(): String = stringResource(
    when (LocalRiwaya.current) {
        Riwaya.Hafs -> R.string.basmala
        Riwaya.Warsh -> R.string.basmala_warsh
    }
)
