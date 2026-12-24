package com.example.wordnote.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Every table carries the sync columns of spec section 6: rows are marked with deletedAt,
// never removed. Times are epoch milliseconds.

/**
 * [normalizedText] is deliberately not a unique index: a deleted word keeps its row, and the
 * same word must be addable again. The repository checks BR-01 inside its transactions.
 */
@Entity(tableName = "words", indices = [Index("normalizedText")])
data class WordEntity(
    @PrimaryKey val id: String,
    val text: String,
    val normalizedText: String,
    val ipa: String,
    val note: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(
    tableName = "meanings",
    foreignKeys = [ForeignKey(WordEntity::class, parentColumns = ["id"], childColumns = ["wordId"])],
    indices = [Index("wordId")],
)
data class MeaningEntity(
    @PrimaryKey val id: String,
    val wordId: String,
    /** BR-03: the meaning with the lowest position is the primary one. */
    val position: Int,
    val partOfSpeech: String,
    val meaningVi: String,
    val definitionEn: String,
    /** A JSON array of strings. */
    val examples: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(
    tableName = "word_progress",
    foreignKeys = [ForeignKey(WordEntity::class, parentColumns = ["id"], childColumns = ["wordId"])],
    indices = [Index("wordId", unique = true)],
)
data class WordProgressEntity(
    @PrimaryKey val id: String,
    val wordId: String,
    val intervalDays: Int,
    /** `LocalDate.toEpochDay()`. */
    val dueDate: Long?,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(tableName = "decks")
data class DeckEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

/** A word's membership of a deck. One row per pair, revived when the word is added again. */
@Entity(
    tableName = "word_decks",
    foreignKeys = [
        ForeignKey(WordEntity::class, parentColumns = ["id"], childColumns = ["wordId"]),
        ForeignKey(DeckEntity::class, parentColumns = ["id"], childColumns = ["deckId"]),
    ],
    indices = [Index("wordId", "deckId", unique = true), Index("deckId")],
)
data class WordDeckEntity(
    @PrimaryKey val id: String,
    val wordId: String,
    val deckId: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)
