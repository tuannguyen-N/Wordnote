package com.example.wordnote.ui.deck

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.Word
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WordPickerViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val deckRepository: DeckRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val deckId: String = checkNotNull(savedStateHandle["deckId"])

    private val search = savedStateHandle.getStateFlow(KEY_SEARCH, "")
    private val filter = savedStateHandle.getStateFlow(KEY_FILTER, PickerFilter.All.name)
        .map(PickerFilter::valueOf)
    private val added = savedStateHandle.getStateFlow(KEY_ADDED, emptyList<String>())
    private val removed = savedStateHandle.getStateFlow(KEY_REMOVED, emptyList<String>())
    private val attempt = MutableStateFlow(0)
    private val status = MutableStateFlow(Status())
    private var closed = false

    private val content = attempt.flatMapLatest {
        val source = combine(
            deckRepository.observeDeck(deckId),
            wordRepository.observeWords(),
            wordRepository.observeWords(WordQuery(deckId = deckId)),
        ) { deck, all, members -> Source(deck, all, members.map { it.id }.toSet()) }
        combine(source, search, filter, added, removed, ::toContent)
            .onStart { emit(WordPickerContent.Loading) }
            .catch { emit(WordPickerContent.LoadFailed) }
    }

    val uiState: StateFlow<WordPickerUiState> = combine(
        search,
        filter,
        content,
        status,
    ) { search, filter, content, status ->
        WordPickerUiState(
            search = search,
            filter = filter,
            content = content,
            isSaving = status.isSaving,
            saveFailed = status.saveFailed,
            isConfirmingDiscard = status.isConfirmingDiscard,
            isDone = status.isDone,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WordPickerUiState(search = search.value),
    )

    private val loaded get() = uiState.value.content as? WordPickerContent.Loaded

    fun onSearchChange(text: String) {
        savedStateHandle[KEY_SEARCH] = text
    }

    fun onFilterChange(filter: PickerFilter) {
        savedStateHandle[KEY_FILTER] = filter.name
    }

    fun onCheckedChange(wordId: String, checked: Boolean) {
        if (closed || status.value.isSaving) return
        status.update { it.copy(saveFailed = false) }
        setPending(KEY_ADDED, added.value, wordId, checked)
        setPending(KEY_REMOVED, removed.value, wordId, !checked)
    }

    fun retry() {
        attempt.update { it + 1 }
    }

    fun onSave() {
        val changes = loaded ?: return
        if (closed || status.value.isSaving || !changes.hasChanges) return
        status.value = Status(isSaving = true)
        viewModelScope.launch {
            try {
                deckRepository.changeDeckWords(deckId, changes.toAdd, changes.toRemove)
                close()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status.value = Status(saveFailed = true)
            }
        }
    }

    fun onClose() {
        if (status.value.isSaving) return
        if (loaded?.hasChanges == true) {
            status.update { it.copy(isConfirmingDiscard = true) }
        } else {
            close()
        }
    }

    fun onDiscard() = close()

    fun onKeepEditing() {
        status.update { it.copy(isConfirmingDiscard = false) }
    }

    fun onDoneHandled() {
        status.update { it.copy(isDone = false) }
    }

    private fun close() {
        if (closed) return
        closed = true
        status.update { it.copy(isConfirmingDiscard = false, isDone = true) }
    }

    private fun setPending(key: String, ids: List<String>, wordId: String, pending: Boolean) {
        val others = ids - wordId
        savedStateHandle[key] = ArrayList(if (pending) others + wordId else others)
    }

    private fun toContent(
        source: Source,
        search: String,
        filter: PickerFilter,
        added: List<String>,
        removed: List<String>,
    ): WordPickerContent {
        val deck = source.deck ?: return WordPickerContent.NotFound
        val saved = source.words.map { it.id }.toSet()
        val toAdd = added.filter { it in saved && it !in source.memberIds }.toSet()
        val toRemove = removed.filter { it in saved && it in source.memberIds }.toSet()
        val rows = source.words
            .filter { filter.accepts(it.id in source.memberIds) && it.matchesSearch(search) }
            .map {
                val checked = it.id in toAdd || (it.id in source.memberIds && it.id !in toRemove)
                PickItem(it.toItem(), checked)
            }
        return WordPickerContent.Loaded(
            deckName = deck.deck.name,
            rows = rows,
            hasNoWords = source.words.isEmpty(),
            toAdd = toAdd,
            toRemove = toRemove,
        )
    }

    private data class Source(
        val deck: DeckSummary?,
        val words: List<Word>,
        val memberIds: Set<String>,
    )

    private data class Status(
        val isSaving: Boolean = false,
        val saveFailed: Boolean = false,
        val isConfirmingDiscard: Boolean = false,
        val isDone: Boolean = false,
    )

    private companion object {
        const val KEY_SEARCH = "search"
        const val KEY_FILTER = "filter"
        const val KEY_ADDED = "added"
        const val KEY_REMOVED = "removed"
    }
}
