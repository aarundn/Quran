package com.example.quran.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.core.settings.NumberStyle
import com.example.quran.domain.model.Riwaya

object QuranTheme {
    val typography = QuranTypography()
}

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
    CompositionLocalProvider(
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
