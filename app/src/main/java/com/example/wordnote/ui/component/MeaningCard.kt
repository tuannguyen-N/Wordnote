package com.example.wordnote.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.wordnote.R
import com.example.wordnote.ui.theme.MinTouchTarget
import com.example.wordnote.ui.theme.Spacing

/**
 * One meaning of a word.
 *
 * The primary meaning is always open and, without Vietnamese, carries the BR-08 warning block.
 * Other meanings pass `expanded` and `onExpandedChange` to be collapsible; collapsed, they show
 * one line of the Vietnamese meaning or else of the English definition.
 */
@Composable
fun MeaningCard(
    partOfSpeech: String?,
    vietnameseMeaning: String?,
    englishDefinition: String?,
    examples: List<String>,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    expanded: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
    val toggle = if (onExpandedChange == null) {
        Modifier
    } else {
        Modifier.clickable(
            onClickLabel = stringResource(
                if (expanded) R.string.collapse_meaning else R.string.expand_meaning,
            ),
            role = Role.Button,
        ) { onExpandedChange(!expanded) }
    }
    val open = expanded || onExpandedChange == null

    Column(
        modifier
            .fillMaxWidth()
            .wordnoteCard()
            .then(toggle)
            .heightIn(min = MinTouchTarget)
            .padding(horizontal = Spacing.screen, vertical = Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (!partOfSpeech.isNullOrBlank()) {
                    Text(
                        text = partOfSpeech,
                        style = MaterialTheme.typography.labelMedium,
                        color = secondaryColor,
                    )
                }
                when {
                    !vietnameseMeaning.isNullOrBlank() -> Text(
                        text = vietnameseMeaning,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = if (open) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    !isPrimary -> MissingMeaningNote(
                        text = stringResource(R.string.missing_vietnamese),
                        showIcon = false,
                    )
                }
                if (!open && vietnameseMeaning.isNullOrBlank() && !englishDefinition.isNullOrBlank()) {
                    Text(
                        text = englishText(englishDefinition),
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (onExpandedChange != null) {
                Icon(
                    if (expanded) WordnoteIcons.ExpandLess else WordnoteIcons.ExpandMore,
                    contentDescription = null,
                    tint = secondaryColor,
                )
            }
        }
        if (open) {
            if (isPrimary && vietnameseMeaning.isNullOrBlank()) {
                MissingVietnameseWarning()
            }
            if (!englishDefinition.isNullOrBlank()) {
                Text(englishText(englishDefinition), style = MaterialTheme.typography.bodyLarge)
            }
            examples.forEach { example ->
                Text(
                    text = englishText(example),
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryColor,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MeaningCardPreview() = ComponentPreview {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        MeaningCard(
            partOfSpeech = "tính từ",
            vietnameseMeaning = "miễn cưỡng",
            englishDefinition = "Not wanting to take some action; unwilling.",
            examples = listOf("She was reluctant to lend him the money."),
            isPrimary = true,
        )
        MeaningCard(
            partOfSpeech = "tính từ",
            vietnameseMeaning = null,
            englishDefinition = "Tending to ask questions, or to want to explore or investigate.",
            examples = emptyList(),
            isPrimary = true,
        )
        MeaningCard(
            partOfSpeech = "tính từ",
            vietnameseMeaning = null,
            englishDefinition = "Leading one to ask questions about; somewhat odd or unusual.",
            examples = emptyList(),
            expanded = false,
            onExpandedChange = {},
        )
    }
}
