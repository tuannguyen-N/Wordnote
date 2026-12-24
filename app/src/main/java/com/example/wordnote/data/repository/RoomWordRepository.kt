package com.example.wordnote.data.repository

import androidx.room.withTransaction
import com.example.wordnote.data.local.MeaningEntity
import com.example.wordnote.data.local.WordDeckEntity
import com.example.wordnote.data.local.WordEntity
import com.example.wordnote.data.local.WordProgressEntity
import com.example.wordnote.data.local.WordnoteDatabase
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.RestoreWordResult
import com.example.wordnote.domain.model.SaveWordResult
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.model.WordDraft
import com.example.wordnote.domain.model.WordQuery
import com.example.wordnote.domain.model.normalizeWordText
import com.example.wordnote.domain.repository.WordRepository
import java.time.Clock
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class RoomWordRepository @Inject constructor(
    private val database: WordnoteDatabase,
    private val clock: Clock,
) : WordRepository {
    private val words = database.wordDao()
    private val decks = database.deckDao()

    // Filtered in Kotlin: SQLite ignores letter case only for ASCII, and the status and
    // missing-meaning rules then live in one place, the domain.
    override fun observeWords(query: WordQuery): Flow<List<Word>> =
        words.observeAll().map { rows ->
            rows.filter { row -> query.deckId == null || row.liveDecks().any { it.id == query.deckId } }
                .map { it.toDomain() }
                .filter { word ->
                    word.matchesSearch(query.search) &&
                        (query.status == null || word.progress.status == query.status) &&
                        (query.gap == null || word.matches(query.gap))
                }
        }.flowOn(Dispatchers.Default)

    override fun observeWord(wordId: String): Flow<WordDetails?> =
        words.observe(wordId).map { it?.toDetails() }.flowOn(Dispatchers.Default)

    override suspend fun findWordByText(text: String): Word? =
        words.findByNormalizedText(normalizeWordText(text))?.toDomain()

    override suspend fun saveWord(draft: WordDraft): SaveWordResult {
        val normalized = normalizeWordText(draft.text)
        if (normalized.isEmpty()) return SaveWordResult.BlankText

        return database.withTransaction {
            val existing = draft.id?.let { words.get(it) }
            if (draft.id != null && (existing == null || existing.deletedAt != null)) {
                return@withTransaction SaveWordResult.NotFound
            }
            words.findOtherId(normalized, draft.id)?.let {
                return@withTransaction SaveWordResult.Duplicate(it)
            }

            val now = clock.millis()
            val id = existing?.id ?: newId()
            val word = WordEntity(
                id = id,
                text = draft.text.trim(),
                normalizedText = normalized,
                ipa = draft.ipa,
                note = draft.note,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            )
            if (existing == null) {
                words.insert(word)
                words.insertProgress(
                    WordProgressEntity(
                        id = newId(),
                        wordId = id,
                        intervalDays = 0,
                        dueDate = null,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
            } else {
                words.update(word)
            }
            saveMeanings(id, draft.meanings.filterNot { it.isEmpty }, now)
            saveDecks(id, draft.deckIds, now)
            SaveWordResult.Saved(id)
        }
    }

    override suspend fun deleteWord(wordId: String) = database.withTransaction {
        val word = words.get(wordId)
        if (word != null && word.deletedAt == null) {
            val now = clock.millis()
            // Only the word is marked. Its meanings, memberships and progress stay for undo.
            words.update(word.copy(deletedAt = now, updatedAt = now))
        }
    }

    override suspend fun restoreWord(wordId: String): RestoreWordResult = database.withTransaction {
        val word = words.get(wordId) ?: return@withTransaction RestoreWordResult.NotFound
        if (word.deletedAt == null) return@withTransaction RestoreWordResult.Restored
        words.findOtherId(word.normalizedText, word.id)?.let {
            return@withTransaction RestoreWordResult.Duplicate(it)
        }
        words.update(word.copy(deletedAt = null, updatedAt = clock.millis()))
        RestoreWordResult.Restored
    }

    /** Must run inside a transaction. */
    private suspend fun saveMeanings(wordId: String, meanings: List<Meaning>, now: Long) {
        val stored = words.getMeanings(wordId).associateBy { it.id }.toMutableMap()
        val kept = meanings.mapIndexed { position, meaning ->
            // An id that is not one of this word's meanings, or is used twice, makes a new row.
            val old = stored.remove(meaning.id)
            val row = MeaningEntity(
                id = old?.id ?: newId(),
                wordId = wordId,
                position = position,
                partOfSpeech = meaning.partOfSpeech,
                meaningVi = meaning.meaningVi,
                definitionEn = meaning.definitionEn,
                examples = encodeExamples(meaning.examples),
                createdAt = old?.createdAt ?: now,
                updatedAt = now,
            )
            // Leave an unchanged meaning's updatedAt alone.
            if (old != null && row.copy(updatedAt = old.updatedAt) == old) old else row
        }
        val removed = stored.values
            .filter { it.deletedAt == null }
            .map { it.copy(deletedAt = now, updatedAt = now) }
        words.upsertMeanings(kept + removed)
    }

    /** Must run inside a transaction. Unknown and deleted deck ids are ignored. */
    private suspend fun saveDecks(wordId: String, deckIds: Set<String>, now: Long) {
        val stored = decks.getMembershipsOfWord(wordId).associateBy { it.deckId }
        for (deckId in deckIds) {
            if (decks.getLive(deckId) == null) continue
            val old = stored[deckId]
            if (old == null) {
                decks.upsertMembership(WordDeckEntity(newId(), wordId, deckId, now, now))
            } else if (old.deletedAt != null) {
                decks.upsertMembership(old.copy(deletedAt = null, updatedAt = now))
            }
        }
        for (old in stored.values) {
            // A deleted deck is never offered to the user, so its memberships are left alone.
            if (old.deletedAt == null && old.deckId !in deckIds && decks.getLive(old.deckId) != null) {
                decks.upsertMembership(old.copy(deletedAt = now, updatedAt = now))
            }
        }
    }

    private fun newId() = UUID.randomUUID().toString()
}
