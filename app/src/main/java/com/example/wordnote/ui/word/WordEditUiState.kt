package com.example.wordnote.ui.word

import com.example.wordnote.ui.deck.DeckNameState
import com.example.wordnote.ui.vocabulary.WordItem

data class DeckOption(val id: String, val name: String)

sealed interface WordEditContent {
    data object Loading : WordEditContent

    data object LoadFailed : WordEditContent

    data object NotFound : WordEditContent

    data class Editing(
        val form: WordForm,
        val decks: List<DeckOption>,
        val openMeaningKey: String = form.primary.key,
        val examplesOpen: Boolean = false,
        val focus: WordEditFocus? = null,
    ) : WordEditContent
}

sealed interface WordEditDialog {
    data object Discard : WordEditDialog

    data class Duplicate(
        val existingWordId: String,
        val word: String,
        val saved: WordItem? = null,
    ) : WordEditDialog
}

enum class SaveError { Failed, WordGone }

sealed interface WordEditExit {
    data object Close : WordEditExit

    data class OpenExisting(val wordId: String) : WordEditExit
}

data class WordEditUiState(
    val isEditing: Boolean = false,
    val content: WordEditContent = WordEditContent.Loading,
    val hasChanges: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: SaveError? = null,
    val dialog: WordEditDialog? = null,
    val exit: WordEditExit? = null,
    val newDeck: DeckNameState? = null,
) {
    val canSave: Boolean
        get() = !isSaving && content is WordEditContent.Editing && content.form.text.isNotBlank()
}
