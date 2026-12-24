package com.example.wordnote.ui.word

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.ui.component.ActionChip
import com.example.wordnote.ui.component.ConfirmDialog
import com.example.wordnote.ui.component.DeckChip
import com.example.wordnote.ui.component.DeckNameDialog
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.MissingMeaningNote
import com.example.wordnote.ui.component.MissingVietnameseWarning
import com.example.wordnote.ui.component.PrimaryButton
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.SecondaryButton
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.component.WordnoteTextButton
import com.example.wordnote.ui.component.WordnoteTextField
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles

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
    )
}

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
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(
            navigationIcon = WordnoteIcons.Close,
            navigationDescription = stringResource(R.string.close),
            onNavigate = onClose,
            title = stringResource(if (state.isEditing) R.string.edit_word else R.string.add_word),
        )
        when (val content = state.content) {
            WordEditContent.Loading -> Box(
                Modifier.fillMaxWidth().padding(Spacing.xxl),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            WordEditContent.LoadFailed ->
                EmptyState(title = stringResource(R.string.word_load_failed)) {
                    PrimaryButton(stringResource(R.string.retry), onRetry)
                }

            WordEditContent.NotFound ->
                EmptyState(title = stringResource(R.string.word_not_found))

            is WordEditContent.Editing -> {
                Form(content, onFormChange, onNewDeck)
                SaveBar(state, onSave)
            }
        }
    }

    when (val dialog = state.dialog) {
        WordEditDialog.Discard -> ConfirmDialog(
            title = stringResource(R.string.discard_title),
            message = stringResource(R.string.discard_message),
            confirmLabel = stringResource(R.string.discard_confirm),
            onConfirm = onDiscard,
            dismissLabel = stringResource(R.string.keep_editing),
            onDismiss = onDismissDialog,
        )

        is WordEditDialog.Duplicate -> ConfirmDialog(
            title = stringResource(R.string.duplicate_title),
            message = stringResource(R.string.duplicate_message, dialog.word),
            confirmLabel = stringResource(R.string.duplicate_open),
            onConfirm = { onOpenExisting(dialog.existingWordId) },
            dismissLabel = stringResource(R.string.keep_editing),
            onDismiss = onDismissDialog,
        )

        null -> Unit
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
private fun ColumnScope.Form(
    content: WordEditContent.Editing,
    onFormChange: ((WordForm) -> WordForm) -> Unit,
    onNewDeck: () -> Unit,
) {
    val form = content.form
    Column(
        Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.l),
    ) {
        val inset = Modifier.padding(horizontal = Spacing.screen)
        FormField(
            value = form.text,
            onValueChange = { text -> onFormChange { it.copy(text = text) } },
            label = stringResource(R.string.field_word),
            modifier = inset,
            textStyle = WordnoteTextStyles.headwordInput,
            keyboardOptions = englishKeyboard(KeyboardCapitalization.None),
        )
        FormField(
            value = form.ipa,
            onValueChange = { ipa -> onFormChange { it.copy(ipa = ipa) } },
            label = stringResource(R.string.field_phonetic),
            placeholder = stringResource(R.string.field_phonetic_hint),
            modifier = inset,
            textStyle = WordnoteTextStyles.phonetic,
            keyboardOptions = englishKeyboard(KeyboardCapitalization.None),
        )
        form.meanings.forEachIndexed { index, meaning ->
            key(meaning.key) {
                MeaningFields(
                    meaning = meaning,
                    index = index,
                    canRemove = form.meanings.size > 1,
                    showPrimaryWarning = form.text.isNotBlank(),
                    onFormChange = onFormChange,
                    modifier = inset,
                )
            }
        }
        SecondaryButton(
            text = stringResource(R.string.add_meaning),
            onClick = { onFormChange { it.addMeaning() } },
            modifier = inset.fillMaxWidth(),
        )
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            Text(
                text = stringResource(R.string.decks_section),
                style = MaterialTheme.typography.titleMedium,
                modifier = inset.semantics { heading() },
            )
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screen),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                content.decks.forEach { deck ->
                    DeckChip(
                        label = deck.name,
                        selected = deck.id in form.deckIds,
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
        FormField(
            value = form.note,
            onValueChange = { note -> onFormChange { it.copy(note = note) } },
            label = stringResource(R.string.field_note),
            placeholder = stringResource(R.string.field_note_hint),
            modifier = inset,
            singleLine = false,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeaningFields(
    meaning: MeaningForm,
    index: Int,
    canRemove: Boolean,
    showPrimaryWarning: Boolean,
    onFormChange: ((WordForm) -> WordForm) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPrimary = index == 0
    fun update(change: (MeaningForm) -> MeaningForm) {
        onFormChange { it.updateMeaning(meaning.key, change) }
    }
    Column(
        modifier
            .fillMaxWidth()
            .wordnoteCard()
            .padding(Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        Text(
            text = if (isPrimary) {
                stringResource(R.string.primary_meaning)
            } else {
                stringResource(R.string.meaning_number, index + 1)
            },
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        FormField(
            value = meaning.meaningVi,
            onValueChange = { value -> update { it.copy(meaningVi = value) } },
            label = stringResource(R.string.field_vietnamese),
            placeholder = stringResource(R.string.field_vietnamese_hint),
            singleLine = false,
        )
        if (meaning.meaningVi.isBlank()) {
            if (isPrimary && showPrimaryWarning) {
                MissingVietnameseWarning(
                    message = stringResource(
                        if (meaning.definitionEn.isBlank()) {
                            R.string.warning_not_studiable
                        } else {
                            R.string.warning_still_studiable
                        },
                    ),
                )
            } else if (!isPrimary && !meaning.isBlank) {
                MissingMeaningNote(stringResource(R.string.missing_vietnamese), showIcon = false)
            }
        }
        FormField(
            value = meaning.partOfSpeech,
            onValueChange = { value -> update { it.copy(partOfSpeech = value) } },
            label = stringResource(R.string.field_part_of_speech),
            placeholder = stringResource(R.string.field_part_of_speech_hint),
        )
        FormField(
            value = meaning.definitionEn,
            onValueChange = { value -> update { it.copy(definitionEn = value) } },
            label = stringResource(R.string.field_definition),
            placeholder = stringResource(R.string.field_definition_hint),
            singleLine = false,
            keyboardOptions = englishKeyboard(KeyboardCapitalization.Sentences, ImeAction.Default),
        )
        FormField(
            value = meaning.examples,
            onValueChange = { value -> update { it.copy(examples = value) } },
            label = stringResource(R.string.field_examples),
            placeholder = stringResource(R.string.field_examples_hint),
            singleLine = false,
            keyboardOptions = englishKeyboard(KeyboardCapitalization.Sentences, ImeAction.Default),
        )
        if (canRemove) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                if (!isPrimary) {
                    WordnoteTextButton(
                        text = stringResource(R.string.make_primary),
                        onClick = { onFormChange { it.makePrimary(meaning.key) } },
                    )
                }
                WordnoteTextButton(
                    text = stringResource(R.string.remove_meaning),
                    onClick = { onFormChange { it.removeMeaning(meaning.key) } },
                )
            }
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        capitalization = KeyboardCapitalization.Sentences,
        imeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
    ),
) {
    // Local text state: a value echoed back through a Flow arrives late and moves the cursor.
    var text by remember { mutableStateOf(value) }
    WordnoteTextField(
        value = text,
        onValueChange = {
            text = it
            onValueChange(it)
        },
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        singleLine = singleLine,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
    )
}

private fun englishKeyboard(
    capitalization: KeyboardCapitalization,
    imeAction: ImeAction = ImeAction.Next,
) = KeyboardOptions(
    capitalization = capitalization,
    autoCorrectEnabled = false,
    imeAction = imeAction,
)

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
