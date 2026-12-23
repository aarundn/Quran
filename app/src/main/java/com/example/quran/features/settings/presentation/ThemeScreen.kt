package com.example.quran.features.settings.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.common.components.SectionHeader
import com.example.quran.common.components.quran.ThemeCard
import com.example.quran.core.settings.AppTheme
import com.example.quran.core.ui.theme.QuranSpacing

@get:StringRes
val AppTheme.label: Int
    get() = when (this) {
        AppTheme.Light -> R.string.theme_light
        AppTheme.Dark -> R.string.theme_dark
        AppTheme.System -> R.string.theme_system
    }

@Composable
fun ThemeScreen(theme: AppTheme, onThemeChange: (AppTheme) -> Unit, onBack: () -> Unit) {
    SettingsPage(stringResource(R.string.theme), onBack) {
        SectionHeader(stringResource(R.string.choose_theme))
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md)) {
            AppTheme.entries.forEach {
                ThemeCard(it, stringResource(it.label), it == theme, { onThemeChange(it) }, Modifier.weight(1f))
            }
        }
        Text(
            stringResource(R.string.theme_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
