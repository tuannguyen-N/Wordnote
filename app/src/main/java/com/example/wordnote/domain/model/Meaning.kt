package com.example.wordnote.domain.model

data class Meaning(
    val id: String? = null,
    val partOfSpeech: String = "",
    val meaningVi: String = "",
    val definitionEn: String = "",
    val examples: List<String> = emptyList(),
) {
    val isEmpty: Boolean
        get() = partOfSpeech.isBlank() && meaningVi.isBlank() && definitionEn.isBlank() &&
            examples.all { it.isBlank() }
}
