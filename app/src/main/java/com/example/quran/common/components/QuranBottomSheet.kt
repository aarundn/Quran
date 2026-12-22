package com.example.quran.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quran.core.ui.theme.QuranShapes
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.QuranTheme

/** Bottom sheet with the design's handle, corners and spacing. Swipe or tap outside to close it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = QuranShapes.sheet,
        containerColor = QuranTheme.colors.background,
        scrimColor = QuranTheme.colors.scrim,
        dragHandle = {
            Box(
                Modifier
                    .padding(vertical = QuranSpacing.md)
                    .size(40.dp, 4.dp)
                    .background(QuranTheme.colors.line, QuranShapes.full)
            )
        },
    ) {
        SheetContent(content = content)
    }
}

/** Padding and spacing inside a sheet. */
@Composable
fun SheetContent(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = QuranSpacing.lg, end = QuranSpacing.lg, bottom = QuranSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}
