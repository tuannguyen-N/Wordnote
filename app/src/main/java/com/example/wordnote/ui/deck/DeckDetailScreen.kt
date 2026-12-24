package com.example.wordnote.ui.deck

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.domain.model.WordStatus
import com.example.wordnote.ui.component.AddButton
import com.example.wordnote.ui.component.CircleIconButton
import com.example.wordnote.ui.component.ConfirmDialog
import com.example.wordnote.ui.component.DeckCoverImage
import com.example.wordnote.ui.component.DeckNameDialog
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.MenuAction
import com.example.wordnote.ui.component.OverflowMenu
import com.example.wordnote.ui.component.PrimaryButton
import com.example.wordnote.ui.component.ReadError
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.SecondaryButton
import com.example.wordnote.ui.component.SectionHeader
import com.example.wordnote.ui.component.StatusLabel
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
        onAskRemove = viewModel::onAskRemove,
        onConfirmRemove = viewModel::onConfirmRemove,
        onDismissDialog = viewModel::onDismissDialog,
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
    onAskRemove: (wordId: String, word: String) -> Unit,
    onConfirmRemove: () -> Unit,
    onDismissDialog: () -> Unit,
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
                            MenuAction(stringResource(R.string.rename_deck), onRename),
                            MenuAction(stringResource(R.string.delete_deck), onAskDelete),
                        ),
                    )
                }
            }
            when (val content = state.content) {
                DeckDetailContent.Loading -> Box(
                    Modifier.fillMaxWidth().padding(Spacing.xxl),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }

                DeckDetailContent.LoadFailed ->
                    ReadError(stringResource(R.string.deck_load_failed), onRetry)

                DeckDetailContent.NotFound ->
                    EmptyState(title = stringResource(R.string.deck_not_found))

                is DeckDetailContent.Loaded -> Deck(
                    deck = content,
                    error = state.error,
                    onAddWord = onAddWord,
                    onPickWords = onPickWords,
                    onOpenWord = onOpenWord,
                    onRemove = onAskRemove,
                )
            }
        }
        if (loaded != null) {
            AddButton(
                onClick = onAddWord,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = Spacing.screen, bottom = Spacing.l),
            )
        }
    }

    when (val dialog = state.dialog) {
        DeckDialog.Delete -> {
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
                onSecondary = onDismissDialog,
                onDismiss = onDismissDialog,
            )
        }

        is DeckDialog.RemoveWord -> ConfirmDialog(
            title = stringResource(R.string.remove_from_deck_title),
            message = stringResource(R.string.remove_from_deck_message, dialog.word),
            primaryLabel = stringResource(R.string.remove_from_deck),
            onPrimary = onConfirmRemove,
            secondaryLabel = stringResource(R.string.cancel),
            onSecondary = onDismissDialog,
            onDismiss = onDismissDialog,
        )

        null -> Unit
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
    error: DeckError?,
    onAddWord: () -> Unit,
    onPickWords: () -> Unit,
    onOpenWord: (String) -> Unit,
    onRemove: (wordId: String, word: String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Spacing.fabClearance),
    ) {
        item(key = "summary") { Summary(deck, error) }
        if (deck.words.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = stringResource(R.string.empty_deck_title),
                    message = stringResource(R.string.empty_deck_message),
                ) {
                    PrimaryButton(stringResource(R.string.add_word), onAddWord)
                    SecondaryButton(stringResource(R.string.pick_words), onPickWords)
                }
            }
        } else {
            item(key = "words-header") {
                SectionHeader(
                    title = stringResource(R.string.words_section),
                    trailing = stringResource(R.string.pick_words),
                    onTrailingClick = onPickWords,
                    modifier = Modifier.padding(horizontal = Spacing.screen),
                )
            }
            itemsIndexed(deck.words, key = { _, word -> word.id }) { index, word ->
                val isFirst = index == 0
                val isLast = index == deck.words.lastIndex
                Row(
                    modifier = Modifier
                        .padding(horizontal = Spacing.screen)
                        .wordnoteCard(isFirst, isLast)
                        .padding(
                            top = if (isFirst) 6.dp else 0.dp,
                            bottom = if (isLast) 6.dp else 0.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WordRow(
                        word = word.text,
                        status = word.status,
                        vietnameseMeaning = word.vietnameseMeaning,
                        hasEnglishDefinition = word.hasEnglishDefinition,
                        onClick = { onOpenWord(word.id) },
                        modifier = Modifier.weight(1f),
                    )
                    CircleIconButton(
                        icon = WordnoteIcons.Close,
                        contentDescription =
                            stringResource(R.string.remove_word_from_deck, word.text),
                        onClick = { onRemove(word.id, word.text) },
                        modifier = Modifier.padding(end = Spacing.s),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Summary(deck: DeckDetailContent.Loaded, error: DeckError?) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screen)
            .padding(bottom = Spacing.l),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        DeckCoverImage(deck.deckId, Modifier.width(160.dp))
        Text(
            text = deck.name,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        val total = deck.words.size
        Text(
            text = pluralStringResource(R.plurals.word_count, total, total),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.l, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            StatusCount(WordStatus.NEW, deck.newCount)
            StatusCount(WordStatus.LEARNING, deck.learningCount)
            StatusCount(WordStatus.MASTERED, deck.masteredCount)
        }
        if (error != null) {
            Text(
                text = stringResource(
                    when (error) {
                        DeckError.DeleteFailed -> R.string.delete_failed
                        DeckError.RemoveFailed -> R.string.remove_failed
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun StatusCount(status: WordStatus, count: Int) {
    Row(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusLabel(status)
        Text(count.toString(), style = MaterialTheme.typography.titleSmall)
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
    DeckDetailScreen(state, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, { _, _ -> }, {}, {})
}

@PreviewLightDark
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
    DeckDetailUiState(previewDeck, dialog = DeckDialog.Delete),
)

@PreviewLightDark
@Composable
private fun DeckDetailLoadingPreview() = PreviewOf(DeckDetailUiState())

@PreviewLightDark
@Composable
private fun DeckDetailLoadFailedPreview() = PreviewOf(
    DeckDetailUiState(DeckDetailContent.LoadFailed),
)
