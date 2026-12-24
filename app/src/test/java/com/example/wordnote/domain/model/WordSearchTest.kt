package com.example.wordnote.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** F-05 search, and which meanings count as empty when saving. */
class WordSearchTest {
    private val word = Word(
        id = "1",
        text = "Give up",
        meanings = listOf(
            Meaning(meaningVi = "Từ bỏ", definitionEn = "to stop trying"),
            Meaning(meaningVi = "Đầu hàng"),
        ),
    )

    @Test
    fun f05_search_matchesTheWordIgnoringCaseAndSpaces() {
        assertTrue(word.matchesSearch("  GIVE   u"))
    }

    @Test
    fun f05_search_matchesAnyMeaningIgnoringVietnameseCase() {
        assertTrue(word.matchesSearch("đẦU HÀNG"))
        assertTrue(word.matchesSearch("Stop Try"))
    }

    @Test
    fun f05_search_doesNotIgnoreDiacritics() {
        assertFalse(word.matchesSearch("dau hang"))
        assertFalse(word.matchesSearch("tu bo"))
    }

    @Test
    fun f05_search_treatsComposedAndDecomposedLettersAsTheSame() {
        // "bỏ" typed as "b", "o" and a combining hook above.
        assertTrue(word.matchesSearch("bo\u0309"))
    }

    @Test
    fun f05_search_blankMatchesEverything() {
        assertTrue(word.matchesSearch("   "))
    }

    @Test
    fun meaning_withNothingFilledIn_isEmpty() {
        assertTrue(Meaning(id = "7", partOfSpeech = " ", examples = listOf("", "  ")).isEmpty)
    }

    @Test
    fun meaning_withAnyFieldFilledIn_isNotEmpty() {
        assertFalse(Meaning(partOfSpeech = "verb").isEmpty)
        assertFalse(Meaning(meaningVi = "bỏ").isEmpty)
        assertFalse(Meaning(definitionEn = "quit").isEmpty)
        assertFalse(Meaning(examples = listOf("I give up.")).isEmpty)
    }
}
