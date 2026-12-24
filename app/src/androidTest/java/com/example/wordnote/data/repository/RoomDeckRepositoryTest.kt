package com.example.wordnote.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.SaveDeckResult
import com.example.wordnote.domain.model.WordDraft
import com.example.wordnote.domain.model.WordQuery
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomDeckRepositoryTest : RepositoryTestBase() {
    private suspend fun summaries(): List<DeckSummary> = decks.observeDecks().first()

    @Test
    fun decks_areListedInVietnameseOrderWithCountsByStatus() = runBlocking {
        val zoo = createDeck("Zoo")
        val dong = createDeck("Động từ")
        val id = createDeck("  an  ")
        createDeck("an")
        save(WordDraft(text = "a", deckIds = setOf(zoo)))
        val learning = save(WordDraft(text = "b", deckIds = setOf(zoo)))
        val mastered = save(WordDraft(text = "c", deckIds = setOf(zoo, dong)))
        setProgress(learning, intervalDays = 20, dueDate = 1)
        setProgress(mastered, intervalDays = 21, dueDate = 1)

        assertEquals(listOf("an", "an", "Động từ", "Zoo"), summaries().map { it.deck.name })
        val summary = decks.observeDeck(zoo).first()!!
        assertEquals(
            listOf(1, 1, 1),
            listOf(summary.newCount, summary.learningCount, summary.masteredCount),
        )
        assertEquals(0, decks.observeDeck(id).first()!!.wordCount)
    }

    @Test
    fun blankNames_areRejected_andRenameWorks() = runBlocking {
        val id = createDeck("A")

        assertEquals(SaveDeckResult.BlankName, decks.createDeck("  "))
        assertEquals(SaveDeckResult.BlankName, decks.renameDeck(id, ""))
        assertEquals(SaveDeckResult.NotFound, decks.renameDeck("no", "B"))
        assertEquals(SaveDeckResult.Saved(id), decks.renameDeck(id, " B "))
        assertEquals(listOf("B"), summaries().map { it.deck.name })
    }

    @Test
    fun br05_deletingADeck_keepsItsWords() = runBlocking {
        val deckId = createDeck("A")
        val wordId = save(WordDraft(text = "apple", deckIds = setOf(deckId)))
        setProgress(wordId, intervalDays = 3, dueDate = 20_000)
        val progress = details(wordId)!!.word.progress

        decks.deleteDeck(deckId)

        assertTrue(summaries().isEmpty())
        assertNull(decks.observeDeck(deckId).first())
        assertEquals(listOf("apple"), texts())
        assertTrue(details(wordId)!!.decks.isEmpty())
        assertEquals(progress, details(wordId)!!.word.progress)
        assertEquals(SaveDeckResult.NotFound, decks.renameDeck(deckId, "B"))
    }

    @Test
    fun br05_wordsCanBeAddedRemovedAndAddedAgain() = runBlocking {
        val a = createDeck("A")
        val b = createDeck("B")
        val apple = save("apple")
        val pear = save("pear")
        val gone = save("gone")
        words.deleteWord(gone)

        decks.addWordsToDeck(a, setOf(apple, pear, gone, "unknown"))
        decks.addWordsToDeck(a, setOf(apple))
        decks.addWordsToDeck(b, setOf(apple))
        assertEquals(listOf("pear", "apple"), texts(WordQuery(deckId = a)))

        decks.removeWordsFromDeck(a, setOf(apple, "unknown"))
        assertEquals(listOf("pear"), texts(WordQuery(deckId = a)))
        assertEquals(listOf("apple"), texts(WordQuery(deckId = b)))

        decks.addWordsToDeck(a, setOf(apple))
        assertEquals(2, decks.observeDeck(a).first()!!.wordCount)
        assertEquals(3, count("word_decks"))
    }
}
