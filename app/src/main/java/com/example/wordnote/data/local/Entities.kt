package com.example.wordnote.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// normalizedText is not unique in the index: deleted words keep their rows and can be added again.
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
    val position: Int,
    val partOfSpeech: String,
    val meaningVi: String,
    val definitionEn: String,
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
