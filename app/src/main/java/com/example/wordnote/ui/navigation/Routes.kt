package com.example.wordnote.ui.navigation

import kotlinx.serialization.Serializable

/** S-02, root of the Today tab. */
@Serializable
data object TodayRoute

/** S-03, root of the Vocabulary tab. */
@Serializable
data object VocabularyRoute

/** S-08, root of the Practice tab. */
@Serializable
data object PracticeRoute

/** S-12, root of the Reading tab. */
@Serializable
data object ReadingRoute

/** S-04. */
@Serializable
data class DeckDetailRoute(val deckId: String)

/** S-05. */
@Serializable
data class WordDetailRoute(val wordId: String)

/**
 * S-06. With a `wordId` it edits that word. Without one it adds a word, optionally starting from
 * `prefillText` (a search that found nothing) and with `deckId` already selected.
 */
@Serializable
data class WordEditRoute(
    val wordId: String? = null,
    val prefillText: String? = null,
    val deckId: String? = null,
)
