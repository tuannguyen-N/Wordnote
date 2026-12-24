package com.example.wordnote.ui.vocabulary

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.ui.component.SearchField
import com.example.wordnote.ui.component.SectionHeader
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.Spacing

@Composable
internal fun VocabularySkeleton(query: String, onQueryChange: (String) -> Unit) {
    val loading = stringResource(R.string.loading)
    Column {
        SearchField(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier.padding(horizontal = Spacing.screen),
        )
        Column(
            Modifier.clearAndSetSemantics {
                contentDescription = loading
                liveRegion = LiveRegionMode.Polite
            },
        ) {
            Header(stringResource(R.string.decks_section), Modifier.padding(top = Spacing.screen))
            DeckPlaceholders()
            Header(stringResource(R.string.words_section), Modifier.padding(top = Spacing.s))
            WordPlaceholders()
        }
    }
}

@Composable
private fun Header(title: String, modifier: Modifier) {
    SectionHeader(title, modifier.padding(horizontal = Spacing.screen))
}

@Composable
private fun DeckPlaceholders() {
    Row(
        Modifier
            .horizontalScroll(rememberScrollState(), enabled = false)
            .padding(horizontal = Spacing.screen)
            .padding(top = Spacing.xs, bottom = Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        repeat(3) {
            Column(
                Modifier
                    .width(132.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .padding(start = Spacing.s, end = Spacing.s, top = Spacing.s, bottom = 14.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(98.dp)
                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small),
                )
                Bar(0.7f, 14.dp, Modifier.padding(top = 14.dp))
                Bar(0.4f, 12.dp, Modifier.padding(top = Spacing.s))
            }
        }
    }
}

@Composable
private fun WordPlaceholders() {
    Column(
        Modifier
            .padding(horizontal = Spacing.screen)
            .wordnoteCard()
            .padding(horizontal = Spacing.screen, vertical = Spacing.m),
    ) {
        listOf(0.46f, 0.34f, 0.4f, 0.52f).forEach { width ->
            Column(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(vertical = 14.dp)) {
                Bar(width, 16.dp)
                Bar(width - 0.12f, 12.dp, Modifier.padding(top = 10.dp))
            }
        }
    }
}

@Composable
private fun Bar(widthFraction: Float, height: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(8.dp)),
    )
}
