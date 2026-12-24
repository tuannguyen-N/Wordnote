package com.example.wordnote.domain.model

data class Deck(
    val id: String,
    val name: String,
)

/** A deck with its number of words by status. */
data class DeckSummary(
    val deck: Deck,
    val newCount: Int = 0,
    val learningCount: Int = 0,
    val masteredCount: Int = 0,
) {
    val wordCount: Int get() = newCount + learningCount + masteredCount
}
