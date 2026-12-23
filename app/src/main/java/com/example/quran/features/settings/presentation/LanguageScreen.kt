package com.example.quran.features.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.common.components.SectionHeader
import com.example.quran.common.components.quran.NumberStyleCard
import com.example.quran.common.components.quran.OptionRow
import com.example.quran.common.components.quran.SurahRow
import com.example.quran.core.settings.AppLanguage
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.settings.NumberStyle
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.SurahInfo
import com.example.quran.features.surah.presentation.components.surahDetails
import com.example.quran.features.surah.presentation.components.surahTitle

private val sampleSurah = SurahInfo(67, "المُلك", "Al-Mulk", 30, medinan = false)

@Composable
fun LanguageScreen(
    settings: AppSettings,
    onLanguageChange: (AppLanguage) -> Unit,
    onNumbersChange: (NumberStyle) -> Unit,
    onBack: () -> Unit,
) {
    SettingsPage(stringResource(R.string.language_and_numbers), onBack) {
        SectionHeader(stringResource(R.string.app_language))
        Column(verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            AppLanguage.entries.forEach { OptionRow(it.label, it == settings.language, { onLanguageChange(it) }) }
        }
        SectionHeader(stringResource(R.string.number_style), Modifier.padding(top = QuranSpacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md)) {
            NumberStyle.entries.forEach {
                val label = if (it == NumberStyle.Arabic) R.string.arabic_digits else R.string.latin_digits
                NumberStyleCard(it.sample, stringResource(label), it == settings.numbers, { onNumbersChange(it) }, Modifier.weight(1f))
            }
        }
        Text(
            stringResource(R.string.number_style_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SectionHeader(stringResource(R.string.preview), Modifier.padding(top = QuranSpacing.sm))
        SurahRow(sampleSurah.number, surahTitle(sampleSurah.name, sampleSurah.englishName), surahDetails(sampleSurah), onClick = {})
    }
}
