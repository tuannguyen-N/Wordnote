package com.example.wordnote.domain.model

/** One sense of a word. A blank string means the user has not filled that field in. */
data class Meaning(
    /** `null` for a meaning that has not been saved yet. */
    val id: String? = null,
    val partOfSpeech: String = "",
    val meaningVi: String = "",
    val definitionEn: String = "",
    val examples: List<String> = emptyList(),
)
