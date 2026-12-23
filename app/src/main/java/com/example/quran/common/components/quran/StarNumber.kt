package com.example.quran.common.components.quran

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.QuranIcon
import com.example.quran.core.ui.icons.QuranIcons

/** Eight-pointed star around a surah, ayah or juz number. */
@Composable
fun StarNumber(number: Int, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        QuranIcon(QuranIcons.StarFrame, tint = MaterialTheme.colorScheme.primary, size = size)
        Text(localizedDigits(number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** ٥٦٢ when the app is in Arabic, 562 otherwise. */
@Composable
fun localizedDigits(number: Int): String = localizedDigits(number.toString())

@Composable
fun localizedDigits(text: String): String =
    if (stringResource(R.string.language_code) == "ar") text.toArabicDigits() else text

/** 562 becomes ٥٦٢. */
fun Int.toArabicDigits(): String = toString().toArabicDigits()

fun String.toArabicDigits(): String = map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")
