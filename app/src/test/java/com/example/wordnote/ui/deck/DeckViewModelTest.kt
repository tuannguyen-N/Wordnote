package com.example.wordnote.ui.deck

import androidx.lifecycle.SavedStateHandle
import com.example.wordnote.domain.model.Deck
import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.Word
import com.example.wordnote.ui.vocabulary.VocabularyViewModel
import com.example.wordnote.ui.word.ViewModelTestBase
import com.example.wordnote.ui.word.WordDetailViewModel
import com.example.wordnote.ui.word.WordEditContent
import com.example.wordnote.ui.word.WordEditViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeckViewModelTest : ViewModelTestBase() {

    private val args get() = SavedStateHandle(mapOf("deckId" to "d"))

    private fun seed() {
        decks.decks.value = listOf(DeckSummary(Deck("d", "Du lịch"), newCount = 1))
        words.words.value = listOf(Word("1", "happy"), Word("2", "curious"))
        words.deckMembers.value = mapOf("d" to setOf("1"))
    }

    private fun TestScope.detail(): DeckDetailViewModel {
        seed()
        return DeckDetailViewModel(words, decks, args).also { collect(it.uiState) }
    }

    private val DeckDetailViewModel.loaded
        get() = uiState.value.content as DeckDetailContent.Loaded

    @Test
    fun showsOnlyTheDecksWords() = runTest {
        val viewModel = detail()

        assertEquals("Du lịch", viewModel.loaded.name)
        assertEquals(listOf("happy"), viewModel.loaded.words.map { it.text })
    }

    @Test
    fun rename_ignoresABlankName_andKeepsTheDialogOnFailure() = runTest {
        val viewModel = detail()
        viewModel.onRename()

        viewModel.onConfirmRename("  ")
        assertTrue(decks.calls.isEmpty())

        decks.failing = true
        viewModel.onConfirmRename("Mới")
        assertEquals(DeckNameState(failed = true), viewModel.uiState.value.rename)

        decks.failing = false
        viewModel.onConfirmRename("Mới")
        assertNull(viewModel.uiState.value.rename)
        assertEquals("Mới", viewModel.loaded.name)
    }

    @Test
    fun br05_deleteAsksFirst_andNeverDeletesWords() = runTest {
        val viewModel = detail()

        viewModel.onConfirmDelete()
        assertTrue(decks.calls.isEmpty())

        viewModel.onAskDelete()
        viewModel.onConfirmDelete()
        viewModel.onConfirmDelete()

        assertEquals(listOf("delete d"), decks.calls)
        assertTrue(viewModel.uiState.value.isDeleted)
        assertEquals("Du lịch", viewModel.loaded.name)
        assertTrue(words.deletedIds.isEmpty())
    }

    @Test
    fun removingAWordFromTheDeck_keepsTheWord() = runTest {
        val viewModel = detail()

        viewModel.onAskRemove("1", "happy")
        viewModel.onConfirmRemove()

        assertEquals(listOf("change d add=[] remove=[1]"), decks.calls)
        assertTrue(words.deletedIds.isEmpty())
    }

    @Test
    fun picker_listsWordsOutsideTheDeck_andAddsTheSelectionOnce() = runTest {
        seed()
        val saved = args
        val first = WordPickerViewModel(words, decks, saved).also { collect(it.uiState) }
        val content = first.uiState.value.content as WordPickerContent.Loaded
        assertEquals(listOf("curious"), content.words.map { it.text })
        first.onSelectedChange("2", true)

        val restored = WordPickerViewModel(words, decks, saved).also { collect(it.uiState) }
        assertEquals(setOf("2"), restored.uiState.value.selectedIds)
        restored.onConfirm()
        restored.onConfirm()

        assertEquals(listOf("change d add=[2] remove=[]"), decks.calls)
        assertTrue(restored.uiState.value.isDone)
    }

    @Test
    fun deckCreatedInTheEditor_isSelected_andTypedTextStays() = runTest {
        val viewModel = WordEditViewModel(words, decks, SavedStateHandle())
            .also { collect(it.uiState) }
        viewModel.onFormChange { it.copy(text = "typed") }
        viewModel.onNewDeck()

        viewModel.onConfirmDeck("Sách")

        val form = (viewModel.uiState.value.content as WordEditContent.Editing).form
        assertEquals("typed", form.text)
        assertEquals(setOf("deck-1"), form.deckIds)
        assertNull(viewModel.uiState.value.newDeck)
    }

    @Test
    fun vocabulary_createsADeckOnceForADoubleTap() = runTest {
        decks.gate = CompletableDeferred()
        val viewModel = VocabularyViewModel(words, decks, SavedStateHandle())
            .also { collect(it.uiState) }
        viewModel.onNewDeck()

        viewModel.onConfirmDeck("Sách")
        viewModel.onConfirmDeck("Sách")
        decks.gate?.complete(Unit)

        assertEquals(listOf("create Sách"), decks.calls)
        assertNull(viewModel.uiState.value.newDeck)
    }

    @Test
    fun wordDetail_reportsDeletingUntilItFinishes() = runTest {
        words.details.value = mapOf("1" to happy)
        val viewModel = WordDetailViewModel(words, SavedStateHandle(mapOf("wordId" to "1")))
            .also { collect(it.uiState) }
        assertFalse(viewModel.uiState.value.isDeleting)

        viewModel.delete()

        assertTrue(viewModel.uiState.value.isDeleting)
    }
}
