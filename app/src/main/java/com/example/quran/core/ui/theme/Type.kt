package com.example.quran.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.example.quran.R

val PlexArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_semi_bold, FontWeight.SemiBold),
)

/**
 * Large titles and names of surahs. The license does not allow sharing the font file, so Git ignores
 * it: a fresh copy of the project needs `res/font/thmanyah_serif_display_bold.otf` added by hand.
 */
val Thmanyah = FontFamily(Font(R.font.thmanyah_serif_display_bold, FontWeight.Bold))

/** The bismillah on the blue cards. */
val AmiriBold = FontFamily(Font(R.font.amiri_bold, FontWeight.Bold))

/** Quran text. Carries the Uthmani marks and draws them in color. */
val AmiriQuran = FontFamily(Font(R.font.amiri_regular))

/** Material's sizes in our fonts. No letter spacing, because it pulls joined Arabic letters apart. */
private fun TextStyle.ours(weight: FontWeight? = fontWeight) =
    copy(fontFamily = PlexArabic, fontWeight = weight, letterSpacing = 0.sp)

private fun TextStyle.title() =
    copy(fontFamily = Thmanyah, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)

/** Material 3 type scale. Headlines and large titles use the title font. Read it with `MaterialTheme.typography`. */
val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.ours(),
        displayMedium = displayMedium.ours(),
        displaySmall = displaySmall.ours(),
        headlineLarge = headlineLarge.title(),
        headlineMedium = headlineMedium.title(),
        headlineSmall = headlineSmall.title(),
        titleLarge = titleLarge.title(),
        titleMedium = titleMedium.ours(FontWeight.SemiBold),
        titleSmall = titleSmall.ours(FontWeight.SemiBold),
        bodyLarge = bodyLarge.ours(),
        bodyMedium = bodyMedium.ours(),
        bodySmall = bodySmall.ours(),
        labelLarge = labelLarge.ours(),
        labelMedium = labelMedium.ours(),
        labelSmall = labelSmall.ours(),
    )
}

internal fun quranText(size: Int, lineHeight: Int) = TextStyle(
    fontFamily = AmiriQuran,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    textDirection = TextDirection.Rtl,
)

private fun bold(font: FontFamily, size: Int, lineHeight: Int) = TextStyle(
    fontFamily = font,
    fontWeight = FontWeight.Bold,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

/** Quran text styles that Material 3 has no role for. Read them with `QuranTheme.typography`. */
@Immutable
data class QuranTypography(
    val surahName: TextStyle = bold(Thmanyah, 32, 48),
    val bismillah: TextStyle = bold(AmiriBold, 24, 40),
)

/** The five reading sizes of the text size slider, smallest first. */
enum class AyahTextSize(val style: TextStyle) {
    ExtraSmall(quranText(18, 40)),
    Small(quranText(21, 48)),
    Medium(quranText(24, 56)),
    Large(quranText(28, 64)),
    ExtraLarge(quranText(32, 72)),
}
