package com.example.wordnote.ui.deck

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.domain.model.WordStatus
import com.example.wordnote.ui.component.ConfirmDialog
import com.example.wordnote.ui.component.DelayedContent
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.FilterChip
import com.example.wordnote.ui.component.HeightAware
import com.example.wordnote.ui.component.PrimaryButton
import com.example.wordnote.ui.component.ReadError
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.SearchField
import com.example.wordnote.ui.component.WordListSkeleton
import com.example.wordnote.ui.component.WordSummary
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.component.loadingSemantics
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.vocabulary.WordItem

@Composable
fun WordPickerRoute(onClose: () -> Unit, viewModel: WordPickerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val content = state.content as? WordPickerContent.Loaded

    BackHandler(enabled = state.isSaving || content?.hasChanges == true, onBack = viewModel::onClose)
    LaunchedEffect(state.isDone) {
        if (!state.isDone) return@LaunchedEffect
        viewModel.onDoneHandled()
        onClose()
    }

    WordPickerScreen(
        state = state,
        onSearchChange = viewModel::onSearchChange,
        onFilterChange = viewModel::onFilterChange,
        onCheckedChange = viewModel::onCheckedChange,
        onSave = viewModel::onSave,
        onRetry = viewModel::retry,
        onClose = viewModel::onClose,
        onDiscard = viewModel::onDiscard,
        onKeepEditing = viewModel::onKeepEditing,
    )
}

@Composable
fun WordPickerScreen(
    state: WordPickerUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (PickerFilter) -> Unit,
    onCheckedChange: (wordId: String, checked: Boolean) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    onDiscard: () -> Unit,
    onKeepEditing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Local text state: a value echoed back through a Flow arrives late and moves the cursor.
    var searchText by rememberSaveable { mutableStateOf(state.search) }
    val content = state.content

    val header = @Composable {
        ScreenHeader(
            navigationIcon = WordnoteIcons.Close,
            navigationDescription = stringResource(R.string.close),
            onNavigate = onClose,
            title = if (content is WordPickerContent.Loaded) {
                stringResource(R.string.pick_words_for, content.deckName)
            } else {
                null
            },
        )
    }

    HeightAware(modifier) { pinned ->
        Column(Modifier.fillMaxSize()) {
            val hasList = content is WordPickerContent.Loaded && !content.hasNoWords
            if (!hasList || pinned.header) header()
            when (content) {
                WordPickerContent.Loading -> DelayedContent {
                    WordListSkeleton(Modifier.loadingSemantics())
                }

                WordPickerContent.LoadFailed ->
                    ReadError(stringResource(R.string.vocabulary_error_title), onRetry)

                WordPickerContent.NotFound ->
                    EmptyState(title = stringResource(R.string.deck_not_found))

                is WordPickerContent.Loaded -> if (content.hasNoWords) {
                    EmptyState(
                        title = stringResource(R.string.nothing_to_pick_title),
                        message = stringResource(R.string.nothing_to_pick_message),
                    )
                } else {
                    val saveBar = @Composable {
                        SaveBar(content, state.isSaving, state.saveFailed, onSave)
                    }
                    Words(
                        content = content,
                        query = searchText,
                        filter = state.filter,
                        onQueryChange = {
                            searchText = it
                            onSearchChange(it)
                        },
                        onFilterChange = onFilterChange,
                        onCheckedChange = onCheckedChange,
                        header = header.takeUnless { pinned.header },
                        footer = saveBar.takeUnless { pinned.footer },
                        modifier = Modifier.weight(1f),
                    )
                    if (pinned.footer) saveBar()
                }
            }
        }
    }

    if (state.isConfirmingDiscard) {
        ConfirmDialog(
            title = stringResource(R.string.discard_title),
            message = stringResource(R.string.discard_pick_message),
            primaryLabel = stringResource(R.string.keep_editing),
            onPrimary = onKeepEditing,
            secondaryLabel = stringResource(R.string.discard_confirm),
            onSecondary = onDiscard,
            onDismiss = onKeepEditing,
        )
    }
}

