package com.example.wordnote.domain.model

sealed interface SaveWordResult {
    data class Saved(val wordId: String) : SaveWordResult

    /** BR-01: another word has the same normalised text. Nothing was written. */
    data class Duplicate(val existingWordId: String) : SaveWordResult

    data object BlankText : SaveWordResult

    /** The word being edited no longer exists. */
    data object NotFound : SaveWordResult
}

sealed interface RestoreWordResult {
    data object Restored : RestoreWordResult

    /** BR-01: the same word was added again after the deletion. Nothing was restored. */
    data class Duplicate(val existingWordId: String) : RestoreWordResult

    data object NotFound : RestoreWordResult
}

sealed interface SaveDeckResult {
    data class Saved(val deckId: String) : SaveDeckResult

    data object BlankName : SaveDeckResult

    /** The deck being renamed no longer exists. */
    data object NotFound : SaveDeckResult
}
