package com.example.quran.common.components.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.QuranBottomSheet
import com.example.quran.common.components.QuranButton
import com.example.quran.common.components.QuranButtonType
import com.example.quran.common.components.SheetContent
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranSpacing
import kotlin.math.roundToInt

@Composable
fun TextSizeSlider(size: AyahTextSize, onSizeChange: (AyahTextSize) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val label = stringResource(R.string.text_size)
    val current by rememberUpdatedState(size)
    val onChange by rememberUpdatedState(onSizeChange)
    val last = AyahTextSize.entries.lastIndex
    fun select(index: Int) {
        val next = AyahTextSize.entries[index.coerceIn(0, last)]
        if (next != current) onChange(next)
    }
    Spacer(
        modifier
            .height(40.dp)
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(size.ordinal.toFloat(), 0f..last.toFloat(), last - 1)
                setProgress { select(it.roundToInt()); true }
            }
            .pointerInput(rtl) {
                val thumb = 14.dp.toPx()
                fun indexAt(x: Float): Int {
                    val part = (x - thumb) / (this.size.width - 2 * thumb)
                    return ((if (rtl) 1 - part else part) * last).roundToInt()
                }
                detectTapGestures { select(indexAt(it.x)) }
            }
            .pointerInput(rtl) {
                val thumb = 14.dp.toPx()
                detectHorizontalDragGestures { change, _ ->
                    val part = (change.position.x - thumb) / (this.size.width - 2 * thumb)
                    select(((if (rtl) 1 - part else part) * last).roundToInt())
                    change.consume()
                }
            }
            .drawBehind {
                val thumb = 14.dp.toPx()
                val y = this.size.height / 2
                fun x(index: Int): Float {
                    val part = index / last.toFloat()
                    return thumb + (this.size.width - 2 * thumb) * (if (rtl) 1 - part else part)
                }
                val track = 4.dp.toPx()
                drawLine(colors.outlineVariant, Offset(x(0), y), Offset(x(last), y), track, StrokeCap.Round)
                drawLine(colors.primary, Offset(x(0), y), Offset(x(size.ordinal), y), track, StrokeCap.Round)
                for (i in 0..last) drawCircle(if (i <= size.ordinal) colors.primary else colors.onSurfaceVariant, 4.dp.toPx(), Offset(x(i), y))
                drawCircle(colors.primary, thumb, Offset(x(size.ordinal), y))
                drawCircle(colors.onPrimary, 6.dp.toPx(), Offset(x(size.ordinal), y))
            }
    )
}

@Composable
fun TextSizeSheet(
    size: AyahTextSize,
    sample: String,
    onSizeChange: (AyahTextSize) -> Unit,
    onDone: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val type = MaterialTheme.typography
    val colors = MaterialTheme.colorScheme
    SheetContent(modifier) {
        Text(stringResource(R.string.text_size), style = type.titleLarge, color = colors.onSurface, modifier = Modifier.fillMaxWidth())
        Column(Modifier.fillMaxWidth().background(colors.primaryContainer, MaterialTheme.shapes.large).padding(QuranSpacing.lg)) {
            AyahText(sample, size, textAlign = TextAlign.Center)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Text("أ", style = type.bodyLarge, color = colors.onSurface)
            TextSizeSlider(size, onSizeChange, Modifier.weight(1f))
            Text("أ", style = type.headlineLarge, color = colors.onSurface)
        }
        Text(stringResource(R.string.text_size_note), style = type.bodyMedium, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md)) {
            QuranButton(stringResource(R.string.action_done), onDone, Modifier.weight(1f))
            QuranButton(stringResource(R.string.action_reset), onReset, Modifier.weight(1f), type = QuranButtonType.Secondary)
        }
    }
}

@Composable
fun TextSizeBottomSheet(size: AyahTextSize, onSizeChange: (AyahTextSize) -> Unit, onDismiss: () -> Unit) {
    QuranBottomSheet(onDismiss) {
        TextSizeSheet(
            size = size,
            sample = stringResource(R.string.basmala),
            onSizeChange = onSizeChange,
            onDone = onDismiss,
            onReset = { onSizeChange(AyahTextSize.Medium) },
        )
    }
}
