package com.example.wordnote.ui.deck

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordnote.domain.model.WordQuery
import com.example.wordnote.domain.repository.DeckRepository
import com.example.wordnote.domain.repository.WordRepository
import com.example.wordnote.ui.vocabulary.toItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DeckDetailViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val deckRepository: DeckRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val deckId: String = checkNotNull(savedStateHandle["deckId"])

    private val attempt = MutableStateFlow(0)
    private val status = MutableStateFlow(Status())
    private val rename = DeckNameController(
        scope = viewModelScope,
        save = { name -> deckRepository.renameDeck(deckId, name) },
    )

    private val content = attempt.flatMapLatest {
        combine(
            deckRepository.observeDeck(deckId),
            wordRepository.observeWords(WordQuery(deckId = deckId)),
        ) { summary, words ->
            if (summary == null) {
                DeckDetailContent.NotFound
            } else {
                DeckDetailContent.Loaded(
                    deckId = summary.deck.id,
                    name = summary.deck.name,
                    newCount = summary.newCount,
                    learningCount = summary.learningCount,
                    masteredCount = summary.masteredCount,
                    words = words.map { it.toItem() },
                )
            }
        }
            .onStart { emit(DeckDetailContent.Loading) }
            .catch { emit(DeckDetailContent.LoadFailed) }
    }

    val uiState: StateFlow<DeckDetailUiState> = combine(
        content,
        status,
        rename.state,
    ) { content, status, rename ->
        DeckDetailUiState(
            content = status.shownWhileDeleting ?: content,
            dialog = status.dialog,
            rename = rename,
            isDeleting = status.shownWhileDeleting != null,
            error = status.error,
            isDeleted = status.isDeleted,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DeckDetailUiState(),
    )

    fun retry() {
        attempt.update { it + 1 }
    }

    fun onRename() = rename.open()

    fun onConfirmRename(name: String) = rename.confirm(name)

    fun onDismissRename() = rename.dismiss()

    fun onAskDelete() {
        status.update { it.copy(dialog = DeckDialog.Delete, error = null) }
    }

    fun onAskRemove(wordId: String, word: String) {
        status.update { it.copy(dialog = DeckDialog.RemoveWord(wordId, word), error = null) }
    }

    fun onDismissDialog() {
        status.update { it.copy(dialog = null) }
    }

    fun onConfirmDelete() {
        if (status.value.dialog != DeckDialog.Delete) return
        val shown = uiState.value.content
        status.update { Status(shownWhileDeleting = shown) }
        viewModelScope.launch {
            try {
                deckRepository.deleteDeck(deckId)
                status.update { it.copy(isDeleted = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status.value = Status(error = DeckError.DeleteFailed)
            }
        }
    }

    fun onConfirmRemove() {
        val dialog = status.value.dialog as? DeckDialog.RemoveWord ?: return
        status.update { it.copy(dialog = null) }
        viewModelScope.launch {
            try {
                deckRepository.changeDeckWords(deckId, remove = setOf(dialog.wordId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status.update { it.copy(error = DeckError.RemoveFailed) }
            }
        }
    }

    fun onDeletedHandled() {
        status.update { it.copy(isDeleted = false) }
    }

    private data class Status(
        val dialog: DeckDialog? = null,
        val shownWhileDeleting: DeckDetailContent? = null,
        val isDeleted: Boolean = false,
        val error: DeckError? = null,
    )
}
