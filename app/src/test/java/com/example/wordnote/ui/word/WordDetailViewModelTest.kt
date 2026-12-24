package com.example.wordnote.ui.word

import androidx.lifecycle.SavedStateHandle
import com.example.wordnote.domain.model.RestoreWordResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordDetailViewModelTest : ViewModelTestBase() {

    private fun TestScope.detail(): WordDetailViewModel {
        words.details.value = mapOf("1" to happy)
        return WordDetailViewModel(words, SavedStateHandle(mapOf("wordId" to "1")))
            .also { collect(it.uiState) }
    }

    private fun TestScope.undo(saved: SavedStateHandle = SavedStateHandle()) =
        UndoDeleteViewModel(words, saved).also { collect(it.uiState) }

    @Test
    fun br06_deleteReportsTheWord_andKeepsShowingIt() = runTest {
        val viewModel = detail()

        viewModel.delete()
        viewModel.delete()

        assertEquals(listOf("1"), words.deletedIds)
        assertEquals(DeletedWord("1", "happy"), viewModel.uiState.value.deleted)
        assertEquals(WordDetailContent.Loaded(happy), viewModel.uiState.value.content)
    }

    @Test
    fun deleteFailure_isShown() = runTest {
        val viewModel = detail()
        words.failing = true

        viewModel.delete()

        assertTrue(viewModel.uiState.value.deleteFailed)
        assertNull(viewModel.uiState.value.deleted)
    }

    @Test
    fun br06_undoRestoresTheWord() = runTest {
        val saved = SavedStateHandle()
        undo(saved).onWordDeleted("1", "happy")
        val viewModel = undo(saved)
        assertEquals(DeletedWord("1", "happy"), viewModel.uiState.value.deleted)

        viewModel.undo("1")

        assertEquals(listOf("1"), words.restoredIds)
        assertEquals(UndoDeleteUiState(), viewModel.uiState.value)
    }

    @Test
    fun undoOfAWordSavedAgain_reportsIt() = runTest {
        words.restoreResult = RestoreWordResult.Duplicate("2")
        val viewModel = undo()
        viewModel.onWordDeleted("1", "happy")

        viewModel.undo("1")

        assertEquals(UndoFailure.Duplicate, viewModel.uiState.value.failure)
    }
}
