package com.example.wordnote.ui.deck

import androidx.annotation.StringRes
import com.example.wordnote.R
import com.example.wordnote.ui.vocabulary.WordItem

enum class PickerFilter(@param:StringRes val labelRes: Int) {
    All(R.string.filter_all),
    InDeck(R.string.filter_in_deck),
    NotInDeck(R.string.filter_not_in_deck);

    fun accepts(inDeck: Boolean) = when (this) {
        All -> true
        InDeck -> inDeck
        NotInDeck -> !inDeck
    }
}

data class PickItem(val word: WordItem, val checked: Boolean)

sealed interface WordPickerContent {
    data object Loading : WordPickerContent

    data object LoadFailed : WordPickerContent

    data object NotFound : WordPickerContent

    data class Loaded(
        val deckName: String,
        val rows: List<PickItem>,
        val hasNoWords: Boolean,
        val toAdd: Set<String> = emptySet(),
        val toRemove: Set<String> = emptySet(),
    ) : WordPickerContent {
        val hasChanges: Boolean get() = toAdd.isNotEmpty() || toRemove.isNotEmpty()
    }
}

data class WordPickerUiState(
    val search: String = "",
    val filter: PickerFilter = PickerFilter.All,
    val content: WordPickerContent = WordPickerContent.Loading,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
    val isConfirmingDiscard: Boolean = false,
    val isDone: Boolean = false,
)
