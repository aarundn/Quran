package com.example.quran.features.surah.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.domain.model.SurahInfo
import java.text.Normalizer

/** "مكية • ٧ آيات" */
@Composable
fun surahDetails(surah: SurahInfo): String = stringResource(
    R.string.surah_details,
    stringResource(if (surah.medinan) R.string.medinan else R.string.meccan),
    pluralStringResource(R.plurals.ayah_count, surah.ayahCount, localizedDigits(surah.ayahCount)),
)

/** "سورة الفاتحة" in Arabic, "Al-Fātiḥah" in other languages. */
@Composable
fun surahTitle(name: String, englishName: String): String =
    if (stringResource(R.string.language_code) == "ar") stringResource(R.string.surah_name, simpleArabic(name)) else englishName

/** "الفَاتِحة" becomes "الفاتحة", which is easier to read in a list. */
internal fun simpleArabic(name: String): String =
    Normalizer.normalize(name, Normalizer.Form.NFC)
        .replace(marks, "")
        .replace('ٱ', 'ا')
        .replace(finalHamza, "أ")

// Vowels, superscript alef, Quranic marks and tatweel.
private val marks = Regex("[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
private val finalHamza = Regex("إ$")
