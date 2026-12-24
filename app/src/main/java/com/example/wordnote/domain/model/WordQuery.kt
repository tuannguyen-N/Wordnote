package com.example.wordnote.domain.model

data class WordQuery(
    val search: String = "",
    val deckId: String? = null,
    val status: WordStatus? = null,
    val gap: MeaningGap? = null,
)
