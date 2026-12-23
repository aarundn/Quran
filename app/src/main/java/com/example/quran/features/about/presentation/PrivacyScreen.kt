package com.example.quran.features.about.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.common.components.SectionHeader
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.features.settings.presentation.SettingsPage

// Keep it true: change the text when the app stores or sends something new.
private val sections = listOf(
    R.string.privacy_no_account_title to R.string.privacy_no_account,
    R.string.privacy_phone_title to R.string.privacy_phone,
    R.string.privacy_internet_title to R.string.privacy_internet,
)

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    SettingsPage(stringResource(R.string.privacy), onBack) {
        sections.forEach { (title, text) ->
            Column(verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
                SectionHeader(stringResource(title))
                Text(stringResource(text), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
