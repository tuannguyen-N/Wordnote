package com.example.wordnote.ui.word

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.wordnote.R
import com.example.wordnote.ui.component.CircleIconButton
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.WordnoteIcons

/** S-05. Placeholder until T1-07. */
@Composable
fun WordDetailScreen(onBack: () -> Unit, onEdit: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            navigationIcon = WordnoteIcons.Back,
            navigationDescription = stringResource(R.string.back),
            onNavigate = onBack,
            title = stringResource(R.string.word_detail_title),
        ) {
            CircleIconButton(WordnoteIcons.Edit, stringResource(R.string.edit), onEdit)
        }
        EmptyState(title = stringResource(R.string.screen_unfinished))
    }
}
