package com.example.quran.features.about.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.example.quran.R
import com.example.quran.common.components.SectionHeader
import com.example.quran.common.components.openLink
import com.example.quran.common.components.quran.cardSurface
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.features.settings.presentation.SettingsPage

private enum class SourceGroup(@StringRes val title: Int) {
    Text(R.string.sources_text),
    Audio(R.string.sources_audio),
}

private enum class Source(
    val group: SourceGroup,
    val title: String,
    val license: String,
    val url: String,
    @StringRes val details: Int,
) {
    QuranText(SourceGroup.Text, "quran-data-kfgqpc", "", "https://github.com/thetruetruth/quran-data-kfgqpc", R.string.source_quran_text),
    HafsLines(SourceGroup.Text, "quran_library", "MIT License", "https://github.com/alheekmahlib/quran_library", R.string.source_hafs_lines),
    MushafShapes(SourceGroup.Text, "DigitalKhatt", "SIL Open Font License 1.1", "https://github.com/DigitalKhatt/madinafont", R.string.source_mushaf_shapes),
    WarshLines(SourceGroup.Text, "quran-ws/quran-text", "CC BY 4.0", "https://github.com/quran-ws/quran-text", R.string.source_warsh_lines),
    Mp3Quran(SourceGroup.Audio, "mp3quran.net", "", "https://mp3quran.net", R.string.source_mp3quran),
}

@Composable
fun SourcesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    SettingsPage(stringResource(R.string.sources), onBack) {
        Source.entries.groupBy { it.group }.forEach { (group, sources) ->
            SectionHeader(stringResource(group.title))
            Column(Modifier.cardSurface()) {
                sources.forEach { source -> SourceRow(source, onClick = { context.openLink(source.url) }) }
            }
        }
    }
}

@Composable
private fun SourceRow(source: Source, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = QuranSpacing.lg, vertical = QuranSpacing.md),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs),
    ) {
        Text(source.title, style = type.titleSmall, color = colors.onSurface)
        Text(stringResource(source.details), style = type.bodyMedium, color = colors.onSurfaceVariant)
        if (source.license.isNotEmpty()) Text(source.license, style = type.bodySmall, color = colors.onSurfaceVariant)
    }
}
