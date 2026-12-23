package com.example.quran.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing

@Composable
fun QuranSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearch: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        interactionSource = interactions,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        decorationBox = { field ->
            Row(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .background(colors.surface, MaterialTheme.shapes.small)
                    .border(1.dp, if (focused || value.isNotEmpty()) colors.primary else colors.outlineVariant, MaterialTheme.shapes.small)
                    .padding(start = QuranSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuranIcon(QuranIcons.Search, tint = colors.onSurfaceVariant, size = 20.dp)
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, maxLines = 1)
                    }
                    field()
                }
                if (value.isNotEmpty()) {
                    QuranIconButton(
                        icon = QuranIcons.Close,
                        contentDescription = stringResource(R.string.action_clear),
                        onClick = { onValueChange("") },
                        tint = colors.onSurfaceVariant,
                        size = 20.dp,
                    )
                }
            }
        },
    )
}
