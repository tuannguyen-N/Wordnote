package com.example.wordnote.ui.vocabulary

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.repository.DeckRepository
import com.example.wordnote.domain.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class VocabularyViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val deckRepository: DeckRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val search = savedStateHandle.getStateFlow(KEY_SEARCH, "")
    private val filterName = savedStateHandle.getStateFlow(KEY_FILTER, VocabularyFilter.All.name)
    private val filter = filterName.map(VocabularyFilter::valueOf)

    private val attempt = MutableStateFlow(0)

    val uiState: StateFlow<VocabularyUiState> = combine(
        search,
        filter,
        attempt.flatMapLatest { observeContent() },
        ::VocabularyUiState,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VocabularyUiState(search.value, VocabularyFilter.valueOf(filterName.value)),
    )

    fun onSearchChange(text: String) {
        savedStateHandle[KEY_SEARCH] = text
    }

    fun onFilterChange(filter: VocabularyFilter) {
        savedStateHandle[KEY_FILTER] = filter.name
    }

    fun retry() {
        attempt.update { it + 1 }
    }

    private fun observeContent(): Flow<VocabularyContent> {
        val results = combine(search, filter, ::Pair).flatMapLatest { (search, filter) ->
            wordRepository.observeWords(filter.toQuery(search))
                .map { words -> Triple(search, filter, words) }
        }
        val anyWord = wordRepository.observeWords().map { it.isNotEmpty() }.distinctUntilChanged()
        return combine(results, anyWord, deckRepository.observeDecks()) { result, any, decks ->
            val (search, filter, words) = result
            val unfiltered = search.isBlank() && filter == VocabularyFilter.All
            VocabularyContent.Loaded(
                decks = decks.map { it.toItem() },
                words = words.map { it.toItem() },
                search = search,
                filter = filter,
                // The two word flows update separately, so `any` can be stale for an unfiltered list.
                hasNoWords = words.isEmpty() && (unfiltered || !any),
            ) as VocabularyContent
        }
            .onStart { emit(VocabularyContent.Loading) }
            .catch { emit(VocabularyContent.Error) }
    }

    private fun Word.toItem() = WordItem(
        id = id,
        text = text,
        status = progress.status,
        vietnameseMeaning = primaryMeaning?.meaningVi?.takeIf { it.isNotBlank() },
        hasEnglishDefinition = primaryMeaning?.definitionEn?.isNotBlank() == true,
    )

    private fun DeckSummary.toItem() = DeckItem(deck.id, deck.name, wordCount)

    private companion object {
        const val KEY_SEARCH = "search"
        const val KEY_FILTER = "filter"
    }
}
