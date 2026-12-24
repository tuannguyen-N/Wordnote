package com.example.wordnote.domain.model

sealed interface SaveWordResult {
    data class Saved(val wordId: String) : SaveWordResult

    data class Duplicate(val existingWordId: String) : SaveWordResult

    data object BlankText : SaveWordResult

    data object NotFound : SaveWordResult
}

sealed interface RestoreWordResult {
    data object Restored : RestoreWordResult

    data class Duplicate(val existingWordId: String) : RestoreWordResult

    data object NotFound : RestoreWordResult
}

sealed interface SaveDeckResult {
    data class Saved(val deckId: String) : SaveDeckResult

    data object BlankName : SaveDeckResult

    data object NotFound : SaveDeckResult
}
