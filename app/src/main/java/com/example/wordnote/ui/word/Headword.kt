package com.example.wordnote.ui.word

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.wordnote.ui.component.englishText

private const val MaxSizePerScreenWidth = 0.135f
private val MinSize = 12.dp

@Composable
internal fun Headword(text: String, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val base = MaterialTheme.typography.displaySmall.copy(
            lineHeight = 1.15.em,
            letterSpacing = (-0.02).em,
        )
        val screenWidth = LocalWindowInfo.current.containerSize.width
        val preferred = with(density) {
            minOf(base.fontSize.toPx(), screenWidth * MaxSizePerScreenWidth)
        }
        val measurer = rememberTextMeasurer()
        val longestWord = text.split(' ').maxOf { word ->
            val result: TextLayoutResult = measurer.measure(
                word,
                base.copy(fontSize = with(density) { preferred.toSp() }),
            )
            result.size.width
        }
        val fit = if (longestWord > constraints.maxWidth) {
            preferred * constraints.maxWidth / longestWord * 0.98f
        } else {
            preferred
        }
        val size = with(density) { maxOf(fit, MinSize.toPx()).toSp() }
        Text(
            text = englishText(text),
            style = base.copy(fontSize = size),
            modifier = Modifier.semantics { heading() },
        )
    }
}
