package com.example.wordnote.ui.navigation

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.ui.word.UndoDeleteViewModel
import com.example.wordnote.ui.word.UndoFailure

@Composable
fun WordnoteRoot(undoViewModel: UndoDeleteViewModel = hiltViewModel()) {
    val state by undoViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val deleted = state.deleted
    val deletedMessage = deleted?.let { stringResource(R.string.word_deleted, it.text) }
    val undoLabel = stringResource(R.string.undo)
    LaunchedEffect(deleted) {
        if (deleted == null || deletedMessage == null) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = deletedMessage,
            actionLabel = undoLabel,
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) {
            undoViewModel.undo(deleted.id)
        } else {
            undoViewModel.forget(deleted.id)
        }
    }

    val failureMessage = state.failure?.let {
        stringResource(
            when (it) {
                UndoFailure.Duplicate -> R.string.undo_failed_duplicate
                UndoFailure.Other -> R.string.undo_failed
            },
        )
    }
    LaunchedEffect(failureMessage) {
        if (failureMessage == null) return@LaunchedEffect
        snackbarHostState.showSnackbar(failureMessage)
        undoViewModel.onFailureShown()
    }

    WordnoteApp(
        snackbarHostState = snackbarHostState,
        graph = { tab, controller ->
            wordnoteGraph(tab, controller, onWordDeleted = undoViewModel::onWordDeleted)
        },
    )
}
