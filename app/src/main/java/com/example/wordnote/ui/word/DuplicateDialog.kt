package com.example.wordnote.ui.word

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.domain.model.WordStatus
import com.example.wordnote.ui.component.ComponentPreview
import com.example.wordnote.ui.component.DialogCard
import com.example.wordnote.ui.component.DialogMessage
import com.example.wordnote.ui.component.StackedDialogActions
import com.example.wordnote.ui.component.WordSummary
import com.example.wordnote.ui.component.WordnoteDialog
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTheme
import com.example.wordnote.ui.vocabulary.WordItem

@Composable
internal fun DuplicateDialog(
    word: String,
    saved: WordItem?,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    WordnoteDialog(stringResource(R.string.duplicate_title), onDismiss) {
        DuplicateContent(word, saved, onOpen, onDismiss)
    }
}

@Composable
private fun ColumnScope.DuplicateContent(
    word: String,
    saved: WordItem?,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    WordSummary(
        word = saved?.text ?: word,
        status = saved?.status,
        vietnameseMeaning = saved?.vietnameseMeaning,
        hasEnglishDefinition = saved?.hasEnglishDefinition == true,
        modifier = Modifier
            .padding(top = Spacing.l)
            .fillMaxWidth()
            .background(WordnoteTheme.colors.group, MaterialTheme.shapes.medium)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = Spacing.l, vertical = 14.dp),
    )
    DialogMessage(stringResource(R.string.duplicate_message))
    StackedDialogActions(
        primaryLabel = stringResource(R.string.duplicate_open),
        onPrimary = onOpen,
        secondaryLabel = stringResource(R.string.duplicate_back),
        onSecondary = onDismiss,
    )
}

@PreviewLightDark
@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun DuplicateDialogPreview() = ComponentPreview {
    DialogCard(stringResource(R.string.duplicate_title)) {
        DuplicateContent(
            word = "happy",
            saved = WordItem("1", "happy", WordStatus.MASTERED, "mừng, vui, hạnh phúc", true),
            onOpen = {},
            onDismiss = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun DuplicateWithoutPreviewDialogPreview() = ComponentPreview {
    DialogCard(stringResource(R.string.duplicate_title)) {
        DuplicateContent(word = "happy", saved = null, onOpen = {}, onDismiss = {})
    }
}
