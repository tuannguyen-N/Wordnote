package com.example.wordnote.ui.word

import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordProgress
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class NextReviewTest {

    private val today = LocalDate.of(2026, 12, 24)

    private fun word(due: LocalDate?, meaning: String = "vui") = Word(
        id = "1",
        text = "happy",
        meanings = listOf(Meaning(meaningVi = meaning)),
        progress = WordProgress(intervalDays = 3, dueDate = due),
    )

    @Test
    fun br02_aWordWithoutMeaningNeedsOne_evenWithADueDate() {
        assertEquals(NextReview.NeedsMeaning, nextReview(word(today, meaning = ""), today))
    }

    @Test
    fun dueDateDecidesTheLine() {
        assertEquals(NextReview.NeverReviewed, nextReview(word(null), today))
        assertEquals(NextReview.DueToday, nextReview(word(today.minusDays(3)), today))
        assertEquals(NextReview.DueToday, nextReview(word(today), today))
        assertEquals(
            NextReview.On(today.plusDays(2)),
            nextReview(word(today.plusDays(2)), today),
        )
    }
}
