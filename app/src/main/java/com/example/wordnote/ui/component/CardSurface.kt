package com.example.wordnote.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.wordnote.ui.theme.WordnoteTheme

@Composable
fun Modifier.wordnoteCard(isFirst: Boolean = true, isLast: Boolean = true): Modifier {
    val shadowColor = WordnoteTheme.colors.cardShadow
    val background = MaterialTheme.colorScheme.surfaceContainerLowest
    val graphicsContext = LocalGraphicsContext.current
    val shadowPainter = remember(graphicsContext, shadowColor) {
        graphicsContext.shadowContext.createDropShadowPainter(
            RoundedCornerShape(CardRadius),
            Shadow(radius = 24.dp, color = shadowColor, offset = DpOffset(0.dp, 6.dp)),
        )
    }
    return this
        .drawBehind {
            // A slice draws a taller shadow and clips it, so joined slices show no seam.
            val overflow = 56.dp.toPx()
            val above = if (isFirst) 0f else overflow
            val below = if (isLast) 0f else overflow
            val shadowSize = Size(size.width, size.height + above + below)
            clipRect(
                left = -overflow,
                top = if (isFirst) -overflow else 0f,
                right = size.width + overflow,
                bottom = if (isLast) size.height + overflow else size.height,
            ) {
                translate(top = -above) {
                    with(shadowPainter) { draw(shadowSize) }
                }
            }
        }
        .clip(
            RoundedCornerShape(
                topStart = if (isFirst) CardRadius else 0.dp,
                topEnd = if (isFirst) CardRadius else 0.dp,
                bottomStart = if (isLast) CardRadius else 0.dp,
                bottomEnd = if (isLast) CardRadius else 0.dp,
            ),
        )
        .background(background)
}

private val CardRadius = 28.dp
