package com.example.wordnote.ui.vocabulary

import com.example.wordnote.domain.model.Deck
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FakeWordRepository : WordRepository {
    val words = MutableStateFlow(emptyList<Word>())
    var failing = false
    var lastQuery: WordQuery? = null

    val deckMembers = MutableStateFlow(emptyMap<String, Set<String>>())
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
        return combine(words, deckMembers) { all, members ->
            all.filter { word ->
                (query.deckId == null || word.id in members[query.deckId].orEmpty()) &&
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
    var gate: CompletableDeferred<Unit>? = null
    val calls = mutableListOf<String>()

    override fun observeDecks(): Flow<List<DeckSummary>> = decks

    override fun observeDeck(deckId: String): Flow<DeckSummary?> =
        decks.map { all -> all.find { it.deck.id == deckId } }

    override suspend fun createDeck(name: String): SaveDeckResult {
        record("create $name")
        val id = "deck-${decks.value.size + 1}"
        decks.value += DeckSummary(Deck(id, name.trim()))
        return SaveDeckResult.Saved(id)
    }

    override suspend fun renameDeck(deckId: String, name: String): SaveDeckResult {
        record("rename $deckId $name")
        decks.value = decks.value.map {
            if (it.deck.id == deckId) it.copy(deck = Deck(deckId, name.trim())) else it
        }
        return SaveDeckResult.Saved(deckId)
    }

    override suspend fun deleteDeck(deckId: String) {
        record("delete $deckId")
        decks.value = decks.value.filterNot { it.deck.id == deckId }
    }

    override suspend fun addWordsToDeck(deckId: String, wordIds: Set<String>) =
        record("add $deckId ${wordIds.sorted()}")

    override suspend fun removeWordsFromDeck(deckId: String, wordIds: Set<String>) =
        record("remove $deckId ${wordIds.sorted()}")

    private suspend fun record(call: String) {
        calls += call
        gate?.await()
        if (failing) error("database")
    }
}
