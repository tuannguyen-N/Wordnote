package com.example.wordnote.domain.repository

import com.example.wordnote.domain.model.RestoreWordResult
import com.example.wordnote.domain.model.SaveWordResult
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.model.WordDraft
import com.example.wordnote.domain.model.WordQuery
import kotlinx.coroutines.flow.Flow

interface WordRepository {
    fun observeWords(query: WordQuery = WordQuery()): Flow<List<Word>>

    fun observeWord(wordId: String): Flow<WordDetails?>

    suspend fun findWordByText(text: String): Word?

    suspend fun saveWord(draft: WordDraft): SaveWordResult

    suspend fun deleteWord(wordId: String)

    suspend fun restoreWord(wordId: String): RestoreWordResult
}
