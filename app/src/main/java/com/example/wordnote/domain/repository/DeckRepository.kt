package com.example.wordnote.domain.repository

import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.SaveDeckResult
import kotlinx.coroutines.flow.Flow

interface DeckRepository {
    fun observeDecks(): Flow<List<DeckSummary>>

    fun observeDeck(deckId: String): Flow<DeckSummary?>

    suspend fun createDeck(name: String): SaveDeckResult

    suspend fun renameDeck(deckId: String, name: String): SaveDeckResult

    suspend fun deleteDeck(deckId: String)

    suspend fun changeDeckWords(
        deckId: String,
        add: Set<String> = emptySet(),
        remove: Set<String> = emptySet(),
    )
}
