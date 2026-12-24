package com.example.wordnote.domain.model

data class WordDraft(
    val id: String? = null,
    val text: String,
    val ipa: String = "",
    val meanings: List<Meaning> = emptyList(),
    val note: String = "",
    val deckIds: Set<String> = emptySet(),
)