@Composable
private fun Words(
    content: WordPickerContent.Loaded,
    query: String,
    filter: PickerFilter,
    onQueryChange: (String) -> Unit,
    onFilterChange: (PickerFilter) -> Unit,
    onCheckedChange: (wordId: String, checked: Boolean) -> Unit,
    header: (@Composable () -> Unit)?,
    footer: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = if (footer == null) Spacing.m else 0.dp),
    ) {
        if (header != null) item(key = "header") { header() }
        item(key = "search") {
            SearchField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = { focusManager.clearFocus() },
                modifier = Modifier.padding(horizontal = Spacing.screen),
            )
        }
        item(key = "filters") {
            LazyRow(
                modifier = Modifier.padding(vertical = Spacing.m).selectableGroup(),
                contentPadding = PaddingValues(horizontal = Spacing.screen),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                items(PickerFilter.entries.size) { index ->
                    val option = PickerFilter.entries[index]
                    FilterChip(
                        label = stringResource(option.labelRes),
                        selected = option == filter,
                        onClick = { onFilterChange(option) },
                    )
                }
            }
        }
        if (content.rows.isEmpty()) {
            item(key = "none") {
                EmptyState(
                    title = stringResource(
                        if (query.isBlank()) {
                            R.string.filter_empty_title
                        } else {
                            R.string.search_empty_title
                        },
                    ),
                )
            }
        }
        itemsIndexed(content.rows, key = { _, row -> "word-${row.word.id}" }) { index, row ->
            val isFirst = index == 0
            val isLast = index == content.rows.lastIndex
            PickRow(
                row = row,
                onCheckedChange = { onCheckedChange(row.word.id, it) },
                modifier = Modifier
                    .padding(horizontal = Spacing.screen)
                    .wordnoteCard(isFirst, isLast)
                    .padding(top = if (isFirst) 6.dp else 0.dp, bottom = if (isLast) 6.dp else 0.dp),
            )
        }
        if (footer != null) item(key = "footer") { footer() }
    }
}

@Composable
private fun PickRow(
    row: PickItem,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = row.checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .heightIn(min = 72.dp)
            .padding(horizontal = Spacing.screen, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tick(row.checked)
        WordSummary(
            word = row.word.text,
            status = row.word.status,
            vietnameseMeaning = row.word.vietnameseMeaning,
            hasEnglishDefinition = row.word.hasEnglishDefinition,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun Tick(checked: Boolean) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = Modifier
            .size(26.dp)
            .then(
                if (checked) {
                    Modifier.background(MaterialTheme.colorScheme.primary, shape)
                } else {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.outline, shape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                WordnoteIcons.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun SaveBar(
    content: WordPickerContent.Loaded,
    isSaving: Boolean,
    saveFailed: Boolean,
    onSave: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screen)
            .padding(top = Spacing.m, bottom = Spacing.s),
    ) {
        if (saveFailed) {
            Text(
                text = stringResource(R.string.save_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Text(
            text = changeSummary(content.toAdd.size, content.toRemove.size),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
        PrimaryButton(
            text = stringResource(R.string.save),
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = content.hasChanges && !isSaving,
        )
    }
}

@Composable
private fun changeSummary(added: Int, removed: Int): String = when {
    added > 0 && removed > 0 -> stringResource(
        R.string.changes_both,
        pluralStringResource(R.plurals.changes_add, added, added),
        pluralStringResource(R.plurals.changes_remove_after_add, removed, removed),
    )

    added > 0 -> pluralStringResource(R.plurals.changes_add, added, added)
    removed > 0 -> pluralStringResource(R.plurals.changes_remove, removed, removed)
    else -> ""
}

private val previewContent = WordPickerContent.Loaded(
    deckName = "Du lịch",
    rows = listOf(
        PickItem(WordItem("1", "reluctant", WordStatus.LEARNING, "miễn cưỡng", true), true),
        PickItem(WordItem("2", "curious", WordStatus.NEW, null, true), false),
    ),
    hasNoWords = false,
    toAdd = setOf("1"),
)

@Composable
private fun PreviewOf(state: WordPickerUiState) = ScreenPreview {
    WordPickerScreen(state, {}, {}, { _, _ -> }, {}, {}, {}, {}, {})
}

@PreviewLightDark
@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun WordPickerPreview() = PreviewOf(WordPickerUiState(content = previewContent))

@PreviewLightDark
@Composable
private fun WordPickerNoWordsPreview() = PreviewOf(
    WordPickerUiState(content = WordPickerContent.Loaded("Du lịch", emptyList(), true)),
)

@PreviewLightDark
@Composable
private fun WordPickerNothingFoundPreview() = PreviewOf(
    WordPickerUiState(
        search = "zzz",
        content = WordPickerContent.Loaded("Du lịch", emptyList(), false),
    ),
)

@PreviewLightDark
@Composable
private fun WordPickerLoadingPreview() = ScreenPreview { WordListSkeleton() }

@PreviewLightDark
@Composable
private fun WordPickerErrorPreview() = PreviewOf(
    WordPickerUiState(content = WordPickerContent.LoadFailed),
)
