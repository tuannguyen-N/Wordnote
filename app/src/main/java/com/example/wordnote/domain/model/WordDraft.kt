package com.example.wordnote.domain.model

/**
 * What the user can edit on a word. It carries no progress, so saving cannot reset it (BR-07).
 */
data class WordDraft(
    /** `null` to add a new word. */
    val id: String? = null,
    val text: String,
    val ipa: String = "",
    /** The first one becomes the primary meaning (BR-03). */
    val meanings: List<Meaning> = emptyList(),
    val note: String = "",
    /** The complete set of decks the word should belong to after saving. */
    val deckIds: Set<String> = emptySet(),
)
