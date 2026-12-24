package com.example.wordnote.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordTest {
    private fun word(vararg meanings: Meaning) =
        Word(id = "1", text = "reluctant", meanings = meanings.toList())

    @Test
    fun br02_primaryWithVietnamese_isStudiable() {
        assertTrue(word(Meaning(meaningVi = "miễn cưỡng")).isStudiable)
    }

    @Test
    fun br02_primaryWithEnglishDefinitionOnly_isStudiable() {
        assertTrue(word(Meaning(definitionEn = "unwilling")).isStudiable)
    }

    @Test
    fun br02_noMeanings_isNotStudiable() {
        assertFalse(word().isStudiable)
    }

    @Test
    fun br02_blankPrimaryMeaning_isNotStudiable() {
        val blank = Meaning(
            partOfSpeech = "adjective",
            meaningVi = "  ",
            examples = listOf("She was reluctant."),
        )
        assertFalse(word(blank).isStudiable)
    }

    @Test
    fun br02_onlySecondaryMeaningFilled_isNotStudiable() {
        assertFalse(word(Meaning(), Meaning(meaningVi = "miễn cưỡng")).isStudiable)
    }

    @Test
    fun br02_filterMissingMeaning_matchesOnlyWordsWithNeither() {
        assertTrue(word().matches(MeaningGap.MISSING_MEANING))
        assertFalse(word(Meaning(definitionEn = "unwilling")).matches(MeaningGap.MISSING_MEANING))
        assertFalse(word(Meaning(meaningVi = "miễn cưỡng")).matches(MeaningGap.MISSING_MEANING))
    }

    @Test
    fun br02_filterMissingVietnamese_matchesPrimaryWithoutVietnamese() {
        assertTrue(word().matches(MeaningGap.MISSING_VIETNAMESE))
        assertTrue(word(Meaning(definitionEn = "unwilling")).matches(MeaningGap.MISSING_VIETNAMESE))
        assertFalse(word(Meaning(meaningVi = "miễn cưỡng")).matches(MeaningGap.MISSING_VIETNAMESE))
    }

    @Test
    fun br03_primaryMeaningIsTheFirst() {
        val first = Meaning(meaningVi = "một")
        assertEquals(first, word(first, Meaning(meaningVi = "hai")).primaryMeaning)
    }

    @Test
    fun br03_deletingThePrimary_promotesTheNext() {
        val original = word(Meaning(meaningVi = "một"), Meaning(meaningVi = "hai"))
        val edited = original.copy(meanings = original.meanings.drop(1))
        assertEquals("hai", edited.primaryMeaning?.meaningVi)
    }

    @Test
    fun br03_noMeanings_hasNoPrimary() {
        assertNull(word().primaryMeaning)
    }
}
