package com.example.wordnote.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.MeaningGap
import com.example.wordnote.domain.model.RestoreWordResult
import com.example.wordnote.domain.model.SaveWordResult
import com.example.wordnote.domain.model.WordDraft
import com.example.wordnote.domain.model.WordProgress
import com.example.wordnote.domain.model.WordQuery
import com.example.wordnote.domain.model.WordStatus
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomWordRepositoryTest : RepositoryTestBase() {
    private val vi = Meaning(partOfSpeech = "adjective", meaningVi = "miễn cưỡng")
    private val en = Meaning(definitionEn = "not willing", examples = listOf("A \"reluctant\" hero.", "Two"))

    @Test
    fun saveWord_storesEveryField() = runBlocking {
        val deckId = createDeck("IELTS")
        val id = save(
            WordDraft(
                text = "  Reluctant ",
                ipa = "/rɪˈlʌktənt/",
                meanings = listOf(vi, en),
                note = "from the book",
                deckIds = setOf(deckId),
            ),
        )

        val details = details(id)!!
        assertEquals("Reluctant", details.word.text)
        assertEquals("/rɪˈlʌktənt/", details.word.ipa)
        assertEquals("from the book", details.word.note)
        assertEquals(listOf(vi, en), details.word.meanings.map { it.copy(id = null) })
        assertEquals(listOf("IELTS"), details.decks.map { it.name })
        assertEquals(WordProgress(), details.word.progress)
    }

    @Test
    fun br01_addingTheSameWordAgain_returnsTheExistingWord() = runBlocking {
        val id = save("Give up", vi)

        val result = words.saveWord(WordDraft(text = "  give   UP ", meanings = listOf(en)))

        assertEquals(SaveWordResult.Duplicate(id), result)
        assertEquals(1, count("words"))
        assertEquals(1, count("meanings"))
        assertEquals(id, words.findWordByText("GIVE\u00A0up")?.id)
    }

    @Test
    fun br01_renamingToAnotherWordsText_changesNothing() = runBlocking {
        val first = save("apple", vi)
        val second = save("pear", en)

        val result = words.saveWord(WordDraft(id = second, text = "Apple"))

        assertEquals(SaveWordResult.Duplicate(first), result)
        assertEquals("pear", details(second)!!.word.text)
        assertEquals(1, details(second)!!.word.meanings.size)
    }

    @Test
    fun br01_changingOnlyTheCaseOfAWord_isSaved() = runBlocking {
        val id = save("apple")

        assertEquals(SaveWordResult.Saved(id), words.saveWord(WordDraft(id = id, text = "Apple")))
    }

    @Test
    fun br01_concurrentSavesOfTheSameWord_createOneCopy() = runBlocking {
        val results = (1..8).map {
            async(Dispatchers.IO) { words.saveWord(WordDraft(text = "apple")) }
        }.awaitAll()

        assertEquals(1, results.count { it is SaveWordResult.Saved })
        assertEquals(1, count("words"))
    }

    @Test
    fun saveWord_blankTextOrUnknownId_writesNothing() = runBlocking {
        assertEquals(SaveWordResult.BlankText, words.saveWord(WordDraft(text = " \u00A0 ")))
        assertEquals(SaveWordResult.NotFound, words.saveWord(WordDraft(id = "no", text = "a")))
        assertEquals(0, count("words"))
    }

    @Test
    fun saveWord_dropsEmptyMeanings() = runBlocking {
        val id = save("apple", Meaning(), vi, Meaning(examples = listOf(" ")))

        assertEquals(listOf("miễn cưỡng"), details(id)!!.word.meanings.map { it.meaningVi })
        assertTrue(details(id)!!.word.isStudiable)
    }

    @Test
    fun br02_filtersFollowThePrimaryMeaning() = runBlocking {
        save("vietnamese", vi)
        save("english", en)
        save("secondOnly", Meaning(partOfSpeech = "noun"), vi)
        save("none")

        assertEquals(
            listOf("none", "secondOnly"),
            texts(WordQuery(gap = MeaningGap.MISSING_MEANING)),
        )
        assertEquals(
            listOf("none", "secondOnly", "english"),
            texts(WordQuery(gap = MeaningGap.MISSING_VIETNAMESE)),
        )
    }

    @Test
    fun br03_orderIsKept_andTheNextMeaningReplacesADeletedPrimary() = runBlocking {
        val id = save("apple", vi, en)
        val (first, second) = details(id)!!.word.meanings

        save(WordDraft(id = id, text = "apple", meanings = listOf(second, first)))
        assertEquals(listOf(second, first), details(id)!!.word.meanings)

        save(WordDraft(id = id, text = "apple", meanings = listOf(first)))
        assertEquals(first, details(id)!!.word.primaryMeaning)
        // Marked as deleted, not removed.
        assertEquals(2, count("meanings"))
    }

    @Test
    fun saveWord_neverTakesOverAnotherWordsMeaning() = runBlocking {
        val apple = save("apple", vi)
        val meaning = details(apple)!!.word.meanings.single()

        val pear = save("pear", meaning)

        assertEquals(listOf(meaning), details(apple)!!.word.meanings)
        assertTrue(details(pear)!!.word.meanings.single().id != meaning.id)
    }

    @Test
    fun br05_aWordBelongsToZeroOneOrSeveralDecks() = runBlocking {
        val a = createDeck("A")
        val b = createDeck("B")
        val id = save(WordDraft(text = "apple", deckIds = setOf(b, a, "unknown")))
        assertEquals(listOf("A", "B"), details(id)!!.decks.map { it.name })

        save(WordDraft(id = id, text = "apple", deckIds = setOf(b)))
        assertEquals(listOf("B"), details(id)!!.decks.map { it.name })
        assertEquals(emptyList<String>(), texts(WordQuery(deckId = a)))

        save(WordDraft(id = id, text = "apple", deckIds = setOf(a, b)))
        assertEquals(listOf("apple"), texts(WordQuery(deckId = a)))

        save(WordDraft(id = id, text = "apple"))
        assertTrue(details(id)!!.decks.isEmpty())
    }

    @Test
    fun br06_aDeletedWordDisappearsEverywhere() = runBlocking {
        val deckId = createDeck("A")
        val id = save(WordDraft(text = "apple", deckIds = setOf(deckId)))

        words.deleteWord(id)

        assertNull(details(id))
        assertNull(words.findWordByText("apple"))
        assertTrue(list().isEmpty())
        assertTrue(list(WordQuery(deckId = deckId)).isEmpty())
        assertEquals(0, decks.observeDeck(deckId).first()!!.wordCount)
        assertEquals(SaveWordResult.NotFound, words.saveWord(WordDraft(id = id, text = "apple")))
    }

    @Test
    fun br06_undo_bringsBackMeaningsDecksAndProgress() = runBlocking {
        val deckId = createDeck("A")
        val id = save(WordDraft(text = "apple", meanings = listOf(vi, en), deckIds = setOf(deckId)))
        setProgress(id, intervalDays = 30, dueDate = 20_000)
        val before = details(id)!!

        words.deleteWord(id)
        assertEquals(RestoreWordResult.Restored, words.restoreWord(id))

        assertEquals(before, details(id))
        assertEquals(WordProgress(30, LocalDate.ofEpochDay(20_000)), details(id)!!.word.progress)
        assertEquals(1, decks.observeDeck(deckId).first()!!.masteredCount)
    }

    @Test
    fun br06_undo_doesNotBringBackMeaningsRemovedByEarlierEdits() = runBlocking {
        val id = save("apple", vi, en)
        save(WordDraft(id = id, text = "apple", meanings = details(id)!!.word.meanings.take(1)))

        words.deleteWord(id)
        words.restoreWord(id)

        assertEquals(1, details(id)!!.word.meanings.size)
    }

    @Test
    fun br01_br06_undoAfterTheWordWasAddedAgain_isADuplicate() = runBlocking {
        val old = save("apple", vi)
        words.deleteWord(old)
        val new = save("Apple", en)

        assertEquals(RestoreWordResult.Duplicate(new), words.restoreWord(old))
        assertNull(details(old))
        assertEquals(RestoreWordResult.NotFound, words.restoreWord("no"))
    }

    @Test
    fun br07_editingMeaningsNoteOrDecks_keepsProgress() = runBlocking {
        val deckId = createDeck("A")
        val id = save("apple", vi)
        setProgress(id, intervalDays = 8, dueDate = 20_000)

        save(
            WordDraft(
                id = id,
                text = "apples",
                meanings = listOf(en),
                note = "new note",
                deckIds = setOf(deckId),
            ),
        )

        assertEquals(WordProgress(8, LocalDate.ofEpochDay(20_000)), details(id)!!.word.progress)
        assertEquals(1, count("word_progress"))
    }

    @Test
    fun f05_listIsNewestFirst_andConditionsCombine() = runBlocking {
        val deckId = createDeck("A")
        save(WordDraft(text = "Đánh", meanings = listOf(vi), deckIds = setOf(deckId)))
        val learned = save(WordDraft(text = "banana", deckIds = setOf(deckId)))
        save("cherry")
        setProgress(learned, intervalDays = 3, dueDate = 20_000)

        assertEquals(listOf("cherry", "banana", "Đánh"), texts())
        assertEquals(listOf("Đánh"), texts(WordQuery(search = "đÁNH")))
        assertEquals(listOf("Đánh"), texts(WordQuery(search = "MIỄN")))
        assertTrue(texts(WordQuery(search = "mien")).isEmpty())
        assertEquals(listOf("banana"), texts(WordQuery(status = WordStatus.LEARNING)))
        assertEquals(listOf("Đánh"), texts(WordQuery(deckId = deckId, status = WordStatus.NEW)))
    }

    @Test
    fun br07_editingTheContentOfAMeaning_isSavedInPlace() = runBlocking {
        val id = save("apple", vi, en)
        setProgress(id, intervalDays = 8, dueDate = 20_000)
        val (first, second) = details(id)!!.word.meanings
        val edited = second.copy(definitionEn = "unwilling", examples = listOf("Three"))

        save(WordDraft(id = id, text = "apple", meanings = listOf(first, edited)))

        assertEquals(listOf(first, edited), details(id)!!.word.meanings)
        assertEquals(2, count("meanings"))
        assertEquals(WordProgress(8, LocalDate.ofEpochDay(20_000)), details(id)!!.word.progress)
    }

    @Test
    fun saveWord_failingPartWay_changesNothing() = runBlocking {
        val deckId = createDeck("A")
        val id = save("apple", vi)
        val before = details(id)!!
        // The membership is written last, after the word and its meanings.
        database.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER fail_membership BEFORE INSERT ON word_decks " +
                "BEGIN SELECT RAISE(ABORT, 'forced failure'); END",
        )

        val edit = runCatching {
            words.saveWord(
                WordDraft(id = id, text = "pear", meanings = listOf(en), deckIds = setOf(deckId)),
            )
        }
        val add = runCatching {
            words.saveWord(WordDraft(text = "plum", meanings = listOf(en), deckIds = setOf(deckId)))
        }

        assertTrue(edit.isFailure)
        assertTrue(add.isFailure)
        assertEquals(before, details(id))
        assertEquals(1, count("words"))
        assertEquals(1, count("meanings"))
        assertEquals(1, count("word_progress"))
    }

    @Test
    fun observeWord_emitsAgainAfterAChange() = runBlocking {
        val id = save("apple")
        val notes = Channel<String?>(Channel.UNLIMITED)
        val job = launch { words.observeWord(id).collect { notes.send(it?.word?.note) } }
        withTimeout(5_000) {
            assertEquals("", notes.receive())
            words.saveWord(WordDraft(id = id, text = "apple", note = "changed"))
            var latest = notes.receive()
            while (latest != "changed") latest = notes.receive()
        }
        job.cancel()
    }
}
