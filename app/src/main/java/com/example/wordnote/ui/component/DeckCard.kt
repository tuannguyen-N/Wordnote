package com.example.wordnote.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.ui.theme.Spacing

/** A deck in the horizontal row of the vocabulary screen. */
@Composable
fun DeckCard(
    deckId: String,
    name: String,
    wordCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .width(132.dp)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = Spacing.s, end = Spacing.s, top = Spacing.s, bottom = 14.dp),
    ) {
        DeckCoverImage(deckId, Modifier.fillMaxWidth().padding(bottom = 10.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
        Text(
            text = pluralStringResource(R.plurals.word_count, wordCount, wordCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
}

/** The framed cover drawing of a deck. Decorative, so screen readers skip it. */
@Composable
fun DeckCoverImage(deckId: String, modifier: Modifier = Modifier) {
    Image(
        imageVector = deckCover(deckId),
        contentDescription = null,
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = Spacing.m)
            .aspectRatio(100f / 84f),
    )
}

@PreviewLightDark
@Composable
private fun DeckCardPreview() = ComponentPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
        DeckCard("a", "Du lịch", 24, {})
        DeckCard("b", "Từ trong sách tôi đang đọc dở", 0, {})
    }
}
