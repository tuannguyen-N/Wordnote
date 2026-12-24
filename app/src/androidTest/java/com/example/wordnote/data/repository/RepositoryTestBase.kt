package com.example.wordnote.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.wordnote.data.local.WordnoteDatabase
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.SaveDeckResult
import com.example.wordnote.domain.model.SaveWordResult
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.model.WordDraft
import com.example.wordnote.domain.model.WordQuery
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import org.junit.After

/** Real Room on an in-memory database. Each reading of the clock is one second later. */
abstract class RepositoryTestBase {
    private val clock = object : Clock() {
        private var now = 0L
        override fun millis(): Long = 1000L.let { now += it; now }
        override fun instant(): Instant = Instant.ofEpochMilli(millis())
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = this
    }

    protected val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        WordnoteDatabase::class.java,
    ).build()

    protected val words = RoomWordRepository(database, clock)
    protected val decks = RoomDeckRepository(database, clock)

    @After
    fun closeDatabase() = database.close()

    protected suspend fun save(draft: WordDraft): String =
        (words.saveWord(draft) as SaveWordResult.Saved).wordId

    protected suspend fun save(text: String, vararg meanings: Meaning): String =
        save(WordDraft(text = text, meanings = meanings.toList()))

    protected suspend fun createDeck(name: String): String =
        (decks.createDeck(name) as SaveDeckResult.Saved).deckId

    protected suspend fun details(wordId: String): WordDetails? = words.observeWord(wordId).first()

    protected suspend fun list(query: WordQuery = WordQuery()): List<Word> =
        words.observeWords(query).first()

    protected suspend fun texts(query: WordQuery = WordQuery()): List<String> =
        list(query).map { it.text }

    /** Stands in for the reviews of step 2. */
    protected fun setProgress(wordId: String, intervalDays: Int, dueDate: Long) {
        database.openHelper.writableDatabase.execSQL(
            "UPDATE word_progress SET intervalDays = ?, dueDate = ? WHERE wordId = ?",
            arrayOf<Any>(intervalDays, dueDate, wordId),
        )
    }

    protected fun count(table: String): Int =
        database.query("SELECT COUNT(*) FROM $table", null).use {
            it.moveToFirst()
            it.getInt(0)
        }
}
