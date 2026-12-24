package com.example.wordnote.ui.word

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordnote.domain.model.RestoreWordResult
import com.example.wordnote.domain.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UndoFailure { Duplicate, Other }

data class UndoDeleteUiState(
    val deleted: DeletedWord? = null,
    val failure: UndoFailure? = null,
)

@HiltViewModel
class UndoDeleteViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val failure = MutableStateFlow<UndoFailure?>(null)

    val uiState: StateFlow<UndoDeleteUiState> = combine(
        savedStateHandle.getStateFlow<String?>(KEY_ID, null),
        savedStateHandle.getStateFlow(KEY_TEXT, ""),
        failure,
    ) { id, text, failure ->
        UndoDeleteUiState(id?.let { DeletedWord(it, text) }, failure)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UndoDeleteUiState())

    fun onWordDeleted(wordId: String, text: String) {
        failure.value = null
        savedStateHandle[KEY_TEXT] = text
        savedStateHandle[KEY_ID] = wordId
    }

    fun undo(wordId: String) {
        forget(wordId)
        viewModelScope.launch {
            failure.value = try {
                when (wordRepository.restoreWord(wordId)) {
                    RestoreWordResult.Restored -> null
                    is RestoreWordResult.Duplicate -> UndoFailure.Duplicate
                    RestoreWordResult.NotFound -> UndoFailure.Other
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UndoFailure.Other
            }
        }
    }

    fun forget(wordId: String) {
        if (savedStateHandle.get<String>(KEY_ID) == wordId) savedStateHandle[KEY_ID] = null
    }

    fun onFailureShown() {
        failure.value = null
    }

    private companion object {
        const val KEY_ID = "deletedWordId"
        const val KEY_TEXT = "deletedWordText"
    }
}
