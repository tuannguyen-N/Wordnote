package com.example.wordnote.ui.word

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.repository.WordRepository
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

sealed interface WordDetailContent {
    data object Loading : WordDetailContent

    data object LoadFailed : WordDetailContent

    data object NotFound : WordDetailContent

    data class Loaded(val details: WordDetails) : WordDetailContent
}

data class DeletedWord(val id: String, val text: String)

data class WordDetailUiState(
    val content: WordDetailContent = WordDetailContent.Loading,
    val isDeleting: Boolean = false,
    val deleteFailed: Boolean = false,
    val deleted: DeletedWord? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WordDetailViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val wordId: String = checkNotNull(savedStateHandle["wordId"])

    private val attempt = MutableStateFlow(0)
    private val deletion = MutableStateFlow(Deletion())

    private val content = attempt.flatMapLatest {
        wordRepository.observeWord(wordId)
            .map { details ->
                details?.let(WordDetailContent::Loaded) ?: WordDetailContent.NotFound
            }
            .onStart { emit(WordDetailContent.Loading) }
            .catch { emit(WordDetailContent.LoadFailed) }
    }

    val uiState: StateFlow<WordDetailUiState> = combine(content, deletion) { content, deletion ->
        WordDetailUiState(
            // A deleted word is no longer observed, so keep showing it until the screen closes.
            content = deletion.shownWhileDeleting ?: content,
            isDeleting = deletion.shownWhileDeleting != null,
            deleteFailed = deletion.failed,
            deleted = deletion.deleted,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WordDetailUiState(),
    )

    fun retry() {
        attempt.update { it + 1 }
    }

    fun delete() {
        val shown = uiState.value.content as? WordDetailContent.Loaded ?: return
        if (deletion.value.shownWhileDeleting != null) return
        deletion.value = Deletion(shownWhileDeleting = shown)
        viewModelScope.launch {
            try {
                wordRepository.deleteWord(wordId)
                deletion.update {
                    it.copy(deleted = DeletedWord(wordId, shown.details.word.text))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deletion.value = Deletion(failed = true)
            }
        }
    }

    fun onDeletedHandled() {
        deletion.update { it.copy(deleted = null) }
    }

    private data class Deletion(
        val shownWhileDeleting: WordDetailContent? = null,
        val deleted: DeletedWord? = null,
        val failed: Boolean = false,
    )
}
