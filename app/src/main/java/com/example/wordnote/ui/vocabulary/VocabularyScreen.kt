package com.example.wordnote.ui.vocabulary

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyTabScreen

/** S-03. Placeholder until T1-06. */
@Composable
fun VocabularyScreen(onAddWord: () -> Unit) {
    EmptyTabScreen(
        title = stringResource(R.string.tab_vocabulary),
        emptyTitle = stringResource(R.string.screen_unfinished),
        onAdd = onAddWord,
    )
}
