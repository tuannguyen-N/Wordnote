package com.example.wordnote.domain.model

/** F-05. All conditions that are set must hold. The default returns every word. */
data class WordQuery(
    /** Matches the word, its Vietnamese meanings or its English definitions. Blank matches all. */
    val search: String = "",
    val deckId: String? = null,
    val status: WordStatus? = null,
    val gap: MeaningGap? = null,
)
