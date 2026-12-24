package com.example.wordnote.domain.model

import java.text.Normalizer

private val whitespace = Regex("[\\s\\p{Z}]+")

fun normalizeWordText(text: String): String =
    Normalizer.normalize(text.replace(whitespace, " ").trim().lowercase(), Normalizer.Form.NFC)
