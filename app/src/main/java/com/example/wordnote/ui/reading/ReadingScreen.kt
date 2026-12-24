package com.example.wordnote.ui.reading

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyTabScreen

/** S-12. Not built in step 1. */
@Composable
fun ReadingScreen() {
    EmptyTabScreen(
        title = stringResource(R.string.tab_reading),
        emptyTitle = stringResource(R.string.reading_unavailable_title),
    )
}
