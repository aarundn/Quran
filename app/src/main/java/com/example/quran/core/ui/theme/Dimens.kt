package com.example.quran.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Spacing scale of the design system. Material 3 has none. */
object QuranSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 40.dp
    val huge = 48.dp
}

/** Material's corners of 4, 8, 12 and 16. Only the largest differs: 20 instead of 28, for sheets and covers. */
val AppShapes = Shapes(extraLarge = RoundedCornerShape(20.dp))
