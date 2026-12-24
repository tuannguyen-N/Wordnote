package com.example.wordnote.domain.model

data class Word(
    val id: String,
    val text: String,
    val ipa: String = "",
    val meanings: List<Meaning> = emptyList(),
    val note: String = "",
    val progress: WordProgress = WordProgress(),
) {
    val normalizedText: String get() = normalizeWordText(text)

    val primaryMeaning: Meaning? get() = meanings.firstOrNull()

    val isStudiable: Boolean
        get() = primaryMeaning?.let { it.meaningVi.isNotBlank() || it.definitionEn.isNotBlank() } == true

    fun matchesSearch(search: String): Boolean {
        val needle = normalizeWordText(search)
        return needle in normalizedText || meanings.any {
            needle in normalizeWordText(it.meaningVi) || needle in normalizeWordText(it.definitionEn)
        }
    }

    fun matches(gap: MeaningGap): Boolean = when (gap) {
        MeaningGap.MISSING_MEANING -> !isStudiable
        MeaningGap.MISSING_VIETNAMESE -> primaryMeaning?.meaningVi.isNullOrBlank()
    }
}

enum class MeaningGap {
    MISSING_MEANING,
    MISSING_VIETNAMESE,
}

data class WordDetails(
    val word: Word,
    val decks: List<Deck>,
)
