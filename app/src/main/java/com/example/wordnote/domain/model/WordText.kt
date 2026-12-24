package com.example.wordnote.domain.model

// \p{Z} adds the non-breaking and other Unicode spaces that \s misses, common in pasted text.
private val whitespace = Regex("[\\s\\p{Z}]+")

/** BR-01: the form used to tell whether two words are the same. */
fun normalizeWordText(text: String): String =
    text.replace(whitespace, " ").trim().lowercase()
