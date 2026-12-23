package com.example.quran.features.welcome.presentation.getstarted

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.QuranButton
import com.example.quran.common.components.QuranIcon
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing

@Composable
fun GetStartedScreen(
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .safeDrawingPadding(),
    ) {
        // Scrolls only when the text does not fit, on small screens or with very large text.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(QuranSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(QuranSpacing.xl, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.Center) {
                QuranIcon(QuranIcons.StarFrame, tint = MaterialTheme.colorScheme.primary, size = 240.dp)
                QuranIcon(QuranIcons.Book, tint = MaterialTheme.colorScheme.primary, size = 80.dp)
            }
            Text(
                text = stringResource(R.string.holy_quran),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.welcome_message),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        QuranButton(
            text = stringResource(R.string.start_reading),
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = QuranSpacing.lg, top = QuranSpacing.lg, end = QuranSpacing.lg, bottom = QuranSpacing.xl),
        )
    }
}
