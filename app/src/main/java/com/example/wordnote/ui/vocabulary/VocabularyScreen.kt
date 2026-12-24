package com.example.wordnote.ui.vocabulary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.domain.model.WordStatus
import com.example.wordnote.ui.component.AddButton
import com.example.wordnote.ui.component.DeckCard
import com.example.wordnote.ui.component.DeckNameDialog
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.FilterChip
import com.example.wordnote.ui.component.PrimaryButton
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.SearchField
import com.example.wordnote.ui.component.SectionHeader
import com.example.wordnote.ui.component.TabHeader
import com.example.wordnote.ui.component.WordRow
import com.example.wordnote.ui.component.WordnoteTextButton
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.Spacing

@Composable
fun VocabularyRoute(
    onAddWord: (prefillText: String?) -> Unit,
    onOpenWord: (wordId: String) -> Unit,
    onOpenDeck: (deckId: String) -> Unit,
    viewModel: VocabularyViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    VocabularyScreen(
        state = state,
        onSearchChange = viewModel::onSearchChange,
        onFilterChange = viewModel::onFilterChange,
        onRetry = viewModel::retry,
        onAddWord = onAddWord,
        onOpenWord = onOpenWord,
        onOpenDeck = onOpenDeck,
        onNewDeck = viewModel::onNewDeck,
        onConfirmDeck = viewModel::onConfirmDeck,
        onDismissDeck = viewModel::onDismissDeck,
    )
}

@Composable
fun VocabularyScreen(
    state: VocabularyUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (VocabularyFilter) -> Unit,
    onRetry: () -> Unit,
    onAddWord: (prefillText: String?) -> Unit,
    onOpenWord: (wordId: String) -> Unit,
    onOpenDeck: (deckId: String) -> Unit,
    onNewDeck: () -> Unit,
    onConfirmDeck: (name: String) -> Unit,
    onDismissDeck: () -> Unit,
) {
    // Local text state: a value echoed back through a Flow arrives late and moves the cursor.
    var searchText by rememberSaveable { mutableStateOf(state.search) }
    val focusManager = LocalFocusManager.current

    Box(Modifier.fillMaxSize()) {
        when (val content = state.content) {
            VocabularyContent.Loading -> Column {
                Title()
                Box(
                    Modifier.fillMaxWidth().padding(Spacing.xxl),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }
            }

            VocabularyContent.Error -> Column {
                Title()
                EmptyState(title = stringResource(R.string.vocabulary_error_title)) {
                    PrimaryButton(stringResource(R.string.retry), onRetry)
                }
            }

            is VocabularyContent.Loaded -> {
                // Creating this before the list exists would lose the restored scroll position.
                val listState = rememberLazyListState()
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = Spacing.fabClearance),
                ) {
                    item(key = "title") { Title() }
                    if (!content.hasNoWords) {
                        item(key = "search") {
                            SearchField(
                                query = searchText,
                                onQueryChange = {
                                    searchText = it
                                    onSearchChange(it)
                                },
                                onSearch = { focusManager.clearFocus() },
                                modifier = Modifier.padding(horizontal = Spacing.screen),
                            )
                        }
                    }
                    decks(content.decks, onOpenDeck, onNewDeck)
                    if (content.hasNoWords) {
                        item(key = "no-words") {
                            EmptyState(
                                title = stringResource(R.string.vocabulary_empty_title),
                                message = stringResource(R.string.vocabulary_empty_message),
                            ) {
                                PrimaryButton(stringResource(R.string.add_word), { onAddWord(null) })
                            }
                        }
                    } else {
                        words(content, state.filter, onFilterChange, onAddWord, onOpenWord)
                    }
                }
            }
        }
        AddButton(
            onClick = { onAddWord(null) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = Spacing.screen, bottom = Spacing.l),
        )
    }

    state.newDeck?.let {
        DeckNameDialog(
            title = stringResource(R.string.new_deck),
            confirmLabel = stringResource(R.string.create),
            onConfirm = onConfirmDeck,
            onDismiss = onDismissDeck,
            isSaving = it.isSaving,
            failed = it.failed,
        )
    }
}

@Composable
private fun Title() {
    TabHeader(
        title = stringResource(R.string.tab_vocabulary),
        modifier = Modifier.padding(horizontal = Spacing.screen),
    )
}

private fun LazyListScope.decks(
    decks: List<DeckItem>,
    onOpenDeck: (String) -> Unit,
    onNewDeck: () -> Unit,
) {
    item(key = "decks-header") {
        SectionHeader(
            title = stringResource(R.string.decks_section),
            trailing = stringResource(R.string.new_deck),
            onTrailingClick = onNewDeck,
            modifier = Modifier.padding(horizontal = Spacing.screen).padding(top = Spacing.screen),
        )
    }
    item(key = "decks") {
        if (decks.isEmpty()) {
            Text(
                text = stringResource(R.string.no_decks),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.s),
            )
            return@item
        }
        LazyRow(
            contentPadding = PaddingValues(
                start = Spacing.screen,
                end = Spacing.screen,
                top = Spacing.xs,
                bottom = Spacing.s,
            ),
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            items(decks, key = { it.id }) { deck ->
                DeckCard(deck.id, deck.name, deck.wordCount, onClick = { onOpenDeck(deck.id) })
            }
        }
    }
}

