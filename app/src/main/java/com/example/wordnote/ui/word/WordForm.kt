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
) {
    val isBlank: Boolean
        get() = partOfSpeech.isBlank() && meaningVi.isBlank() && definitionEn.isBlank() &&
            examples.isBlank()
}

@Serializable
data class WordForm(
    val text: String = "",
    val ipa: String = "",
    val meanings: List<MeaningForm> = listOf(MeaningForm()),
    val note: String = "",
    val deckIds: Set<String> = emptySet(),
) {
    fun addMeaning() = copy(meanings = meanings + MeaningForm())

    fun removeMeaning(key: String) = copy(meanings = meanings.filterNot { it.key == key })

    fun makePrimary(key: String) = copy(meanings = meanings.sortedBy { it.key != key })

    fun updateMeaning(key: String, change: (MeaningForm) -> MeaningForm) =
        copy(meanings = meanings.map { if (it.key == key) change(it) else it })

    fun toggleDeck(deckId: String, selected: Boolean) =
        copy(deckIds = if (selected) deckIds + deckId else deckIds - deckId)

    fun differsFrom(other: WordForm) =
        copy(meanings = meanings.filterNot { it.isBlank }) !=
            other.copy(meanings = other.meanings.filterNot { it.isBlank })

    fun toDraft(wordId: String?) = WordDraft(
        id = wordId,
        text = text,
        ipa = ipa.trim(),
        meanings = meanings.filterNot { it.isBlank }.map { it.toMeaning() },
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
        )
    }.ifEmpty { listOf(MeaningForm()) },
    note = word.note,
    deckIds = decks.map { it.id }.toSet(),
)
