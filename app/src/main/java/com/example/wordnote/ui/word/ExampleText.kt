package com.example.wordnote.ui.word

internal fun occurrences(sentence: String, word: String): List<IntRange> {
    if (word.isBlank()) return emptyList()
    val pattern = Regex(
        "(?<![\\p{L}\\p{N}])${Regex.escape(word.trim())}(?![\\p{L}\\p{N}])",
        RegexOption.IGNORE_CASE,
    )
    return pattern.findAll(sentence).map { it.range }.toList()
}
