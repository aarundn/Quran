package com.example.quran.common.components.quran

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quran.common.components.QuranIcon
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.QuranTheme

/** One surah or juz in a list. [details] is the line under the name, such as "مكية • ٣٠ آية". */
@Composable
fun SurahRow(
    number: Int,
    name: String,
    details: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(vertical = QuranSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StarNumber(number)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs)) {
                Text(name, style = QuranTheme.typography.mediumStrong, color = QuranTheme.colors.heading)
                Text(details, style = QuranTheme.typography.small, color = QuranTheme.colors.muted)
            }
            QuranIcon(QuranIcons.Forward, tint = QuranTheme.colors.muted, size = 20.dp)
        }
        HorizontalDivider(thickness = 1.dp, color = QuranTheme.colors.line)
    }
}
