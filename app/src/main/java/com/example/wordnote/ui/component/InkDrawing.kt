package com.example.wordnote.ui.component

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.ui.theme.WordnoteColors
import com.example.wordnote.ui.theme.WordnoteTheme

internal enum class Ink { Ink, Paper, Shade }

internal class Drawing(
    val width: Float,
    val height: Float,
    val paths: List<Pair<Ink, String>>,
    val top: Float = 0f,
) {
    fun toImageVector(name: String, colors: WordnoteColors): ImageVector {
        val builder = ImageVector.Builder(
            name = name,
            defaultWidth = width.dp,
            defaultHeight = height.dp,
            viewportWidth = width,
            viewportHeight = height,
        )
        builder.addGroup(translationY = -top)
        paths.forEach { (ink, pathData) ->
            val color = when (ink) {
                Ink.Ink -> colors.ink
                Ink.Paper -> colors.paper
                Ink.Shade -> colors.shade
            }
            builder.addPath(pathData = addPathNodes(pathData), fill = SolidColor(color))
        }
        builder.clearGroup()
        return builder.build()
    }
}

@Composable
internal fun Illustration(drawing: Drawing, modifier: Modifier = Modifier) {
    val colors = WordnoteTheme.colors
    val image = remember(drawing, colors) { drawing.toImageVector("Illustration", colors) }
    Image(image, contentDescription = null, modifier, contentScale = ContentScale.Fit)
}

@PreviewLightDark
@Composable
private fun IllustrationPreview() = ComponentPreview { Illustration(Illustrations.notebook) }
