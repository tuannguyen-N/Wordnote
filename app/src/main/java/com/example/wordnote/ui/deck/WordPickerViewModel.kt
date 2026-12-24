package com.example.wordnote.ui.deck

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordnote.domain.model.WordQuery
import com.example.wordnote.domain.repository.DeckRepository
import com.example.wordnote.domain.repository.WordRepository
import com.example.wordnote.ui.vocabulary.WordItem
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

sealed interface WordPickerContent {
    data object Loading : WordPickerContent

    data object LoadFailed : WordPickerContent

    data class Loaded(val words: List<WordItem>, val nothingToAdd: Boolean) : WordPickerContent
}

data class WordPickerUiState(
    val search: String = "",
    val content: WordPickerContent = WordPickerContent.Loading,
    val selectedIds: Set<String> = emptySet(),
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
    val isDone: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WordPickerViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val deckRepository: DeckRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val deckId: String = checkNotNull(savedStateHandle["deckId"])

    private val search = savedStateHandle.getStateFlow(KEY_SEARCH, "")
    private val selected = savedStateHandle.getStateFlow(KEY_SELECTED, emptyList<String>())
    private val attempt = MutableStateFlow(0)
    private val status = MutableStateFlow(Status())

    private val content = attempt.flatMapLatest {
        combine(
            wordRepository.observeWords(),
            wordRepository.observeWords(WordQuery(deckId = deckId)),
            search,
        ) { all, inDeck, search ->
            val taken = inDeck.map { it.id }.toSet()
            val candidates = all.filterNot { it.id in taken }
            WordPickerContent.Loaded(
                words = candidates.filter { it.matchesSearch(search) }.map { it.toItem() },
                nothingToAdd = candidates.isEmpty(),
            ) as WordPickerContent
        }
            .onStart { emit(WordPickerContent.Loading) }
            .catch { emit(WordPickerContent.LoadFailed) }
    }

    val uiState: StateFlow<WordPickerUiState> = combine(
        search,
        content,
        selected,
        status,
    ) { search, content, selected, status ->
        WordPickerUiState(
            search = search,
            content = content,
            selectedIds = selected.toSet(),
            isSaving = status.isSaving,
            saveFailed = status.failed,
            isDone = status.isDone,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WordPickerUiState(search = search.value),
    )

    fun onSearchChange(text: String) {
        savedStateHandle[KEY_SEARCH] = text
    }

    fun onSelectedChange(wordId: String, isSelected: Boolean) {
        val others = selected.value - wordId
        savedStateHandle[KEY_SELECTED] = ArrayList(if (isSelected) others + wordId else others)
    }

    fun retry() {
        attempt.update { it + 1 }
    }

    fun onConfirm() {
        val wordIds = selected.value.toSet()
        if (wordIds.isEmpty() || status.value.isSaving) return
        status.value = Status(isSaving = true)
        viewModelScope.launch {
            try {
                deckRepository.changeDeckWords(deckId, add = wordIds)
                status.value = Status(isSaving = true, isDone = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status.value = Status(failed = true)
            }
        }
    }

    fun onDoneHandled() {
        status.update { it.copy(isDone = false) }
    }

    private data class Status(
        val isSaving: Boolean = false,
        val failed: Boolean = false,
        val isDone: Boolean = false,
    )

    private companion object {
        const val KEY_SEARCH = "search"
        const val KEY_SELECTED = "selected"
    }
}
