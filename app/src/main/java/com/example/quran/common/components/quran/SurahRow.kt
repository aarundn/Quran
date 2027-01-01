package com.example.quran.common.components.quran

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.glassRow
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing

@Composable
fun SurahRow(
    number: Int,
    name: String,
    details: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    first: Boolean = true,
    last: Boolean = true,
) {
    Column(modifier.fillMaxWidth().glassRow(first, last).clickable(onClick = onClick).padding(horizontal = QuranSpacing.lg)) {
        Row(
            modifier = Modifier.padding(vertical = QuranSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StarNumber(number)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs)) {
                Text(name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            QuranIcon(QuranIcons.Forward, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
        }
        if (!last) HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
    }
}
