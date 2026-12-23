package com.example.quran.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.BlueCard

/** App logo: the letter qaf, white on a blue circle in both themes. */
@Composable
fun QuranLogo(size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).background(BlueCard, CircleShape), contentAlignment = Alignment.Center) {
        QuranIcon(QuranIcons.Logo, tint = Color.White, size = size * 0.877f)
    }
}
