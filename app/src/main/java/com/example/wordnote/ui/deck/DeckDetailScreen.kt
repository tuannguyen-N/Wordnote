package com.example.wordnote.ui.deck

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.wordnote.ui.component.ConfirmDialog
import com.example.wordnote.ui.component.DeckNameDialog
import com.example.wordnote.ui.component.DelayedContent
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.MenuAction
import com.example.wordnote.ui.component.OverflowMenu
import com.example.wordnote.ui.component.PrimaryButton
import com.example.wordnote.ui.component.ReadError
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.SecondaryButton
import com.example.wordnote.ui.component.SectionHeader
import com.example.wordnote.ui.component.WordRow
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.vocabulary.WordItem

@Composable
fun DeckDetailRoute(
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    onAddWord: () -> Unit,
    onPickWords: () -> Unit,
    onOpenWord: (wordId: String) -> Unit,
    viewModel: DeckDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = state.isDeleting) {}
    LaunchedEffect(state.isDeleted) {
        if (!state.isDeleted) return@LaunchedEffect
        viewModel.onDeletedHandled()
        onDeleted()
    }

    DeckDetailScreen(
        state = state,
        onBack = onBack,
        onAddWord = onAddWord,
        onPickWords = onPickWords,
        onOpenWord = onOpenWord,
        onRetry = viewModel::retry,
        onRename = viewModel::onRename,
        onConfirmRename = viewModel::onConfirmRename,
        onDismissRename = viewModel::onDismissRename,
        onAskDelete = viewModel::onAskDelete,
        onConfirmDelete = viewModel::onConfirmDelete,
        onDismissDelete = viewModel::onDismissDelete,
    )
}

@Composable
fun DeckDetailScreen(
    state: DeckDetailUiState,
    onBack: () -> Unit,
    onAddWord: () -> Unit,
    onPickWords: () -> Unit,
    onOpenWord: (wordId: String) -> Unit,
    onRetry: () -> Unit,
    onRename: () -> Unit,
    onConfirmRename: (name: String) -> Unit,
    onDismissRename: () -> Unit,
    onAskDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val loaded = state.content as? DeckDetailContent.Loaded
    Box(modifier.fillMaxSize()) {
        Column {
            ScreenHeader(
                navigationIcon = WordnoteIcons.Back,
                navigationDescription = stringResource(R.string.back),
                onNavigate = { if (!state.isDeleting) onBack() },
            ) {
                if (loaded != null) {
                    OverflowMenu(
                        listOf(
                            MenuAction(
                                stringResource(R.string.rename_deck),
                                onRename,
                                WordnoteIcons.Edit,
                            ),
                            MenuAction(
                                stringResource(R.string.delete_deck),
                                onAskDelete,
                                WordnoteIcons.Delete,
                            ),
                        ),
                    )
                }
            }
            when (val content = state.content) {
                DeckDetailContent.Loading -> DelayedContent { DeckDetailSkeleton() }

                DeckDetailContent.LoadFailed ->
                    ReadError(stringResource(R.string.deck_load_failed), onRetry)

                DeckDetailContent.NotFound ->
                    EmptyState(title = stringResource(R.string.deck_not_found))

                is DeckDetailContent.Loaded -> Deck(
                    deck = content,
                    deleteFailed = state.deleteFailed,
                    onAddWord = onAddWord,
                    onPickWords = onPickWords,
                    onOpenWord = onOpenWord,
                )
            }
        }
        if (loaded != null && loaded.words.isNotEmpty()) {
            AddButton(
                onClick = onAddWord,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = Spacing.screen, bottom = Spacing.l),
            )
        }
    }

    if (state.isConfirmingDelete) {
        val count = loaded?.words?.size ?: 0
        ConfirmDialog(
            title = stringResource(R.string.delete_deck_title, loaded?.name.orEmpty()),
            message = if (count == 0) {
                stringResource(R.string.delete_empty_deck_message)
            } else {
                pluralStringResource(R.plurals.delete_deck_message, count, count)
            },
            primaryLabel = stringResource(R.string.delete_deck),
            onPrimary = onConfirmDelete,
            secondaryLabel = stringResource(R.string.cancel),
            onSecondary = onDismissDelete,
            onDismiss = onDismissDelete,
        )
    }

    state.rename?.let {
        DeckNameDialog(
            title = stringResource(R.string.rename_deck),
            onConfirm = onConfirmRename,
            onDismiss = onDismissRename,
            initialName = loaded?.name.orEmpty(),
            isSaving = it.isSaving,
            failed = it.failed,
        )
    }
}

