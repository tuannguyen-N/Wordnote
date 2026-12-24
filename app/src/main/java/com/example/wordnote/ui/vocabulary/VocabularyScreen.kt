package com.example.wordnote.ui.vocabulary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.domain.model.WordStatus
import com.example.wordnote.ui.component.AddButton
import com.example.wordnote.ui.component.DeckCard
import com.example.wordnote.ui.component.DeckNameDialog
import com.example.wordnote.ui.component.DelayedContent
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.FilterChip
import com.example.wordnote.ui.component.IllustratedEmptyCard
import com.example.wordnote.ui.component.Illustration
import com.example.wordnote.ui.component.Illustrations
import com.example.wordnote.ui.component.PrimaryButton
import com.example.wordnote.ui.component.ReadError
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.SearchField
import com.example.wordnote.ui.component.SectionHeader
import com.example.wordnote.ui.component.TabHeader
import com.example.wordnote.ui.component.WordRow
import com.example.wordnote.ui.component.WordnoteIcons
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

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isShort = maxHeight < with(LocalDensity.current) { 16.sp.toDp() } * 24
        when (val content = state.content) {
            VocabularyContent.Loading -> Column {
                Title()
                DelayedContent {
                    VocabularySkeleton(
                        query = searchText,
                        onQueryChange = {
                            searchText = it
                            onSearchChange(it)
                        },
                    )
                }
            }

            VocabularyContent.Error -> Column {
                Title()
                ReadError(stringResource(R.string.vocabulary_error_title), onRetry)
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
                    when {
                        content.hasNoWords -> {
                            item(key = "no-words") { NoWords(onAddWord) }
                            if (content.decks.isNotEmpty()) {
                                decks(content.decks, onOpenDeck, onNewDeck)
                            }
                        }

                        content.searchFoundNothing -> item(key = "nothing-found") {
                            NothingFound(
                                content = content,
                                showIllustration = !isShort,
                                onFilterChange = onFilterChange,
                                onAddWord = onAddWord,
                            )
                        }

                        else -> {
                            decks(content.decks, onOpenDeck, onNewDeck)
                            words(content, state.filter, onFilterChange, onOpenWord)
                        }
                    }
                }
            }
        }
        if (state.content.showsAddButton) {
            AddButton(
                onClick = { onAddWord(null) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = Spacing.screen, bottom = Spacing.l),
            )
        }
    }

    state.newDeck?.let {
        DeckNameDialog(
            title = stringResource(R.string.new_deck),
            onConfirm = onConfirmDeck,
            onDismiss = onDismissDeck,
            isSaving = it.isSaving,
            failed = it.failed,
        )
    }
}

private val VocabularyContent.Loaded.searchFoundNothing: Boolean
    get() = words.isEmpty() && search.isNotBlank()

private val VocabularyContent.showsAddButton: Boolean
    get() = when (this) {
        VocabularyContent.Loading -> true
        VocabularyContent.Error -> false
        is VocabularyContent.Loaded -> !hasNoWords && !searchFoundNothing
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
        item(key = "filter-empty") { FilterEmpty(onFilterChange) }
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
private fun NoWords(onAddWord: (String?) -> Unit) {
    IllustratedEmptyCard(
        drawing = Illustrations.notebook,
        title = stringResource(R.string.vocabulary_empty_title),
        message = stringResource(R.string.vocabulary_empty_message),
        modifier = Modifier.padding(horizontal = Spacing.screen).padding(top = Spacing.s),
    ) {
        PrimaryButton(
            text = stringResource(R.string.add_word),
            onClick = { onAddWord(null) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun NothingFound(
    content: VocabularyContent.Loaded,
    showIllustration: Boolean,
    onFilterChange: (VocabularyFilter) -> Unit,
    onAddWord: (String?) -> Unit,
) {
    val typed = content.search.trim()
    val filtered = content.filter != VocabularyFilter.All
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xxl)
            .padding(top = if (showIllustration) 36.dp else Spacing.l),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showIllustration) {
            val drawing = Illustrations.search
            Illustration(
                drawing = drawing,
                modifier = Modifier
                    .padding(bottom = Spacing.screen)
                    .width(148.dp)
                    .aspectRatio(drawing.width / drawing.height),
            )
        }
        Text(
            text = stringResource(R.string.search_word_empty_title, typed),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(
                if (filtered) {
                    R.string.search_empty_filtered_message
                } else {
                    R.string.search_empty_message
                },
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        PrimaryButton(
            text = stringResource(R.string.add_typed_word, typed),
            onClick = { onAddWord(typed) },
            modifier = Modifier.padding(top = Spacing.screen),
            icon = WordnoteIcons.Add,
        )
        if (filtered) {
            WordnoteTextButton(
                stringResource(R.string.clear_filter),
                { onFilterChange(VocabularyFilter.All) },
            )
        }
    }
}

@Composable
private fun FilterEmpty(onFilterChange: (VocabularyFilter) -> Unit) {
    EmptyState(title = stringResource(R.string.filter_empty_title)) {
        WordnoteTextButton(
            stringResource(R.string.clear_filter),
            { onFilterChange(VocabularyFilter.All) },
        )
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
            emptyList(), emptyList(), "serendipity", VocabularyFilter.All, false,
        ),
    ),
)

@PreviewLightDark
@Composable
private fun VocabularyFilterEmptyPreview() = PreviewOf(
    VocabularyUiState(
        filter = VocabularyFilter.Mastered,
        content = VocabularyContent.Loaded(
            emptyList(), emptyList(), "", VocabularyFilter.Mastered, false,
        ),
    ),
)

@PreviewLightDark
@Composable
private fun VocabularyLoadingPreview() = ScreenPreview {
    Column {
        Title()
        VocabularySkeleton(query = "", onQueryChange = {})
    }
}

@PreviewLightDark
@Composable
private fun VocabularyErrorPreview() = PreviewOf(
    VocabularyUiState(content = VocabularyContent.Error),
)
