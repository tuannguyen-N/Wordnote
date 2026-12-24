package com.example.wordnote.data.local

import androidx.room.Embedded
import androidx.room.Relation

/** A word with all its rows, including the deleted meanings and memberships. */
data class WordWithRelations(
    @Embedded val word: WordEntity,
    @Relation(parentColumn = "id", entityColumn = "wordId")
    val meanings: List<MeaningEntity>,
    @Relation(parentColumn = "id", entityColumn = "wordId")
    val progress: WordProgressEntity,
    @Relation(entity = WordDeckEntity::class, parentColumn = "id", entityColumn = "wordId")
    val memberships: List<MembershipWithDeck>,
)

data class MembershipWithDeck(
    @Embedded val membership: WordDeckEntity,
    @Relation(parentColumn = "deckId", entityColumn = "id")
    val deck: DeckEntity,
)

/** One live word of a live deck, or a single row with a `null` interval for an empty deck. */
data class DeckWordRow(
    val deckId: String,
    val name: String,
    val intervalDays: Int?,
)
