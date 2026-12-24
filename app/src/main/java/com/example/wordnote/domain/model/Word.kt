package com.example.wordnote.domain.model

data class Word(
    val id: String,
    val text: String,
    val ipa: String = "",
    /** In display order. The first one is the primary meaning (BR-03). */
    val meanings: List<Meaning> = emptyList(),
    val note: String = "",
    val progress: WordProgress = WordProgress(),
) {
    val normalizedText: String get() = normalizeWordText(text)

    val primaryMeaning: Meaning? get() = meanings.firstOrNull()

    /** BR-02: only the primary meaning decides whether the word can be studied. */
    val isStudiable: Boolean
        get() = primaryMeaning?.let { it.meaningVi.isNotBlank() || it.definitionEn.isNotBlank() } == true

    /**
     * F-05: whether the word or one of its meanings contains [search].
     * Letter case and extra spaces are ignored, diacritics are not.
     */
    fun matchesSearch(search: String): Boolean {
        val needle = normalizeWordText(search)
        return needle in normalizedText || meanings.any {
            needle in normalizeWordText(it.meaningVi) || needle in normalizeWordText(it.definitionEn)
        }
    }

    /** BR-02: whether the word belongs under the given Vocabulary filter. */
    fun matches(gap: MeaningGap): Boolean = when (gap) {
        MeaningGap.MISSING_MEANING -> !isStudiable
        MeaningGap.MISSING_VIETNAMESE -> primaryMeaning?.meaningVi.isNullOrBlank()
    }
}

/** The two "missing meaning" filters of BR-02. */
enum class MeaningGap {
    /** "Thiếu nghĩa": neither a Vietnamese meaning nor an English definition. */
    MISSING_MEANING,

    /** "Chưa có nghĩa Việt". */
    MISSING_VIETNAMESE,
}

/** A word together with the decks that contain it, for Word detail and editing. */
data class WordDetails(
    val word: Word,
    val decks: List<Deck>,
)
