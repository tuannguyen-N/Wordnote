package com.example.wordnote.ui.deck

import com.example.wordnote.domain.model.SaveDeckResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DeckNameState(val isSaving: Boolean = false, val failed: Boolean = false)

class DeckNameController(
    private val scope: CoroutineScope,
    private val save: suspend (name: String) -> SaveDeckResult,
    private val onSaved: (deckId: String) -> Unit = {},
) {
    private val mutableState = MutableStateFlow<DeckNameState?>(null)
    val state: StateFlow<DeckNameState?> = mutableState.asStateFlow()

    fun open() {
        mutableState.value = DeckNameState()
    }

    fun dismiss() {
        if (mutableState.value?.isSaving != true) mutableState.value = null
    }

    fun confirm(name: String) {
        val current = mutableState.value ?: return
        if (current.isSaving || name.isBlank()) return
        mutableState.value = DeckNameState(isSaving = true)
        scope.launch {
            val result = try {
                save(name)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            if (result is SaveDeckResult.Saved) {
                onSaved(result.deckId)
                mutableState.value = null
            } else {
                mutableState.value = DeckNameState(failed = true)
            }
        }
    }
}
