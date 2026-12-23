package com.example.quran.common.components.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/** Outlined card surface; blue and tinted when it is selected or playing. */
@Composable
internal fun Modifier.cardSurface(highlighted: Boolean = false): Modifier = this
    .clip(MaterialTheme.shapes.large)
    .background(if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
    .border(1.dp, if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
