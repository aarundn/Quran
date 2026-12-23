package com.example.quran.common.components.mushaf

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign

/** Draws [words] with [shapes], in the size and line height of [style]. The words at [highlighted] get the primary color. */
@Composable
fun ShapedText(
    words: List<WordShape>,
    shapes: MushafShapes,
    description: String,
    style: TextStyle,
    textAlign: TextAlign,
    modifier: Modifier = Modifier,
    highlighted: Set<Int> = emptySet(),
) {
    val color = MaterialTheme.colorScheme.onSurface
    val highlight = MaterialTheme.colorScheme.primary
    BoxWithConstraints(modifier.fillMaxWidth().semantics { contentDescription = description }) {
        val (fontSize, lineHeight) = with(LocalDensity.current) { style.fontSize.toDp() to style.lineHeight.toDp() }
        val width = maxWidth / fontSize * MushafShapes.TEXT_SIZE
        val lines = remember(words, width, textAlign) { words.wrapped(width, textAlign) }
        Spacer(
            Modifier.fillMaxWidth().height(lineHeight * lines.size).drawWithCache {
                val paths = lines.flatMapIndexed { index, line ->
                    val baseline = (index + BASELINE) * size.height / lines.size
                    line.words.map { shapes.path(it, line, unit = size.width / line.width, baseline) }
                }
                onDrawBehind {
                    paths.forEachIndexed { index, path -> drawPath(path, if (index in highlighted) highlight else color) }
                }
            }
        )
    }
}