private fun LazyListScope.words(
    content: VocabularyContent.Loaded,
    selectedFilter: VocabularyFilter,
    onFilterChange: (VocabularyFilter) -> Unit,
    onAddWord: (String?) -> Unit,
    onOpenWord: (String) -> Unit,
) {
    item(key = "words-header") {
        val count = content.words.size
        SectionHeader(
            title = stringResource(R.string.words_section),
            trailing = pluralStringResource(R.plurals.word_count, count, count),
            modifier = Modifier.padding(horizontal = Spacing.screen).padding(top = Spacing.s),
        )
    }
    item(key = "filters") {
        LazyRow(
            modifier = Modifier.padding(bottom = Spacing.s).selectableGroup(),
            contentPadding = PaddingValues(horizontal = Spacing.screen),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            items(VocabularyFilter.entries, key = { it.name }) { filter ->
                FilterChip(
                    label = stringResource(filter.labelRes),
                    selected = filter == selectedFilter,
                    onClick = { onFilterChange(filter) },
                )
            }
        }
    }
    if (content.words.isEmpty()) {
        item(key = "nothing-found") { NothingFound(content, onFilterChange, onAddWord) }
    } else {
        itemsIndexed(content.words, key = { _, word -> "word-${word.id}" }) { index, word ->
            val isFirst = index == 0
            val isLast = index == content.words.lastIndex
            WordRow(
                word = word.text,
                status = word.status,
                vietnameseMeaning = word.vietnameseMeaning,
                hasEnglishDefinition = word.hasEnglishDefinition,
                onClick = { onOpenWord(word.id) },
                modifier = Modifier
                    .padding(horizontal = Spacing.screen)
                    .wordnoteCard(isFirst, isLast)
                    .padding(top = if (isFirst) 6.dp else 0.dp, bottom = if (isLast) 6.dp else 0.dp),
            )
        }
    }
}

@Composable
private fun NothingFound(
    content: VocabularyContent.Loaded,
    onFilterChange: (VocabularyFilter) -> Unit,
    onAddWord: (String?) -> Unit,
) {
    val typed = content.search.trim()
    EmptyState(
        title = stringResource(
            if (typed.isEmpty()) R.string.filter_empty_title else R.string.search_empty_title,
        ),
    ) {
        if (typed.isNotEmpty()) {
            PrimaryButton(stringResource(R.string.add_typed_word, typed), { onAddWord(typed) })
        }
        if (content.filter != VocabularyFilter.All) {
            WordnoteTextButton(
                stringResource(R.string.clear_filter),
                { onFilterChange(VocabularyFilter.All) },
            )
        }
    }
}

private val previewState = VocabularyUiState(
    content = VocabularyContent.Loaded(
        decks = listOf(DeckItem("a", "Du lịch", 24), DeckItem("b", "Từ trong sách", 41)),
        words = listOf(
            WordItem("1", "reluctant", WordStatus.LEARNING, "miễn cưỡng", true),
            WordItem("2", "happy", WordStatus.MASTERED, "mừng, vui, hạnh phúc", true),
            WordItem("3", "curious", WordStatus.NEW, null, true),
        ),
        search = "",
        filter = VocabularyFilter.All,
        hasNoWords = false,
    ),
)

@Composable
private fun PreviewOf(state: VocabularyUiState) = ScreenPreview {
    VocabularyScreen(state, {}, {}, {}, {}, {}, {}, {}, {}, {})
}

@PreviewLightDark
@Composable
private fun VocabularyPreview() = PreviewOf(previewState)

@PreviewLightDark
@Composable
private fun VocabularyNoWordsPreview() = PreviewOf(
    VocabularyUiState(
        content = VocabularyContent.Loaded(emptyList(), emptyList(), "", VocabularyFilter.All, true),
    ),
)

@PreviewLightDark
@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun VocabularyNothingFoundPreview() = PreviewOf(
    VocabularyUiState(
        search = "serendipity",
        content = VocabularyContent.Loaded(
            emptyList(), emptyList(), "serendipity", VocabularyFilter.New, false,
        ),
    ),
)

@PreviewLightDark
@Composable
private fun VocabularyLoadingPreview() = PreviewOf(VocabularyUiState())

@PreviewLightDark
@Composable
private fun VocabularyErrorPreview() = PreviewOf(
    VocabularyUiState(content = VocabularyContent.Error),
)
