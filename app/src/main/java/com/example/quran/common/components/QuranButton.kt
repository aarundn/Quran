package com.example.quran.common.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.quran.core.ui.theme.LightColors
import com.example.quran.core.ui.theme.QuranSpacing

/** [OnBlueCard] is the light button of the blue cards. Like them, it looks the same in both themes. */
enum class QuranButtonType { Primary, Secondary, Tertiary, Text, OnBlueCard }
enum class QuranButtonSize(val height: Dp) { Large(48.dp), Medium(40.dp) }

@Composable
fun QuranButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: QuranButtonType = QuranButtonType.Primary,
    size: QuranButtonSize = QuranButtonSize.Large,
    @DrawableRes leadingIcon: Int? = null,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val container = when (type) {
        QuranButtonType.Primary -> colors.primary
        QuranButtonType.Secondary -> colors.secondaryContainer
        QuranButtonType.OnBlueCard -> LightColors.secondaryContainer
        QuranButtonType.Tertiary, QuranButtonType.Text -> Color.Transparent
    }
    val content = when (type) {
        QuranButtonType.Primary -> colors.onPrimary
        QuranButtonType.Secondary -> colors.onSecondaryContainer
        QuranButtonType.OnBlueCard -> LightColors.onSecondaryContainer
        QuranButtonType.Tertiary -> colors.onSurface
        QuranButtonType.Text -> colors.primary
    }
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.3f)
            .heightIn(min = size.height)
            .clip(MaterialTheme.shapes.large)
            .background(container)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = QuranSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) QuranIcon(leadingIcon, tint = content, size = 20.dp)
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = content, textAlign = TextAlign.Center)
    }
}
