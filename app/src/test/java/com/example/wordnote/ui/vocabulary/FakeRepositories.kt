package com.example.wordnote.ui.vocabulary

import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.RestoreWordResult
import com.example.wordnote.domain.model.SaveDeckResult
import com.example.wordnote.domain.model.SaveWordResult
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.model.WordDraft
import com.example.wordnote.domain.model.WordQuery
import com.example.wordnote.domain.repository.DeckRepository
import com.example.wordnote.domain.repository.WordRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FakeWordRepository : WordRepository {
    val words = MutableStateFlow(emptyList<Word>())
    var failing = false
    var lastQuery: WordQuery? = null

    val details = MutableStateFlow(emptyMap<String, WordDetails>())
    val drafts = mutableListOf<WordDraft>()
    var saveResult: SaveWordResult = SaveWordResult.Saved("new")
    var saveGate: CompletableDeferred<Unit>? = null
    val deletedIds = mutableListOf<String>()
    val restoredIds = mutableListOf<String>()
    var restoreResult: RestoreWordResult = RestoreWordResult.Restored

    override fun observeWords(query: WordQuery): Flow<List<Word>> {
        if (failing) return flow { error("database") }
        if (query != WordQuery()) lastQuery = query
        return words.map { all ->
            all.filter { word ->
                word.text.contains(query.search.trim(), ignoreCase = true) &&
                    (query.status == null || word.progress.status == query.status) &&
                    (query.gap == null || word.matches(query.gap!!))
            }
        }
    }

    override fun observeWord(wordId: String): Flow<WordDetails?> =
        if (failing) flow { error("database") } else details.map { it[wordId] }

    override suspend fun findWordByText(text: String): Word? = error("unused")

    override suspend fun saveWord(draft: WordDraft): SaveWordResult {
        drafts += draft
        saveGate?.await()
        if (failing) error("database")
        return saveResult
    }

    override suspend fun deleteWord(wordId: String) {
        if (failing) error("database")
        deletedIds += wordId
        details.value -= wordId
    }

    override suspend fun restoreWord(wordId: String): RestoreWordResult {
        restoredIds += wordId
        if (failing) error("database")
        return restoreResult
    }
}

class FakeDeckRepository : DeckRepository {
    val decks = MutableStateFlow(emptyList<DeckSummary>())

    var failing = false

    override fun observeDecks(): Flow<List<DeckSummary>> =
        if (failing) flow { error("database") } else decks

    override fun observeDeck(deckId: String): Flow<DeckSummary?> = error("unused")

    override suspend fun createDeck(name: String): SaveDeckResult = error("unused")

    override suspend fun renameDeck(deckId: String, name: String): SaveDeckResult = error("unused")

    override suspend fun deleteDeck(deckId: String) = error("unused")

    override suspend fun addWordsToDeck(deckId: String, wordIds: Set<String>) = error("unused")

    override suspend fun removeWordsFromDeck(deckId: String, wordIds: Set<String>) =
        error("unused")
}
