package com.example.wordnote.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.ui.theme.Spacing

/** Learning state of a word, as the UI shows it. Screens map the domain value to this. */
enum class WordStatus { New, Learning, Mastered }

/** Shape and text together, so the state never depends on colour (empty, half, ticked circle). */
@Composable
fun StatusLabel(status: WordStatus, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusIcon(status)
        Text(
            text = stringResource(
                when (status) {
                    WordStatus.New -> R.string.status_new
                    WordStatus.Learning -> R.string.status_learning
                    WordStatus.Mastered -> R.string.status_mastered
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StatusIcon(status: WordStatus) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val tickColor = MaterialTheme.colorScheme.surfaceContainerLowest
    Canvas(Modifier.size(18.dp)) {
        // Drawn on the 24-unit grid of the mockup.
        scale(size.width / 24f, pivot = Offset.Zero) {
            val topLeft = Offset(3.5f, 3.5f)
            val circle = Size(17f, 17f)
            val stroke = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (status == WordStatus.Mastered) drawArc(color, 0f, 360f, true, topLeft, circle)
            if (status == WordStatus.Learning) drawArc(color, -90f, 180f, true, topLeft, circle)
            drawArc(color, 0f, 360f, false, topLeft, circle, style = stroke)
            if (status == WordStatus.Mastered) {
                val tick = Path().apply {
                    moveTo(8.2f, 12.3f)
                    relativeLineTo(2.6f, 2.6f)
                    relativeLineTo(5f, -5.3f)
                }
                drawPath(tick, tickColor, style = stroke)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun StatusLabelPreview() = ComponentPreview {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        WordStatus.entries.forEach { StatusLabel(it) }
    }
}
