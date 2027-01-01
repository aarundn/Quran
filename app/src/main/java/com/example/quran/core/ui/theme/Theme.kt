package com.example.quran.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.core.settings.NumberStyle
import com.example.quran.domain.model.Riwaya

object QuranTheme {
    val typography = QuranTypography()
}

/** The fine texture of the glass. */
val LocalGrain = staticCompositionLocalOf<Brush?> { null }
val LocalNumberStyle = staticCompositionLocalOf { NumberStyle.Arabic }
val LocalRiwaya = staticCompositionLocalOf { Riwaya.Hafs }
val LocalQuranFont = staticCompositionLocalOf { QuranFont.Hafs }

@Composable
fun QuranTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    numbers: NumberStyle = if (stringResource(R.string.language_code) == "ar") NumberStyle.Arabic else NumberStyle.Latin,
    riwaya: Riwaya = Riwaya.Hafs,
    quranFont: QuranFont = QuranFont.Hafs,
    content: @Composable () -> Unit
) {
    val texture = ImageBitmap.imageResource(R.drawable.glass_grain)
    val grain = remember(texture) { ShaderBrush(ImageShader(texture, TileMode.Repeated, TileMode.Repeated)) }
    CompositionLocalProvider(
        LocalGrain provides grain,
        LocalNumberStyle provides numbers,
        LocalRiwaya provides riwaya,
        LocalQuranFont provides quranFont,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            shapes = AppShapes,
            typography = AppTypography,
            content = content
        )
    }
}
