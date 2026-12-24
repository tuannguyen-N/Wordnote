package com.example.wordnote.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Transaction
    @Query("SELECT * FROM words WHERE deletedAt IS NULL ORDER BY createdAt DESC, rowid DESC")
    fun observeAll(): Flow<List<WordWithRelations>>

    @Transaction
    @Query("SELECT * FROM words WHERE id = :wordId AND deletedAt IS NULL")
    fun observe(wordId: String): Flow<WordWithRelations?>

    @Transaction
    @Query("SELECT * FROM words WHERE normalizedText = :normalizedText AND deletedAt IS NULL LIMIT 1")
    suspend fun findByNormalizedText(normalizedText: String): WordWithRelations?

    /** Also returns a deleted word. */
    @Query("SELECT * FROM words WHERE id = :wordId")
    suspend fun get(wordId: String): WordEntity?

    /** BR-01: the live word holding this text, other than [excludedId]. */
    @Query(
        "SELECT id FROM words WHERE normalizedText = :normalizedText AND deletedAt IS NULL " +
            "AND id IS NOT :excludedId LIMIT 1",
    )
    suspend fun findOtherId(normalizedText: String, excludedId: String?): String?

    @Insert
    suspend fun insert(word: WordEntity)

    @Update
    suspend fun update(word: WordEntity)

    @Insert
    suspend fun insertProgress(progress: WordProgressEntity)

    /** Includes deleted meanings. */
    @Query("SELECT * FROM meanings WHERE wordId = :wordId")
    suspend fun getMeanings(wordId: String): List<MeaningEntity>

    @Upsert
    suspend fun upsertMeanings(meanings: List<MeaningEntity>)
}
