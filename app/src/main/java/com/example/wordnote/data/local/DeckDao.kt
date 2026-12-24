package com.example.wordnote.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

private const val DECK_WORDS = """
    SELECT d.id AS deckId, d.name AS name, live.intervalDays AS intervalDays
    FROM decks d
    LEFT JOIN (
        SELECT wd.deckId, p.intervalDays
        FROM word_decks wd
        JOIN words w ON w.id = wd.wordId AND w.deletedAt IS NULL
        JOIN word_progress p ON p.wordId = w.id
        WHERE wd.deletedAt IS NULL
    ) live ON live.deckId = d.id
    WHERE d.deletedAt IS NULL
"""

@Dao
interface DeckDao {
    @Query(DECK_WORDS)
    fun observeDeckWords(): Flow<List<DeckWordRow>>

    @Query("$DECK_WORDS AND d.id = :deckId")
    fun observeDeckWords(deckId: String): Flow<List<DeckWordRow>>

    @Query("SELECT * FROM decks WHERE id = :deckId AND deletedAt IS NULL")
    suspend fun getLive(deckId: String): DeckEntity?

    @Insert
    suspend fun insert(deck: DeckEntity)

    @Update
    suspend fun update(deck: DeckEntity)

    /** Includes removed memberships. */
    @Query("SELECT * FROM word_decks WHERE wordId = :wordId")
    suspend fun getMembershipsOfWord(wordId: String): List<WordDeckEntity>

    /** Includes a removed membership. */
    @Query("SELECT * FROM word_decks WHERE wordId = :wordId AND deckId = :deckId")
    suspend fun getMembership(wordId: String, deckId: String): WordDeckEntity?

    @Upsert
    suspend fun upsertMembership(membership: WordDeckEntity)
}
