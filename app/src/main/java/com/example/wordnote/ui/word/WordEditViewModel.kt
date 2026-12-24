package com.example.wordnote.ui.word

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordnote.domain.model.SaveWordResult
import com.example.wordnote.domain.repository.DeckRepository
import com.example.wordnote.domain.repository.WordRepository
import com.example.wordnote.ui.deck.DeckNameController
import com.example.wordnote.ui.vocabulary.toItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@HiltViewModel
class WordEditViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val deckRepository: DeckRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val wordId: String? = savedStateHandle["wordId"]
    private val focus = savedStateHandle.get<String>("focus")?.let(WordEditFocus::valueOf)

    private val status = MutableStateFlow(Status())
    private var closed = false

    private val decks = deckRepository.observeDecks()
        .map { decks -> decks.map { DeckOption(it.deck.id, it.deck.name) } }
        .onStart { emit(emptyList()) }
        .catch { emit(emptyList()) }

    private val newDeck = DeckNameController(
        scope = viewModelScope,
        save = deckRepository::createDeck,
        onSaved = { deckId -> onFormChange { it.toggleDeck(deckId, true) } },
    )

    private val sections = combine(
        savedStateHandle.getStateFlow<String?>(KEY_OPEN_MEANING, null),
        savedStateHandle.getStateFlow(KEY_EXAMPLES_OPEN, false),
        savedStateHandle.getStateFlow(KEY_FOCUS_HANDLED, false),
        ::Sections,
    )

    val uiState: StateFlow<WordEditUiState> = combine(
        savedStateHandle.getStateFlow<String?>(KEY_FORM, null),
        status,
        decks,
        newDeck.state,
        sections,
    ) { json, status, decks, newDeck, sections ->
        val form = json?.let { Json.decodeFromString<WordForm>(it) }
        WordEditUiState(
            isEditing = wordId != null,
            content = if (form != null) {
                WordEditContent.Editing(
                    form = form,
                    decks = decks,
                    openMeaningKey = form.meanings.find { it.key == sections.openMeaningKey }?.key
                        ?: form.primary.key,
                    examplesOpen = sections.examplesOpen,
                    focus = focus.takeUnless { sections.focusHandled },
                )
            } else {
                status.loadFailure ?: WordEditContent.Loading
            },
            hasChanges = hasChanges(),
            isSaving = status.isSaving,
            saveError = status.saveError,
            dialog = status.dialog,
            exit = status.exit,
            newDeck = newDeck,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WordEditUiState(isEditing = wordId != null),
    )

    init {
        if (read(KEY_FORM) == null) load()
    }

    fun retry() {
        status.update { it.copy(loadFailure = null) }
        load()
    }

    fun onFormChange(change: (WordForm) -> WordForm) {
        val form = read(KEY_FORM) ?: return
        if (savedStateHandle.get<String>(KEY_OPEN_MEANING) == null) {
            savedStateHandle[KEY_OPEN_MEANING] = form.primary.key
        }
        status.update { it.copy(saveError = null) }
        write(KEY_FORM, change(form))
    }

    fun onOpenMeaning(key: String) {
        savedStateHandle[KEY_OPEN_MEANING] = key
        savedStateHandle[KEY_EXAMPLES_OPEN] = false
    }

    fun onAddMeaning() {
        onFormChange { it.addMeaning() }
        read(KEY_FORM)?.let { onOpenMeaning(it.meanings.last().key) }
    }

    fun onRemoveMeaning(key: String) {
        val before = read(KEY_FORM) ?: return
        val index = before.meanings.indexOfFirst { it.key == key }
        if (index < 0 || before.meanings.size == 1) return
        onFormChange { it.removeMeaning(key) }
        read(KEY_FORM)?.let {
            onOpenMeaning(it.meanings[(index - 1).coerceAtLeast(0)].key)
        }
    }

    fun onToggleExamples() {
        savedStateHandle[KEY_EXAMPLES_OPEN] =
            savedStateHandle.get<Boolean>(KEY_EXAMPLES_OPEN) != true
    }

    fun onFocusHandled() {
        savedStateHandle[KEY_FOCUS_HANDLED] = true
    }

    fun onNewDeck() = newDeck.open()

    fun onConfirmDeck(name: String) = newDeck.confirm(name)

    fun onDismissDeck() = newDeck.dismiss()

    fun onClose() {
        if (status.value.isSaving) return
        if (hasChanges()) {
            status.update { it.copy(dialog = WordEditDialog.Discard) }
        } else {
            close(WordEditExit.Close)
        }
    }

    fun onDiscard() = close(WordEditExit.Close)

    fun onDismissDialog() {
        status.update { it.copy(dialog = null) }
    }

    fun onOpenExisting(existingWordId: String) = close(WordEditExit.OpenExisting(existingWordId))

    fun onExitHandled() {
        status.update { it.copy(exit = null) }
    }

    fun onSave() {
        val form = read(KEY_FORM) ?: return
        if (closed || status.value.isSaving || form.text.isBlank()) return
        status.update { it.copy(isSaving = true, saveError = null) }
        viewModelScope.launch {
            val result = try {
                wordRepository.saveWord(form.toDraft(wordId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            when (result) {
                is SaveWordResult.Saved -> close(WordEditExit.Close)
                is SaveWordResult.Duplicate -> showDuplicate(result.existingWordId, form.text.trim())

                SaveWordResult.BlankText -> status.update { it.copy(isSaving = false) }
                SaveWordResult.NotFound -> fail(SaveError.WordGone)
                null -> fail(SaveError.Failed)
            }
        }
    }

    private suspend fun showDuplicate(existingWordId: String, word: String) {
        val saved = try {
            wordRepository.observeWord(existingWordId).first()?.word?.toItem()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        status.update {
            it.copy(
                isSaving = false,
                dialog = WordEditDialog.Duplicate(existingWordId, word, saved),
            )
        }
    }

    private fun fail(error: SaveError) {
        status.update { it.copy(isSaving = false, saveError = error) }
    }

    private fun close(exit: WordEditExit) {
        if (closed) return
        closed = true
        status.update { it.copy(dialog = null, exit = exit) }
    }

    private fun load() {
        if (wordId == null) {
            start(
                WordForm(
                    text = savedStateHandle["prefillText"] ?: "",
                    deckIds = setOfNotNull(savedStateHandle.get<String>("deckId")),
                ),
            )
            return
        }
        viewModelScope.launch {
            try {
                val details = wordRepository.observeWord(wordId).first()
                if (details == null) {
                    status.update { it.copy(loadFailure = WordEditContent.NotFound) }
                } else {
                    start(details.toForm())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status.update { it.copy(loadFailure = WordEditContent.LoadFailed) }
            }
        }
    }

    private fun start(form: WordForm) {
        write(KEY_ORIGINAL, form)
        write(KEY_FORM, form)
    }

    private fun hasChanges(): Boolean {
        val form = read(KEY_FORM) ?: return false
        val original = read(KEY_ORIGINAL) ?: return false
        return form.differsFrom(original)
    }

    private fun read(key: String): WordForm? =
        savedStateHandle.get<String>(key)?.let { Json.decodeFromString<WordForm>(it) }

    private fun write(key: String, form: WordForm) {
        savedStateHandle[key] = Json.encodeToString(form)
    }

    private data class Sections(
        val openMeaningKey: String?,
        val examplesOpen: Boolean,
        val focusHandled: Boolean,
    )

    private data class Status(
        val loadFailure: WordEditContent? = null,
        val isSaving: Boolean = false,
        val saveError: SaveError? = null,
        val dialog: WordEditDialog? = null,
        val exit: WordEditExit? = null,
    )

    private companion object {
        const val KEY_FORM = "form"
        const val KEY_ORIGINAL = "original"
        const val KEY_OPEN_MEANING = "openMeaning"
        const val KEY_EXAMPLES_OPEN = "examplesOpen"
        const val KEY_FOCUS_HANDLED = "focusHandled"
    }
}
