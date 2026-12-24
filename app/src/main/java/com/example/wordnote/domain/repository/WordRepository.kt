package com.example.wordnote.domain.repository

import com.example.wordnote.domain.model.RestoreWordResult
import com.example.wordnote.domain.model.SaveWordResult
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.model.WordDraft
import com.example.wordnote.domain.model.WordQuery
import kotlinx.coroutines.flow.Flow

/** Deleted words are invisible to every read here and in [DeckRepository]. */
interface WordRepository {
    /** Newest saved word first. */
    fun observeWords(query: WordQuery = WordQuery()): Flow<List<Word>>

    /** Emits `null` when the word does not exist or has been deleted. */
    fun observeWord(wordId: String): Flow<WordDetails?>

    /** BR-01: the word with the same normalised text as [text], if any. */
    suspend fun findWordByText(text: String): Word?

    /**
     * Adds or updates a word with its meanings and decks, all or nothing.
     * The text is stored trimmed. A new word starts with no progress; editing keeps it (BR-07).
     */
    suspend fun saveWord(draft: WordDraft): SaveWordResult

    /** BR-06: hides the word everywhere but keeps its data for [restoreWord]. */
    suspend fun deleteWord(wordId: String)

    /** Undo of [deleteWord]: brings back the meanings, deck memberships and progress. */
    suspend fun restoreWord(wordId: String): RestoreWordResult
}
