package com.example.wordnote.ui.word

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.ui.component.ActionChip
import com.example.wordnote.ui.component.ConfirmDialog
import com.example.wordnote.ui.component.DeckChip
import com.example.wordnote.ui.component.DeckNameDialog
import com.example.wordnote.ui.component.DelayedContent
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.HeightAware
import com.example.wordnote.ui.component.PrimaryButton
import com.example.wordnote.ui.component.ReadError
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.SecondaryButton
import com.example.wordnote.ui.component.SectionHeader
import com.example.wordnote.ui.component.WordListSkeleton
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.component.loadingSemantics
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

@Composable
fun WordEditRoute(
    onClose: () -> Unit,
    onOpenExisting: (wordId: String) -> Unit,
    viewModel: WordEditViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = state.hasChanges, onBack = viewModel::onClose)
    LaunchedEffect(state.exit) {
        val exit = state.exit ?: return@LaunchedEffect
        viewModel.onExitHandled()
        when (exit) {
            WordEditExit.Close -> onClose()
            is WordEditExit.OpenExisting -> onOpenExisting(exit.wordId)
        }
    }

    WordEditScreen(
        state = state,
        onFormChange = viewModel::onFormChange,
        onSave = viewModel::onSave,
        onClose = viewModel::onClose,
        onDiscard = viewModel::onDiscard,
        onDismissDialog = viewModel::onDismissDialog,
        onOpenExisting = viewModel::onOpenExisting,
        onRetry = viewModel::retry,
        onNewDeck = viewModel::onNewDeck,
        onConfirmDeck = viewModel::onConfirmDeck,
        onDismissDeck = viewModel::onDismissDeck,
        meaningActions = MeaningActions(
            onOpen = viewModel::onOpenMeaning,
            onAdd = viewModel::onAddMeaning,
            onRemove = viewModel::onRemoveMeaning,
            onToggleExamples = viewModel::onToggleExamples,
        ),
        onFocusHandled = viewModel::onFocusHandled,
    )
}

data class MeaningActions(
    val onOpen: (key: String) -> Unit = {},
    val onAdd: () -> Unit = {},
    val onRemove: (key: String) -> Unit = {},
    val onToggleExamples: () -> Unit = {},
)

