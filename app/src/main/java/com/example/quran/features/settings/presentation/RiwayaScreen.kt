package com.example.quran.features.settings.presentation

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.common.components.quran.RiwayaCard
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.domain.model.Riwaya

@get:StringRes
val Riwaya.label: Int
    get() = when (this) {
        Riwaya.Hafs -> R.string.riwaya_hafs
        Riwaya.Warsh -> R.string.riwaya_warsh
    }

@get:StringRes
private val Riwaya.sample: Int
    get() = when (this) {
        Riwaya.Hafs -> R.string.riwaya_hafs_sample
        Riwaya.Warsh -> R.string.riwaya_warsh_sample
    }

@Composable
fun RiwayaScreen(riwaya: Riwaya, onRiwayaChange: (Riwaya) -> Unit, onBack: () -> Unit) {
    SettingsPage(stringResource(R.string.choose_riwaya), onBack) {
        Text(
            stringResource(R.string.riwaya_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Riwaya.entries.forEach {
            RiwayaCard(
                riwaya = it,
                name = stringResource(it.label),
                sample = stringResource(it.sample),
                details = pluralStringResource(R.plurals.ayah_count, it.ayahCount, localizedDigits(it.ayahCount)),
                selected = it == riwaya,
                onSelect = { onRiwayaChange(it) },
            )
        }
    }
}
