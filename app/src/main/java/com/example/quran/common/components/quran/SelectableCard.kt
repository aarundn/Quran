package com.example.quran.common.components.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.quran.core.ui.theme.QuranShapes
import com.example.quran.core.ui.theme.QuranTheme

/** Outlined card surface; blue and tinted when it is selected or playing. */
@Composable
internal fun Modifier.cardSurface(highlighted: Boolean = false): Modifier = this
    .clip(QuranShapes.lg)
    .background(if (highlighted) QuranTheme.colors.primaryContainer else QuranTheme.colors.background)
    .border(1.dp, if (highlighted) QuranTheme.colors.primary else QuranTheme.colors.line, QuranShapes.lg)