@Composable
fun WordEditScreen(
    state: WordEditUiState,
    onFormChange: ((WordForm) -> WordForm) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onDiscard: () -> Unit,
    onDismissDialog: () -> Unit,
    onOpenExisting: (wordId: String) -> Unit,
    onRetry: () -> Unit,
    onNewDeck: () -> Unit,
    onConfirmDeck: (name: String) -> Unit,
    onDismissDeck: () -> Unit,
    modifier: Modifier = Modifier,
    meaningActions: MeaningActions = MeaningActions(),
    onFocusHandled: () -> Unit = {},
) {
    val header = @Composable {
        ScreenHeader(
            navigationIcon = WordnoteIcons.Close,
            navigationDescription = stringResource(R.string.close),
            onNavigate = onClose,
            title = stringResource(if (state.isEditing) R.string.edit_word else R.string.add_word),
        )
    }
    val saveBar = @Composable { SaveBar(state, onSave) }

    HeightAware(modifier) { pinned ->
        Column(Modifier.fillMaxSize()) {
            val content = state.content
            if (content !is WordEditContent.Editing || pinned.header) header()
            when (content) {
                WordEditContent.Loading -> DelayedContent {
                    WordListSkeleton(Modifier.loadingSemantics())
                }

                WordEditContent.LoadFailed ->
                    ReadError(stringResource(R.string.word_load_failed), onRetry)

                WordEditContent.NotFound ->
                    EmptyState(title = stringResource(R.string.word_not_found))

                is WordEditContent.Editing -> {
                    Form(
                        content = content,
                        onFormChange = onFormChange,
                        onNewDeck = onNewDeck,
                        meaningActions = meaningActions,
                        onFocusHandled = onFocusHandled,
                        header = header.takeUnless { pinned.header },
                        footer = saveBar.takeUnless { pinned.footer },
                    )
                    if (pinned.footer) saveBar()
                }
            }
        }
    }

    when (val dialog = state.dialog) {
        WordEditDialog.Discard -> ConfirmDialog(
            title = stringResource(R.string.discard_title),
            message = stringResource(R.string.discard_message),
            primaryLabel = stringResource(R.string.keep_editing),
            onPrimary = onDismissDialog,
            secondaryLabel = stringResource(R.string.discard_confirm),
            onSecondary = onDiscard,
            onDismiss = onDismissDialog,
        )

        is WordEditDialog.Duplicate -> DuplicateDialog(
            word = dialog.word,
            saved = dialog.saved,
            onOpen = { onOpenExisting(dialog.existingWordId) },
            onDismiss = onDismissDialog,
        )

        null -> Unit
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

@Composable
private fun ColumnScope.Form(
    content: WordEditContent.Editing,
    onFormChange: ((WordForm) -> WordForm) -> Unit,
    onNewDeck: () -> Unit,
    meaningActions: MeaningActions,
    onFocusHandled: () -> Unit,
    header: (@Composable () -> Unit)?,
    footer: (@Composable () -> Unit)?,
) {
    val form = content.form
    val scrollState = rememberScrollState()
    val vietnameseFocus = remember { FocusRequester() }
    var formTop by remember { mutableIntStateOf(0) }
    var decksTop by remember { mutableStateOf<Int?>(null) }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(content.focus) {
        when (content.focus) {
            WordEditFocus.VietnameseMeaning -> {
                vietnameseFocus.requestFocus()
                keyboard?.show()
            }

            WordEditFocus.Decks ->
                scrollState.scrollTo(
                    formTop + snapshotFlow { decksTop }.filterNotNull().first(),
                )

            null -> return@LaunchedEffect
        }
        onFocusHandled()
    }

    Column(
        Modifier
            .weight(1f)
            .verticalScroll(scrollState),
    ) {
        header?.invoke()
        Column(
            Modifier
                .onPlaced { formTop = it.positionInParent().y.toInt() }
                .padding(horizontal = Spacing.screen)
                .padding(bottom = if (footer == null) Spacing.xl else 0.dp),
        ) {
            FormField(
                value = form.text,
                onValueChange = { text -> onFormChange { it.copy(text = text) } },
                label = stringResource(R.string.field_word),
                textStyle = WordnoteTextStyles.headwordInput,
                keyboardOptions = englishKeyboard(KeyboardCapitalization.None),
            )
            SectionHeader(
                title = stringResource(R.string.meanings_section),
                modifier = Modifier.padding(vertical = Spacing.s),
            )
            Meanings(content, onFormChange, meaningActions, vietnameseFocus)
            SecondaryButton(
                text = stringResource(R.string.add_meaning),
                onClick = meaningActions.onAdd,
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.m),
                icon = WordnoteIcons.Add,
            )
            Decks(
                content = content,
                onFormChange = onFormChange,
                onNewDeck = onNewDeck,
                modifier = Modifier.onPlaced { decksTop = it.positionInParent().y.toInt() },
            )
            FormField(
                value = form.ipa,
                onValueChange = { ipa -> onFormChange { it.copy(ipa = ipa) } },
                label = stringResource(R.string.field_phonetic),
                placeholder = stringResource(R.string.field_phonetic_hint),
                modifier = Modifier.padding(top = Spacing.xl),
                textStyle = WordnoteTextStyles.phonetic,
                keyboardOptions = englishKeyboard(KeyboardCapitalization.None),
            )
            FormField(
                value = form.note,
                onValueChange = { note -> onFormChange { it.copy(note = note) } },
                label = stringResource(R.string.field_note),
                placeholder = stringResource(R.string.field_note_hint),
                modifier = Modifier.padding(top = Spacing.screen),
                singleLine = false,
            )
        }
        footer?.invoke()
    }
}

@Composable
private fun Meanings(
    content: WordEditContent.Editing,
    onFormChange: ((WordForm) -> WordForm) -> Unit,
    actions: MeaningActions,
    vietnameseFocus: FocusRequester,
) {
    val form = content.form
    val openRequester = remember { BringIntoViewRequester() }
    var shownKey by rememberSaveable { mutableStateOf(content.openMeaningKey) }
    LaunchedEffect(content.openMeaningKey) {
        if (shownKey == content.openMeaningKey) return@LaunchedEffect
        shownKey = content.openMeaningKey
        withFrameNanos {}
        openRequester.bringIntoView()
    }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        form.meanings.forEach { meaning ->
            key(meaning.key) {
                val isPrimary = meaning.key == form.primary.key
                val makePrimary = { onFormChange { it.makePrimary(meaning.key) } }
                if (meaning.key == content.openMeaningKey || form.meanings.size == 1) {
                    OpenMeaningCard(
                        meaning = meaning,
                        isPrimary = isPrimary,
                        hasSeveral = form.meanings.size > 1,
                        showPrimaryWarning = form.text.isNotBlank(),
                        examplesOpen = content.examplesOpen,
                        onChange = { change ->
                            onFormChange { it.updateMeaning(meaning.key, change) }
                        },
                        onMakePrimary = makePrimary,
                        onRemove = { actions.onRemove(meaning.key) },
                        onToggleExamples = actions.onToggleExamples,
                        vietnameseFocus = vietnameseFocus,
                        modifier = Modifier.bringIntoViewRequester(openRequester),
                    )
                } else {
                    FoldedMeaningCard(
                        meaning = meaning,
                        isPrimary = isPrimary,
                        onMakePrimary = makePrimary,
                        onOpen = { actions.onOpen(meaning.key) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Decks(
    content: WordEditContent.Editing,
    onFormChange: ((WordForm) -> WordForm) -> Unit,
    onNewDeck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.padding(top = Spacing.xl)) {
        Text(
            text = stringResource(R.string.decks_section),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .padding(bottom = Spacing.s)
                .semantics { heading() },
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            content.decks.forEach { deck ->
                DeckChip(
                    label = deck.name,
                    selected = deck.id in content.form.deckIds,
                    onSelectedChange = { selected ->
                        onFormChange { it.toggleDeck(deck.id, selected) }
                    },
                )
            }
            ActionChip(
                label = stringResource(R.string.new_deck),
                onClick = onNewDeck,
                icon = WordnoteIcons.Add,
            )
        }
    }
}

@Composable
private fun SaveBar(state: WordEditUiState, onSave: () -> Unit) {
    Column(Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.m)) {
        state.saveError?.let {
            Text(
                text = stringResource(
                    when (it) {
                        SaveError.Failed -> R.string.save_failed
                        SaveError.WordGone -> R.string.save_word_gone
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = Spacing.s),
            )
        }
        PrimaryButton(
            text = stringResource(R.string.save_word),
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canSave,
        )
    }
}

private val previewForm = WordForm(
    text = "curious",
    ipa = "/ˈkjʊə.ɹi.əs/",
    meanings = listOf(
        MeaningForm(
            key = "1",
            partOfSpeech = "tính từ",
            definitionEn = "Tending to ask questions, or to want to explore or investigate.",
        ),
        MeaningForm(key = "2", meaningVi = "kỳ lạ, khác thường"),
    ),
    deckIds = setOf("a"),
)

private val previewDecks = listOf(DeckOption("a", "Du lịch"), DeckOption("b", "Từ trong sách"))

@Composable
private fun PreviewOf(state: WordEditUiState) = ScreenPreview {
    WordEditScreen(state, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
}

@PreviewLightDark
@Composable
private fun WordAddPreview() = PreviewOf(
    WordEditUiState(content = WordEditContent.Editing(WordForm(), previewDecks)),
)

@PreviewLightDark
@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun WordEditMissingVietnamesePreview() = PreviewOf(
    WordEditUiState(
        isEditing = true,
        content = WordEditContent.Editing(previewForm, previewDecks),
    ),
)

@PreviewLightDark
@Composable
private fun WordEditDuplicatePreview() = PreviewOf(
    WordEditUiState(
        content = WordEditContent.Editing(previewForm, previewDecks),
        dialog = WordEditDialog.Duplicate("1", "curious"),
    ),
)

@PreviewLightDark
@Composable
private fun WordEditSaveFailedPreview() = PreviewOf(
    WordEditUiState(
        content = WordEditContent.Editing(previewForm, emptyList()),
        saveError = SaveError.Failed,
    ),
)

@PreviewLightDark
@Composable
private fun WordEditLoadingPreview() = PreviewOf(WordEditUiState(isEditing = true))

@PreviewLightDark
@Composable
private fun WordEditLoadFailedPreview() = PreviewOf(
    WordEditUiState(isEditing = true, content = WordEditContent.LoadFailed),
)
