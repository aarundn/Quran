package com.example.quran.features.surah.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.domain.model.Surah
import java.text.Normalizer

/** "مكية • ٧ آيات" */
@Composable
fun surahDetails(surah: Surah): String {
    val count = surah.numberOfAyahs ?: 0
    val type = when (surah.revelationType) {
        "Meccan" -> stringResource(R.string.meccan)
        "Medinan" -> stringResource(R.string.medinan)
        else -> surah.revelationType.orEmpty()
    }
    val ayahs = pluralStringResource(R.plurals.ayah_count, count, localizedDigits(count))
    return if (type.isEmpty()) ayahs else stringResource(R.string.surah_details, type, ayahs)
}

/** Arabic name in Arabic, "Al-Faatiha" in other languages. */
@Composable
fun surahTitle(surah: Surah): String =
    if (stringResource(R.string.language_code) == "ar") simpleArabic(surah.name.orEmpty()) else surah.englishName.orEmpty()

/** "سُورَةُ ٱلْفَاتِحَةِ" becomes "سورة الفاتحة", which is easier to read in a list. */
internal fun simpleArabic(name: String): String =
    Normalizer.normalize(name, Normalizer.Form.NFC)
        .replace(marks, "")
        .replace('ٱ', 'ا')
        .replace(finalHamza, "أ")

// Vowels, superscript alef, Quranic marks and tatweel.
private val marks = Regex("[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
private val finalHamza = Regex("إ$")
