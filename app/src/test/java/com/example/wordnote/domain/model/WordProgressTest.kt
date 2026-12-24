package com.example.wordnote.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class WordProgressTest {
    @Test
    fun br13_neverScheduled_isNew() {
        assertEquals(WordStatus.NEW, WordProgress().status)
    }

    @Test
    fun br13_intervalUnder21Days_isLearning() {
        assertEquals(WordStatus.LEARNING, WordProgress(intervalDays = 1).status)
        assertEquals(WordStatus.LEARNING, WordProgress(intervalDays = 20).status)
    }

    @Test
    fun br13_intervalOf21DaysOrMore_isMastered() {
        assertEquals(WordStatus.MASTERED, WordProgress(intervalDays = 21).status)
    }
}
