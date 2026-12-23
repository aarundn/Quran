package com.example.quran.common.components.quran

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.quran.common.components.QuranIcon
import com.example.quran.core.settings.NumberStyle
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.LocalNumberStyle

@Composable
fun StarNumber(number: Int, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        QuranIcon(QuranIcons.StarFrame, tint = MaterialTheme.colorScheme.primary, size = size)
        Text(localizedDigits(number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun localizedDigits(number: Int): String = localizedDigits(number.toString())

@Composable
fun localizedDigits(text: String): String = when (LocalNumberStyle.current) {
    NumberStyle.Arabic -> text.toArabicDigits()
    NumberStyle.Latin -> text.toLatinDigits()
}

fun Int.toArabicDigits(): String = toString().toArabicDigits()

fun String.toArabicDigits(): String = map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

fun String.toLatinDigits(): String = map { if (it in '٠'..'٩') '0' + (it - '٠') else it }.joinToString("")
