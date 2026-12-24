package com.example.wordnote.domain.model

import com.example.wordnote.domain.study.MASTERED_INTERVAL_DAYS
import java.time.LocalDate

data class WordProgress(
    /** 0 until the first scheduled review. */
    val intervalDays: Int = 0,
    /** The next review date, `null` while the word is new. */
    val dueDate: LocalDate? = null,
) {
    /** BR-13: derived, never set by the user. */
    val status: WordStatus
        get() = when {
            intervalDays == 0 -> WordStatus.NEW
            intervalDays < MASTERED_INTERVAL_DAYS -> WordStatus.LEARNING
            else -> WordStatus.MASTERED
        }
}

enum class WordStatus { NEW, LEARNING, MASTERED }
