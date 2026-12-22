package com.example.quran.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Color tokens of the design system. Read them with `QuranTheme.colors`. */
@Immutable
data class QuranColors(
    /** Screen, card and sheet background. */
    val background: Color,
    val primary: Color,
    /** Tint behind selected cards and highlighted areas. */
    val primaryContainer: Color,
    val onPrimary: Color,
    /** Secondary buttons, chips and placeholders. */
    val secondary: Color,
    val heading: Color,
    val body: Color,
    val muted: Color,
    val line: Color,
    val scrim: Color,
)

val LightQuranColors = QuranColors(
    background = Color(0xFFFEFEFE),
    primary = Color(0xFF3B86FE),
    primaryContainer = Color(0x0D3B86FE),
    onPrimary = Color(0xFFF9FAFB),
    secondary = Color(0xFFF3F4F6),
    heading = Color(0xFF1F2937),
    body = Color(0xFF374151),
    muted = Color(0xFF6B7280),
    line = Color(0xFFE5E7EB),
    scrim = Color(0x8012131A),
)

val DarkQuranColors = QuranColors(
    background = Color(0xFF010101),
    primary = Color(0xFF629EFE),
    primaryContainer = Color(0x1A3B86FE),
    onPrimary = Color(0xFF111827),
    secondary = Color(0xFF111827),
    heading = Color(0xFFF3F4F6),
    body = Color(0xFFD1D5DB),
    muted = Color(0xFF6B7280),
    line = Color(0xFF4B5563),
    // The design's inverse color turns white in dark mode, which would lighten the screen behind a sheet.
    scrim = Color(0xB3010101),
)
