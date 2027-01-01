package com.example.quran.common.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign

/** A large title whose letters may be stretched with kashida. TalkBack reads it without them. */
@Composable
fun StretchedTitle(text: String, style: TextStyle, modifier: Modifier = Modifier, textAlign: TextAlign = TextAlign.Start) {
    Text(
        text = text,
        style = style,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = textAlign,
        modifier = modifier.clearAndSetSemantics {
            contentDescription = text.replace("ـ", "").replace('\n', ' ')
            heading()
        },
    )
}
