package com.example.wordnote.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object TodayDestination

@Serializable
data object VocabularyDestination

@Serializable
data object PracticeDestination

@Serializable
data object ReadingDestination

@Serializable
data class DeckDetailDestination(val deckId: String)

@Serializable
data class WordPickerDestination(val deckId: String)

@Serializable
data class WordDetailDestination(val wordId: String)

@Serializable
data class WordEditDestination(
    val wordId: String? = null,
    val prefillText: String? = null,
    val deckId: String? = null,
    val focus: String? = null,
)