@Composable
private fun Deck(
    deck: DeckDetailContent.Loaded,
    deleteFailed: Boolean,
    onAddWord: () -> Unit,
    onPickWords: () -> Unit,
    onOpenWord: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            bottom = if (deck.words.isEmpty()) Spacing.xl else Spacing.fabClearance,
        ),
    ) {
        item(key = "summary") {
            Column(Modifier.padding(horizontal = Spacing.screen)) {
                Header(deck, onAddWord, onPickWords)
                if (deleteFailed) {
                    Text(
                        text = stringResource(R.string.delete_failed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = Spacing.s),
                    )
                }
            }
        }
        if (deck.words.isNotEmpty()) {
            item(key = "words-header") {
                SectionHeader(
                    title = stringResource(R.string.words_section),
                    trailing = stringResource(R.string.edit_deck_words),
                    onTrailingClick = onPickWords,
                    modifier = Modifier.padding(horizontal = Spacing.screen).padding(top = 14.dp),
                )
            }
            itemsIndexed(deck.words, key = { _, word -> word.id }) { index, word ->
                val isFirst = index == 0
                val isLast = index == deck.words.lastIndex
                WordRow(
                    word = word.text,
                    status = word.status,
                    vietnameseMeaning = word.vietnameseMeaning,
                    hasEnglishDefinition = word.hasEnglishDefinition,
                    onClick = { onOpenWord(word.id) },
                    modifier = Modifier
                        .padding(horizontal = Spacing.screen)
                        .wordnoteCard(isFirst, isLast)
                        .padding(
                            top = if (isFirst) 6.dp else 0.dp,
                            bottom = if (isLast) 6.dp else 0.dp,
                        ),
                )
            }
        }
    }
}

@Composable
private fun Header(
    deck: DeckDetailContent.Loaded,
    onAddWord: () -> Unit,
    onPickWords: () -> Unit,
) {
    val total = deck.words.size
    DeckHeaderCard(
        deckId = deck.deckId,
        name = deck.name,
        subtitle = if (total == 0) {
            stringResource(R.string.empty_deck_title)
        } else {
            pluralStringResource(R.plurals.word_count, total, total)
        },
    ) {
        if (total > 0) {
            StatusProgress(deck.masteredCount, deck.learningCount, deck.newCount)
        } else {
            Text(
                text = stringResource(R.string.empty_deck_message),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacing.l),
            )
            PrimaryButton(
                text = stringResource(R.string.add_new_word),
                onClick = onAddWord,
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.screen),
            )
            SecondaryButton(
                text = stringResource(R.string.pick_words),
                onClick = onPickWords,
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.s),
            )
        }
    }
}

private val previewDeck = DeckDetailContent.Loaded(
    deckId = "a",
    name = "Du lịch",
    newCount = 1,
    learningCount = 1,
    masteredCount = 0,
    words = listOf(
        WordItem("1", "reluctant", WordStatus.LEARNING, "miễn cưỡng", true),
        WordItem("2", "curious", WordStatus.NEW, null, true),
    ),
)

@Composable
private fun PreviewOf(state: DeckDetailUiState) = ScreenPreview {
    DeckDetailScreen(state, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
}

@PreviewLightDark
@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun DeckDetailPreview() = PreviewOf(DeckDetailUiState(previewDeck))

@PreviewLightDark
@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun DeckDetailEmptyPreview() = PreviewOf(
    DeckDetailUiState(
        previewDeck.copy(
            name = "Từ trong những cuốn sách tôi đang đọc dở",
            newCount = 0,
            learningCount = 0,
            words = emptyList(),
        ),
    ),
)

@PreviewLightDark
@Composable
private fun DeckDeletePreview() = PreviewOf(
    DeckDetailUiState(previewDeck, isConfirmingDelete = true),
)

@PreviewLightDark
@Composable
private fun DeckDetailLoadingPreview() = ScreenPreview { DeckDetailSkeleton() }

@PreviewLightDark
@Composable
private fun DeckDetailLoadFailedPreview() = PreviewOf(
    DeckDetailUiState(DeckDetailContent.LoadFailed),
)
