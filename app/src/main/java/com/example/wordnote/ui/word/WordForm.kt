package com.example.wordnote.ui.word

import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.model.WordDraft
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
data class MeaningForm(
    val key: String = UUID.randomUUID().toString(),
    val id: String? = null,
    val partOfSpeech: String = "",
    val meaningVi: String = "",
    val definitionEn: String = "",
    val examples: String = "",
    val otherPartOfSpeech: Boolean = false,
) {
    val isBlank: Boolean
        get() = partOfSpeech.isBlank() && meaningVi.isBlank() && definitionEn.isBlank() &&
            examples.isBlank()

    val selectedPartOfSpeech: PartOfSpeech?
        get() = if (otherPartOfSpeech) null else PartOfSpeech.of(partOfSpeech)

    val isOtherPartOfSpeech: Boolean
        get() = otherPartOfSpeech ||
            (partOfSpeech.isNotBlank() && PartOfSpeech.of(partOfSpeech) == null)

    val exampleCount: Int
        get() = examples.lines().count { it.isNotBlank() }

    fun togglePartOfSpeech(choice: PartOfSpeech) = copy(
        partOfSpeech = if (selectedPartOfSpeech == choice) "" else choice.stored,
        otherPartOfSpeech = false,
    )

    fun toggleOtherPartOfSpeech() = copy(
        partOfSpeech = "",
        otherPartOfSpeech = !isOtherPartOfSpeech,
    )
}

@Serializable
data class WordForm(
    val text: String = "",
    val ipa: String = "",
    val meanings: List<MeaningForm> = listOf(MeaningForm()),
    val note: String = "",
    val deckIds: Set<String> = emptySet(),
    val primaryKey: String? = null,
) {
    val primary: MeaningForm
        get() = meanings.find { it.key == primaryKey } ?: meanings.first()

    fun addMeaning() = copy(meanings = meanings + MeaningForm())

    fun removeMeaning(key: String) = copy(
        meanings = meanings.filterNot { it.key == key },
        primaryKey = primaryKey.takeIf { it != key },
    )

    fun makePrimary(key: String) = copy(primaryKey = key)

    fun updateMeaning(key: String, change: (MeaningForm) -> MeaningForm) =
        copy(meanings = meanings.map { if (it.key == key) change(it) else it })

    fun toggleDeck(deckId: String, selected: Boolean) =
        copy(deckIds = if (selected) deckIds + deckId else deckIds - deckId)

    fun differsFrom(other: WordForm) = normalized() != other.normalized()

    private fun savedMeanings() =
        meanings.sortedBy { it.key != primary.key }.filterNot { it.isBlank }

    private fun normalized() = copy(
        meanings = savedMeanings().map { it.copy(otherPartOfSpeech = false) },
        primaryKey = null,
    )

    fun toDraft(wordId: String?) = WordDraft(
        id = wordId,
        text = text,
        ipa = ipa.trim(),
        meanings = savedMeanings().map { it.toMeaning() },
        note = note.trim(),
        deckIds = deckIds,
    )

    private fun MeaningForm.toMeaning() = Meaning(
        id = id,
        partOfSpeech = partOfSpeech.trim(),
        meaningVi = meaningVi.trim(),
        definitionEn = definitionEn.trim(),
        examples = examples.lines().map { it.trim() }.filter { it.isNotEmpty() },
    )
}

fun WordDetails.toForm() = WordForm(
    text = word.text,
    ipa = word.ipa,
    meanings = word.meanings.map {
        MeaningForm(
            id = it.id,
            partOfSpeech = it.partOfSpeech,
            meaningVi = it.meaningVi,
            definitionEn = it.definitionEn,
            examples = it.examples.joinToString("\n"),
            otherPartOfSpeech = it.partOfSpeech.isNotBlank() &&
                PartOfSpeech.of(it.partOfSpeech) == null,
        )
    }.ifEmpty { listOf(MeaningForm()) },
    note = word.note,
    deckIds = decks.map { it.id }.toSet(),
)
