package com.example.wordnote.ui.word

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UndoDeleteViewModelTest : ViewModelTestBase() {

    private fun TestScope.viewModel() =
        UndoDeleteViewModel(words, SavedStateHandle()).also { collect(it.uiState) }

    @Test
    fun br06_twoDeletions_offerTheLatest_evenWhenTheFirstSnackbarGoesAway() = runTest {
        val viewModel = viewModel()

        viewModel.onWordDeleted("1", "happy")
        viewModel.onWordDeleted("2", "sad")
        viewModel.forget("1")
        assertEquals(DeletedWord("2", "sad"), viewModel.uiState.value.deleted)

        viewModel.forget("2")

        assertNull(viewModel.uiState.value.deleted)
        assertEquals(emptyList<String>(), words.restoredIds)
    }

    @Test
    fun br06_failedUndo_isReportedOnce() = runTest {
        words.failing = true
        val viewModel = viewModel()
        viewModel.onWordDeleted("1", "happy")

        viewModel.undo("1")
        assertEquals(UndoDeleteUiState(failure = UndoFailure.Other), viewModel.uiState.value)

        viewModel.onFailureShown()
        assertEquals(UndoDeleteUiState(), viewModel.uiState.value)
    }
}
