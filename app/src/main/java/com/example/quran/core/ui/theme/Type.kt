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
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

// The fonts our texts are written for. Their license allows sharing the files, but not changing them.
val KfgqpcHafs = FontFamily(Font(R.font.kfgqpc_hafs))
val KfgqpcWarsh = FontFamily(Font(R.font.kfgqpc_warsh))

/** The titles of the surahs as written in the Madinah Mushaf of the King Fahd Complex (QCF4_QBSML). It has no ordinary letters. */
val SurahTitlesFont = FontFamily(Font(R.font.kfgqpc_surah_titles))

/** Has all the Warsh marks with the usual dots. */
val ScheherazadeNew = FontFamily(Font(R.font.scheherazade_new))

enum class QuranFont(val family: FontFamily) {
    Hafs(KfgqpcHafs),
    WarshEastern(ScheherazadeNew),
    WarshMaghribi(KfgqpcWarsh),
}

/** Material's sizes in our fonts. No letter spacing, because it pulls joined Arabic letters apart. */
private fun TextStyle.ours(weight: FontWeight? = fontWeight) =
    copy(fontFamily = PlexArabic, fontWeight = weight, letterSpacing = 0.sp)

val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.ours(),
        displayMedium = displayMedium.ours(),
        displaySmall = displaySmall.ours(),
        headlineLarge = headlineLarge.ours(FontWeight.Bold),
        headlineMedium = headlineMedium.ours(FontWeight.Bold),
        headlineSmall = headlineSmall.ours(FontWeight.Bold),
        titleLarge = titleLarge.ours(FontWeight.Bold),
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
    fontFamily = KfgqpcHafs,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    textDirection = TextDirection.Rtl,
)

@Immutable
data class QuranTypography(
    val surahName: TextStyle = TextStyle(
        fontFamily = PlexArabic,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 48.sp,
    ),
)

enum class AyahTextSize(val style: TextStyle) {
    ExtraSmall(quranText(18, 40)),
    Small(quranText(21, 48)),
    Medium(quranText(24, 56)),
    Large(quranText(28, 64)),
    ExtraLarge(quranText(32, 72)),
}
