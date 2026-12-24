package com.example.wordnote.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.domain.model.WordStatus
import com.example.wordnote.ui.theme.Spacing

@Composable
fun WordRow(
    word: String,
    status: WordStatus,
    vietnameseMeaning: String?,
    hasEnglishDefinition: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WordSummary(
        word = word,
        status = status,
        vietnameseMeaning = vietnameseMeaning,
        hasEnglishDefinition = hasEnglishDefinition,
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 72.dp)
            .padding(horizontal = Spacing.screen, vertical = 11.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WordSummary(
    word: String,
    status: WordStatus?,
    vietnameseMeaning: String?,
    hasEnglishDefinition: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.Center) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(englishText(word), style = MaterialTheme.typography.titleMedium)
            if (status != null) StatusLabel(status)
        }
        if (!vietnameseMeaning.isNullOrBlank()) {
            Text(
                text = vietnameseMeaning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else if (status != null) {
            MissingMeaningNote(
                text = stringResource(
                    if (hasEnglishDefinition) {
                        R.string.missing_vietnamese
                    } else {
                        R.string.missing_meaning
                    },
                ),
            )
        }
    }
}

internal fun englishText(text: String): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(localeList = LocaleList("en"))) { append(text) }
}

@Composable
private fun WordRowSamples() {
    Column(Modifier.wordnoteCard().padding(vertical = 6.dp)) {
        WordRow("reluctant", WordStatus.LEARNING, "miễn cưỡng", true, {})
        WordRow("happy", WordStatus.MASTERED, "mừng, vui, hạnh phúc", true, {})
        WordRow("curious", WordStatus.NEW, null, true, {})
        WordRow("narrow", WordStatus.NEW, null, false, {})
        WordRow(
            word = "pneumonoultramicroscopicsilicovolcanoconiosis",
            status = WordStatus.LEARNING,
            vietnameseMeaning = "một bệnh phổi do hít phải bụi silic rất mịn từ núi lửa",
            hasEnglishDefinition = true,
            onClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun WordRowPreview() = ComponentPreview { WordRowSamples() }

@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun WordRowLargeTextPreview() = ComponentPreview { WordRowSamples() }
