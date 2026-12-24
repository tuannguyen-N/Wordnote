package com.example.wordnote.ui.word

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.WordnoteIcons

/** S-06. Placeholder until T1-07, which also adds the unsaved-changes confirmation. */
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
