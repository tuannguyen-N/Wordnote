package com.example.wordnote.data.repository

import com.example.wordnote.data.local.MeaningEntity
import com.example.wordnote.data.local.WordWithRelations
import com.example.wordnote.domain.model.Deck
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.model.WordProgress
import java.text.Collator
import java.time.LocalDate
import java.util.Locale
import kotlinx.serialization.json.Json

/** Vietnamese alphabetical order, so that "Đ" does not sort after "Z". */
internal fun vietnameseOrder(): Comparator<String> {
    val collator = Collator.getInstance(Locale.forLanguageTag("vi"))
    return Comparator { a, b -> collator.compare(a, b) }
}

internal fun encodeExamples(examples: List<String>): String = Json.encodeToString(examples)

private fun MeaningEntity.toDomain() = Meaning(
    id = id,
    partOfSpeech = partOfSpeech,
    meaningVi = meaningVi,
    definitionEn = definitionEn,
    examples = Json.decodeFromString<List<String>>(examples),
)

internal fun WordWithRelations.toDomain() = Word(
    id = word.id,
    text = word.text,
    ipa = word.ipa,
    meanings = meanings.filter { it.deletedAt == null }.sortedBy { it.position }.map { it.toDomain() },
    note = word.note,
    progress = WordProgress(
        intervalDays = progress.intervalDays,
        dueDate = progress.dueDate?.let(LocalDate::ofEpochDay),
    ),
)

/** The decks the word is currently in. */
internal fun WordWithRelations.liveDecks(): List<Deck> = memberships
    .filter { it.membership.deletedAt == null && it.deck.deletedAt == null }
    .map { Deck(it.deck.id, it.deck.name) }

internal fun WordWithRelations.toDetails() = WordDetails(
    word = toDomain(),
    decks = liveDecks().sortedWith(compareBy(vietnameseOrder()) { it.name }),
)
