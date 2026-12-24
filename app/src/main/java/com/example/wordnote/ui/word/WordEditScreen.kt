package com.example.wordnote.ui.word

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.WordnoteIcons

@Composable
fun WordEditScreen(isEditing: Boolean, onClose: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            navigationIcon = WordnoteIcons.Close,
            navigationDescription = stringResource(R.string.close),
            onNavigate = onClose,
            title = stringResource(if (isEditing) R.string.edit_word else R.string.add_word),
        )
        EmptyState(title = stringResource(R.string.screen_unfinished))
    }
}

@PreviewLightDark
@Composable
private fun WordAddScreenPreview() = ScreenPreview { WordEditScreen(isEditing = false, onClose = {}) }

@PreviewLightDark
@Composable
private fun WordEditScreenPreview() = ScreenPreview { WordEditScreen(isEditing = true, onClose = {}) }
