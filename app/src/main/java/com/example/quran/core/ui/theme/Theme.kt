package com.example.quran.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.core.settings.NumberStyle

object QuranTheme {
    val typography = QuranTypography()
}

val LocalNumberStyle = staticCompositionLocalOf { NumberStyle.Arabic }

@Composable
fun QuranTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    numbers: NumberStyle = if (stringResource(R.string.language_code) == "ar") NumberStyle.Arabic else NumberStyle.Latin,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalNumberStyle provides numbers) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            shapes = AppShapes,
            typography = AppTypography,
            content = content
        )
    }
}
