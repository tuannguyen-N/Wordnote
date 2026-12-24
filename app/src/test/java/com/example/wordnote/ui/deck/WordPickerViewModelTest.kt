package com.example.wordnote.ui.deck

import androidx.lifecycle.SavedStateHandle
import com.example.wordnote.domain.model.Deck
import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.Word
import com.example.wordnote.ui.word.ViewModelTestBase
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WordPickerViewModelTest : ViewModelTestBase() {

    private val saved = SavedStateHandle(mapOf("deckId" to "d"))

    @Before
    fun seed() {
        decks.decks.value = listOf(DeckSummary(Deck("d", "Du lịch"), newCount = 1))
        words.words.value = listOf(Word("1", "happy"), Word("2", "curious"))
        words.deckMembers.value = mapOf("d" to setOf("1"))
    }

    private fun TestScope.picker(handle: SavedStateHandle = saved) =
        WordPickerViewModel(words, decks, handle).also { collect(it.uiState) }

    private val WordPickerViewModel.loaded
        get() = uiState.value.content as WordPickerContent.Loaded

    private val WordPickerViewModel.checked
        get() = loaded.rows.filter { it.checked }.map { it.word.id }

    @Test
    fun addsAndRemovesInOneCall_once() = runTest {
        val viewModel = picker()
        assertEquals(listOf("1"), viewModel.checked)

        viewModel.onCheckedChange("2", true)
        viewModel.onCheckedChange("1", false)
        assertTrue(decks.calls.isEmpty())
        viewModel.onSave()
        viewModel.onSave()

        assertEquals(listOf("change d add=[2] remove=[1]"), decks.calls)
        assertTrue(viewModel.uiState.value.isDone)
    }

    @Test
    fun togglingBackLeavesNothingToSaveOrDiscard() = runTest {
        val viewModel = picker()

        viewModel.onCheckedChange("1", false)
        viewModel.onCheckedChange("1", true)
        viewModel.onCheckedChange("2", true)
        viewModel.onCheckedChange("2", false)

        assertFalse(viewModel.loaded.hasChanges)
        viewModel.onClose()
        assertFalse(viewModel.uiState.value.isConfirmingDiscard)
        assertTrue(viewModel.uiState.value.isDone)
    }

    @Test
    fun filterFollowsTheSavedMembership_notTheTicks() = runTest {
        val viewModel = picker()
        viewModel.onFilterChange(PickerFilter.NotInDeck)

        viewModel.onCheckedChange("2", true)

        assertEquals(listOf("2"), viewModel.loaded.rows.map { it.word.id })
    }

    @Test
    fun pendingChangesSurviveARecreatedViewModel_andGoneWordsAreNotCounted() = runTest {
        picker().apply {
            onCheckedChange("2", true)
            onCheckedChange("1", false)
        }
        words.words.value = listOf(Word("1", "happy"))

        val restored = picker(SavedStateHandle(saved.keys().associateWith { saved.get<Any?>(it) }))

        assertEquals(emptySet<String>(), restored.loaded.toAdd)
        assertEquals(setOf("1"), restored.loaded.toRemove)
    }

    @Test
    fun saveFailureKeepsTheChanges() = runTest {
        val viewModel = picker()
        viewModel.onCheckedChange("2", true)
        decks.failing = true

        viewModel.onSave()

        assertTrue(viewModel.uiState.value.saveFailed)
        assertEquals(setOf("2"), viewModel.loaded.toAdd)
        assertFalse(viewModel.uiState.value.isDone)
    }

    @Test
    fun closingWithChangesAsksFirst() = runTest {
        val viewModel = picker()
        viewModel.onCheckedChange("2", true)

        viewModel.onClose()
        assertTrue(viewModel.uiState.value.isConfirmingDiscard)
        assertFalse(viewModel.uiState.value.isDone)

        viewModel.onDiscard()
        assertTrue(viewModel.uiState.value.isDone)
        assertTrue(decks.calls.isEmpty())
    }
}
