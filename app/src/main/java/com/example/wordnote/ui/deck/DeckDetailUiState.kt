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

data class DeckDetailUiState(
    val content: DeckDetailContent = DeckDetailContent.Loading,
    val isConfirmingDelete: Boolean = false,
    val rename: DeckNameState? = null,
    val isDeleting: Boolean = false,
    val deleteFailed: Boolean = false,
    val isDeleted: Boolean = false,
)
