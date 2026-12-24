package com.example.wordnote.data.local

import androidx.room.Embedded
import androidx.room.Relation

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

data class DeckWordRow(
    val deckId: String,
    val name: String,
    val intervalDays: Int?,
)
