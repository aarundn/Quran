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

// The license of Thmanyah allows using it in the app, but not sharing the files, so they are not in the repository.
// Put the four files in res/font to build.
private val ThmanyahDisplay = FontFamily(
    Font(R.font.thmanyah_serif_display_bold, FontWeight.Bold),
    Font(R.font.thmanyah_serif_display_black, FontWeight.Black),
)
private val ThmanyahText = FontFamily(
    Font(R.font.thmanyah_serif_text_regular, FontWeight.Normal),
    Font(R.font.thmanyah_serif_text_bold, FontWeight.Bold),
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

/** No letter spacing, because it pulls joined Arabic letters apart. */
private fun TextStyle.display(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Black) =
    copy(fontFamily = ThmanyahDisplay, fontWeight = weight, fontSize = size.sp, lineHeight = lineHeight.sp, letterSpacing = 0.sp)

private fun TextStyle.text(weight: FontWeight = FontWeight.Normal) =
    copy(fontFamily = ThmanyahText, fontWeight = weight, letterSpacing = 0.sp)

val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.display(57, 72),
        displayMedium = displayMedium.display(52, 68),
        displaySmall = displaySmall.display(40, 56),
        headlineLarge = headlineLarge.display(32, 48),
        headlineMedium = headlineMedium.display(28, 40),
        headlineSmall = headlineSmall.display(28, 40),
        titleLarge = titleLarge.display(22, 32),
        titleMedium = titleMedium.display(18, 28, FontWeight.Bold),
        titleSmall = titleSmall.text(FontWeight.Bold),
        bodyLarge = bodyLarge.text(),
        bodyMedium = bodyMedium.text(),
        bodySmall = bodySmall.text(),
        labelLarge = labelLarge.text(FontWeight.Bold),
        labelMedium = labelMedium.text(),
        labelSmall = labelSmall.text(),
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
    val surahName: TextStyle = AppTypography.headlineLarge,
)

enum class AyahTextSize(val style: TextStyle) {
    ExtraSmall(quranText(18, 40)),
    Small(quranText(21, 48)),
    Medium(quranText(24, 56)),
    Large(quranText(28, 64)),
    ExtraLarge(quranText(32, 72)),
}
