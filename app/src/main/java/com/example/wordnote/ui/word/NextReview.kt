package com.example.wordnote.ui.word

import com.example.wordnote.domain.model.Word
import java.time.LocalDate

sealed interface NextReview {
    data object NeedsMeaning : NextReview

    data object NeverReviewed : NextReview

    data object DueToday : NextReview

    data class On(val date: LocalDate) : NextReview
}

fun nextReview(word: Word, today: LocalDate): NextReview {
    val due = word.progress.dueDate
    return when {
        !word.isStudiable -> NextReview.NeedsMeaning
        due == null -> NextReview.NeverReviewed
        due <= today -> NextReview.DueToday
        else -> NextReview.On(due)
    }
}
