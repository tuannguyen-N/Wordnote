package com.example.wordnote.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.wordnote.ui.theme.WordnoteTheme

/**
 * The white card of the design with its soft shadow.
 *
 * A long list cannot be one composable card inside a LazyColumn, so each item can draw its own
 * slice: pass `isFirst` for the item that carries the top corners and `isLast` for the bottom ones.
 */
@Composable
fun Modifier.wordnoteCard(isFirst: Boolean = true, isLast: Boolean = true): Modifier {
    val shape = CardSliceShape(isFirst, isLast)
    val shadowColor = WordnoteTheme.colors.cardShadow
    val background = MaterialTheme.colorScheme.surfaceContainerLowest
    return this
        // Keeps the shadow of one slice from spilling over its neighbours.
        .drawWithContent {
            val spill = 48.dp.toPx()
            clipRect(
                left = -spill,
                top = if (isFirst) -spill else 0f,
                right = size.width + spill,
                bottom = if (isLast) size.height + spill else size.height,
            ) { this@drawWithContent.drawContent() }
        }
        .dropShadow(shape, Shadow(radius = 24.dp, color = shadowColor, offset = DpOffset(0.dp, 6.dp)))
        .clip(RoundedCornerShape(
            topStart = if (isFirst) CardRadius else 0.dp,
            topEnd = if (isFirst) CardRadius else 0.dp,
            bottomStart = if (isLast) CardRadius else 0.dp,
            bottomEnd = if (isLast) CardRadius else 0.dp,
        ))
        .background(background)
}

private val CardRadius = 28.dp

/** Extends past a joined edge, so the shadow runs straight through it. */
private data class CardSliceShape(val isFirst: Boolean, val isLast: Boolean) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radius = with(density) { CardRadius.toPx() }
        val extension = radius * 2
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = if (isFirst) 0f else -extension,
                right = size.width,
                bottom = if (isLast) size.height else size.height + extension,
                cornerRadius = CornerRadius(radius),
            ),
        )
    }
}
