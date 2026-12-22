package com.example.quran.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalQuranColors = staticCompositionLocalOf { LightQuranColors }
private val LocalQuranTypography = staticCompositionLocalOf { QuranTypography() }

/** Access to the design tokens, for example `QuranTheme.colors.primary`. */
object QuranTheme {
    val colors: QuranColors
        @Composable @ReadOnlyComposable get() = LocalQuranColors.current
    val typography: QuranTypography
        @Composable @ReadOnlyComposable get() = LocalQuranTypography.current
}

@Composable
fun QuranTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkQuranColors else LightQuranColors
    CompositionLocalProvider(LocalQuranColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toMaterial(darkTheme),
            typography = Typography,
            content = content
        )
    }
}

/** Keeps Material components, and screens not yet moved to the new components, on the same palette. */
private fun QuranColors.toMaterial(dark: Boolean) =
    (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        secondary = muted,
        onSecondary = background,
        secondaryContainer = secondary,
        onSecondaryContainer = heading,
        tertiary = muted,
        onTertiary = background,
        background = background,
        onBackground = heading,
        surface = background,
        onSurface = heading,
        surfaceVariant = secondary,
        onSurfaceVariant = muted,
        surfaceContainer = secondary,
        surfaceContainerLow = background,
        outline = line,
        outlineVariant = line,
    )
