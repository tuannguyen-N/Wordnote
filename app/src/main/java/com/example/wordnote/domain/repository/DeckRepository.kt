package com.example.wordnote.domain.repository

import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.SaveDeckResult
import kotlinx.coroutines.flow.Flow

/** The words of one deck come from [WordRepository.observeWords] with a `deckId`. */
interface DeckRepository {
    /** Sorted by name. */
    fun observeDecks(): Flow<List<DeckSummary>>

    /** Emits `null` when the deck does not exist or has been deleted. */
    fun observeDeck(deckId: String): Flow<DeckSummary?>

    suspend fun createDeck(name: String): SaveDeckResult

    suspend fun renameDeck(deckId: String, name: String): SaveDeckResult

    /** BR-05: the words in the deck are kept. */
    suspend fun deleteDeck(deckId: String)

    /** Words already in the deck are left as they are. */
    suspend fun addWordsToDeck(deckId: String, wordIds: Set<String>)

    suspend fun removeWordsFromDeck(deckId: String, wordIds: Set<String>)
}
