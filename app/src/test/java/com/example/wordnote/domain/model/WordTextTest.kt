package com.example.wordnote.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class WordTextTest {
    @Test
    fun br01_normalize_removesLeadingAndTrailingSpaces() {
        assertEquals("apple", normalizeWordText("  apple  "))
    }

    @Test
    fun br01_normalize_collapsesInnerWhitespaceToOneSpace() {
        assertEquals("give up", normalizeWordText("give \t\n  up"))
    }

    @Test
    fun br01_normalize_treatsNonBreakingSpaceAsSpace() {
        assertEquals("give up", normalizeWordText("\u00A0give\u00A0\u00A0up\u00A0"))
    }

    @Test
    fun br01_normalize_convertsToLowerCase() {
        assertEquals("new york", normalizeWordText("New YORK"))
    }

    @Test
    fun br01_normalize_blankTextBecomesEmpty() {
        assertEquals("", normalizeWordText("   "))
    }

    @Test
    fun br01_normalize_treatsComposedAndDecomposedLettersAsTheSame() {
        // "Đề" as two code points, and as "Đ", "e" and two combining marks.
        assertEquals(
            normalizeWordText("\u0110\u1EC1"),
            normalizeWordText("\u0110e\u0302\u0300"),
        )
    }

    @Test
    fun br01_word_normalizedTextIsDerivedFromText() {
        assertEquals("give up", Word(id = "1", text = " Give  Up ").normalizedText)
    }
}
