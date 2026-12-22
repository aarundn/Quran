package com.example.quran.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.quran.R

// Styles of the older screens. They go away once those screens use QuranTheme.typography.

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semi_bold ,FontWeight.SemiBold)

)
val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)
val Typography = Typography(
    // Headlines
    headlineLarge = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 28.sp // 120% of font size
    ),
    headlineMedium = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 21.6.sp
    ),
    // Body
    bodyLarge = TextStyle(
        fontFamily = Amiri,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 2.5.em // 140%
    ),
    bodyMedium = TextStyle(
        fontFamily = Amiri,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 20.8.sp
    ),
    bodySmall = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 18.2.sp
    ),
    // Buttons
    labelLarge = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 24.sp
    ),
    labelMedium = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 16.sp
    ),
    // Fields
    // Placeholder
    displaySmall = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    // Title & Description
    displayMedium = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        )
)

// ---------- design system ----------

val PlexArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_semi_bold, FontWeight.SemiBold),
)

/** Quran text. Carries the Uthmani marks and draws them in color. */
val AmiriQuran = FontFamily(Font(R.font.amiri_regular))

private fun ui(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = PlexArabic,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

internal fun quranText(size: Int, lineHeight: Int) = TextStyle(
    fontFamily = AmiriQuran,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    textDirection = TextDirection.Rtl,
)

/** Text styles of the design system. Read them with `QuranTheme.typography`. */
@Immutable
data class QuranTypography(
    val h4: TextStyle = ui(32, 40, FontWeight.SemiBold),
    val h5: TextStyle = ui(24, 32, FontWeight.SemiBold),
    val largeStrong: TextStyle = ui(20, 28, FontWeight.SemiBold),
    val mediumStrong: TextStyle = ui(16, 24, FontWeight.SemiBold),
    val medium: TextStyle = ui(16, 24),
    val smallStrong: TextStyle = ui(14, 20, FontWeight.SemiBold),
    val small: TextStyle = ui(14, 20),
    val xSmall: TextStyle = ui(12, 16),
    val surahName: TextStyle = TextStyle(
        fontFamily = Amiri,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 48.sp,
    ),
)

/** The five reading sizes of the text size slider, smallest first. */
enum class AyahTextSize(val style: TextStyle) {
    ExtraSmall(quranText(18, 40)),
    Small(quranText(21, 48)),
    Medium(quranText(24, 56)),
    Large(quranText(28, 64)),
    ExtraLarge(quranText(32, 72)),
}
