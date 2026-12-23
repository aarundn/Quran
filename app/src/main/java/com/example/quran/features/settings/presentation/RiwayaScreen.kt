package com.example.quran.features.settings.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.common.components.SectionHeader
import com.example.quran.common.components.quran.RiwayaCard
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.settings.WarshLetters
import com.example.quran.core.ui.theme.QuranFont
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.Riwaya

@get:StringRes
val Riwaya.label: Int
    get() = when (this) {
        Riwaya.Hafs -> R.string.riwaya_hafs
        Riwaya.Warsh -> R.string.riwaya_warsh
    }

@Composable
fun RiwayaScreen(
    settings: AppSettings,
    onRiwayaChange: (Riwaya) -> Unit,
    onLettersChange: (WarshLetters) -> Unit,
    onBack: () -> Unit,
) {
    SettingsPage(stringResource(R.string.choose_riwaya), onBack) {
        Text(
            stringResource(R.string.riwaya_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Riwaya.entries.forEach { riwaya ->
            val isWarsh = riwaya == Riwaya.Warsh
            val ayahs = pluralStringResource(R.plurals.ayah_count, riwaya.ayahCount, localizedDigits(riwaya.ayahCount))
            RiwayaCard(
                font = if (isWarsh) settings.warshLetters.font else QuranFont.Hafs,
                name = stringResource(riwaya.label),
                sample = stringResource(if (isWarsh) R.string.riwaya_warsh_sample else R.string.riwaya_hafs_sample),
                details = if (isWarsh) stringResource(R.string.surah_details, stringResource(R.string.route_azraq), ayahs) else ayahs,
                selected = riwaya == settings.riwaya,
                onSelect = { onRiwayaChange(riwaya) },
            )
        }
        if (settings.riwaya == Riwaya.Warsh) {
            SectionHeader(stringResource(R.string.warsh_letters), Modifier.padding(top = QuranSpacing.sm))
            WarshLetters.entries.forEach { letters ->
                val isEastern = letters == WarshLetters.Eastern
                RiwayaCard(
                    font = letters.font,
                    name = stringResource(if (isEastern) R.string.letters_eastern else R.string.letters_maghribi),
                    sample = stringResource(R.string.warsh_letters_sample),
                    details = stringResource(if (isEastern) R.string.letters_eastern_details else R.string.letters_maghribi_details),
                    selected = letters == settings.warshLetters,
                    onSelect = { onLettersChange(letters) },
                )
            }
        }
    }
}
