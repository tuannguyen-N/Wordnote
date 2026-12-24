package com.example.wordnote.data.repository

import androidx.room.withTransaction
import com.example.wordnote.data.local.DeckEntity
import com.example.wordnote.data.local.DeckWordRow
import com.example.wordnote.data.local.WordDeckEntity
import com.example.wordnote.data.local.WordnoteDatabase
import com.example.wordnote.domain.model.Deck
import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.SaveDeckResult
import com.example.wordnote.domain.model.WordProgress
import com.example.wordnote.domain.model.WordStatus
import com.example.wordnote.domain.repository.DeckRepository
import java.time.Clock
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomDeckRepository @Inject constructor(
    private val database: WordnoteDatabase,
    private val clock: Clock,
) : DeckRepository {
    private val words = database.wordDao()
    private val decks = database.deckDao()

    override fun observeDecks(): Flow<List<DeckSummary>> =
        decks.observeDeckWords().map { rows ->
            rows.toSummaries().sortedWith(compareBy(vietnameseOrder()) { it.deck.name })
        }

    override fun observeDeck(deckId: String): Flow<DeckSummary?> =
        decks.observeDeckWords(deckId).map { it.toSummaries().singleOrNull() }

    override suspend fun createDeck(name: String): SaveDeckResult {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return SaveDeckResult.BlankName
        val now = clock.millis()
        val deck = DeckEntity(UUID.randomUUID().toString(), trimmed, createdAt = now, updatedAt = now)
        decks.insert(deck)
        return SaveDeckResult.Saved(deck.id)
    }

    override suspend fun renameDeck(deckId: String, name: String): SaveDeckResult {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return SaveDeckResult.BlankName
        return database.withTransaction {
            val deck = decks.getLive(deckId) ?: return@withTransaction SaveDeckResult.NotFound
            decks.update(deck.copy(name = trimmed, updatedAt = clock.millis()))
            SaveDeckResult.Saved(deckId)
        }
    }

    // BR-05: only the deck is marked; its words are not touched.
    override suspend fun deleteDeck(deckId: String) = database.withTransaction {
        decks.getLive(deckId)?.let {
            val now = clock.millis()
            decks.update(it.copy(deletedAt = now, updatedAt = now))
        }
        Unit
    }

    override suspend fun addWordsToDeck(deckId: String, wordIds: Set<String>) =
        database.withTransaction {
            if (decks.getLive(deckId) == null) return@withTransaction
            val now = clock.millis()
            for (wordId in wordIds) {
                val word = words.get(wordId)
                if (word == null || word.deletedAt != null) continue
                val old = decks.getMembership(wordId, deckId)
                if (old == null) {
                    val id = UUID.randomUUID().toString()
                    decks.upsertMembership(WordDeckEntity(id, wordId, deckId, now, now))
                } else if (old.deletedAt != null) {
                    decks.upsertMembership(old.copy(deletedAt = null, updatedAt = now))
                }
            }
        }

    override suspend fun removeWordsFromDeck(deckId: String, wordIds: Set<String>) =
        database.withTransaction {
            val now = clock.millis()
            for (wordId in wordIds) {
                val old = decks.getMembership(wordId, deckId)
                if (old != null && old.deletedAt == null) {
                    decks.upsertMembership(old.copy(deletedAt = now, updatedAt = now))
                }
            }
        }

    private fun List<DeckWordRow>.toSummaries(): List<DeckSummary> =
        groupBy { Deck(it.deckId, it.name) }.map { (deck, rows) ->
            val counts = rows.mapNotNull { it.intervalDays }
                .groupingBy { WordProgress(intervalDays = it).status }
                .eachCount()
            DeckSummary(
                deck = deck,
                newCount = counts[WordStatus.NEW] ?: 0,
                learningCount = counts[WordStatus.LEARNING] ?: 0,
                masteredCount = counts[WordStatus.MASTERED] ?: 0,
            )
        }
}
