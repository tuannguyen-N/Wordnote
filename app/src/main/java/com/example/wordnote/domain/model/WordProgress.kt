package com.example.wordnote.domain.model

import com.example.wordnote.domain.study.MASTERED_INTERVAL_DAYS
import java.time.LocalDate

data class WordProgress(
    val intervalDays: Int = 0,
    val dueDate: LocalDate? = null,
) {
    val status: WordStatus
        get() = when {
            intervalDays == 0 -> WordStatus.NEW
            intervalDays < MASTERED_INTERVAL_DAYS -> WordStatus.LEARNING
            else -> WordStatus.MASTERED
        }
}

enum class WordStatus { NEW, LEARNING, MASTERED }
