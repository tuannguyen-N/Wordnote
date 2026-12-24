package com.example.wordnote.ui.deck

import com.example.wordnote.ui.vocabulary.WordItem

sealed interface DeckDetailContent {
    data object Loading : DeckDetailContent

    data object LoadFailed : DeckDetailContent

    data object NotFound : DeckDetailContent

    data class Loaded(
        val deckId: String,
        val name: String,
        val newCount: Int,
        val learningCount: Int,
        val masteredCount: Int,
        val words: List<WordItem>,
    ) : DeckDetailContent
}

sealed interface DeckDialog {
    data object Delete : DeckDialog

    data class RemoveWord(val wordId: String, val word: String) : DeckDialog
}

enum class DeckError { DeleteFailed, RemoveFailed }

data class DeckDetailUiState(
    val content: DeckDetailContent = DeckDetailContent.Loading,
    val dialog: DeckDialog? = null,
    val rename: DeckNameState? = null,
    val isDeleting: Boolean = false,
    val error: DeckError? = null,
    val isDeleted: Boolean = false,
)
