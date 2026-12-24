package com.example.wordnote.ui.deck

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.domain.model.WordStatus
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.PrimaryButton
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.SearchField
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.component.englishText
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.vocabulary.WordItem

@Composable
fun WordPickerRoute(onClose: () -> Unit, viewModel: WordPickerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isDone) {
        if (!state.isDone) return@LaunchedEffect
        viewModel.onDoneHandled()
        onClose()
    }

    WordPickerScreen(
        state = state,
        onSearchChange = viewModel::onSearchChange,
        onSelectedChange = viewModel::onSelectedChange,
        onConfirm = viewModel::onConfirm,
        onRetry = viewModel::retry,
        onClose = { if (!state.isSaving) onClose() },
    )
}

@Composable
fun WordPickerScreen(
    state: WordPickerUiState,
    onSearchChange: (String) -> Unit,
    onSelectedChange: (wordId: String, selected: Boolean) -> Unit,
    onConfirm: () -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Local text state: a value echoed back through a Flow arrives late and moves the cursor.
    var searchText by rememberSaveable { mutableStateOf(state.search) }
    val focusManager = LocalFocusManager.current

    Column(modifier.fillMaxSize()) {
        ScreenHeader(
            navigationIcon = WordnoteIcons.Close,
            navigationDescription = stringResource(R.string.close),
            onNavigate = onClose,
            title = stringResource(R.string.pick_words),
        )
        when (val content = state.content) {
            WordPickerContent.Loading -> Box(
                Modifier.fillMaxWidth().padding(Spacing.xxl),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            WordPickerContent.LoadFailed ->
                EmptyState(title = stringResource(R.string.vocabulary_error_title)) {
                    PrimaryButton(stringResource(R.string.retry), onRetry)
                }

            is WordPickerContent.Loaded -> if (content.nothingToAdd) {
                EmptyState(title = stringResource(R.string.nothing_to_pick))
            } else {
                SearchField(
                    query = searchText,
                    onQueryChange = {
                        searchText = it
                        onSearchChange(it)
                    },
                    onSearch = { focusManager.clearFocus() },
                    modifier = Modifier.padding(horizontal = Spacing.screen),
                )
                LazyColumn(Modifier.weight(1f).padding(top = Spacing.s)) {
                    if (content.words.isEmpty()) {
                        item {
                            EmptyState(title = stringResource(R.string.search_empty_title))
                        }
                    }
                    items(content.words, key = { it.id }) { word ->
                        PickRow(
                            word = word,
                            selected = word.id in state.selectedIds,
                            onSelectedChange = { onSelectedChange(word.id, it) },
                        )
                    }
                }
                Column(Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.m)) {
                    if (state.saveFailed) {
                        Text(
                            text = stringResource(R.string.add_words_failed),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = Spacing.s),
                        )
                    }
                    val count = state.selectedIds.size
                    PrimaryButton(
                        text = if (count == 0) {
                            stringResource(R.string.add_words_none)
                        } else {
                            pluralStringResource(R.plurals.add_words, count, count)
                        },
                        onClick = onConfirm,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = count > 0 && !state.isSaving,
                    )
                }
            }
        }
    }
}

@Composable
private fun PickRow(word: WordItem, selected: Boolean, onSelectedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = onSelectedChange)
            .heightIn(min = 64.dp)
            .padding(horizontal = Spacing.screen, vertical = Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(Spacing.l),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = selected, onCheckedChange = null)
        Column {
            Text(englishText(word.text), style = MaterialTheme.typography.titleMedium)
            Text(
                text = word.vietnameseMeaning ?: stringResource(
                    if (word.hasEnglishDefinition) {
                        R.string.missing_vietnamese
                    } else {
                        R.string.missing_meaning
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val previewState = WordPickerUiState(
    content = WordPickerContent.Loaded(
        words = listOf(
            WordItem("1", "reluctant", WordStatus.LEARNING, "miễn cưỡng", true),
            WordItem("2", "curious", WordStatus.NEW, null, true),
        ),
        nothingToAdd = false,
    ),
    selectedIds = setOf("1"),
)

@Composable
private fun PreviewOf(state: WordPickerUiState) = ScreenPreview {
    WordPickerScreen(state, {}, { _, _ -> }, {}, {}, {})
}

@PreviewLightDark
@Composable
private fun WordPickerPreview() = PreviewOf(previewState)

@PreviewLightDark
@Composable
private fun WordPickerNothingPreview() = PreviewOf(
    WordPickerUiState(content = WordPickerContent.Loaded(emptyList(), nothingToAdd = true)),
)

@PreviewLightDark
@Composable
private fun WordPickerLoadingPreview() = PreviewOf(WordPickerUiState())

@PreviewLightDark
@Composable
private fun WordPickerErrorPreview() = PreviewOf(
    WordPickerUiState(content = WordPickerContent.LoadFailed),
)
