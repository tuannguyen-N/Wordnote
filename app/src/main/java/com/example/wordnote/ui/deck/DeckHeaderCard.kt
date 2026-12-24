package com.example.wordnote.ui.deck

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.wordnote.domain.model.WordStatus
import com.example.wordnote.ui.component.DeckCoverImage
import com.example.wordnote.ui.component.StatusLabel
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles
import com.example.wordnote.ui.theme.WordnoteTheme

private val CoverWidth = 120.dp

@Composable
internal fun DeckHeaderCard(
    deckId: String,
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .wordnoteCard()
            .padding(start = 14.dp, top = 14.dp, end = Spacing.screen, bottom = Spacing.screen),
    ) {
        CoverAndName(deckId, name, subtitle)
        Column(Modifier.padding(start = 6.dp), content = content)
    }
}

@Composable
private fun CoverAndName(deckId: String, name: String, subtitle: String) {
    BoxWithConstraints {
        val style = WordnoteTextStyles.deckTitle
        val measurer = rememberTextMeasurer()
        val besideWidth = with(LocalDensity.current) {
            (maxWidth - CoverWidth - Spacing.l).roundToPx().coerceAtLeast(0)
        }
        val fitsBeside = measurer
            .measure(name, style, constraints = Constraints(maxWidth = besideWidth))
            .lineCount <= 3 &&
            name.split(' ').all { measurer.measure(it, style).size.width <= besideWidth }
        val cover: @Composable () -> Unit = {
            DeckCoverImage(deckId, Modifier.width(CoverWidth))
        }
        val title: @Composable (Modifier) -> Unit = { titleModifier ->
            Column(titleModifier) {
                Text(name, style = style, modifier = Modifier.semantics { heading() })
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (fitsBeside) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.l),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                cover()
                title(Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                cover()
                title(Modifier.padding(start = 6.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StatusProgress(mastered: Int, learning: Int, new: Int) {
    val parts = listOf(
        Triple(WordStatus.MASTERED, mastered, MaterialTheme.colorScheme.onSurface),
        Triple(WordStatus.LEARNING, learning, WordnoteTheme.colors.sessionTrack),
        Triple(WordStatus.NEW, new, MaterialTheme.colorScheme.surfaceContainerHigh),
    )
    Row(
        Modifier.fillMaxWidth().padding(top = 18.dp).height(12.dp),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        parts.filter { (_, count) -> count > 0 }.forEach { (_, count, color) ->
            Spacer(
                Modifier
                    .weight(count.toFloat())
                    .fillMaxHeight()
                    .background(color, RoundedCornerShape(4.dp)),
            )
        }
    }
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        parts.forEach { (status, count) ->
            Row(
                modifier = Modifier
                    .padding(end = Spacing.xs)
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusLabel(status)
                Text(count.toString(), style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}
