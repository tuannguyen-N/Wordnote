package com.example.wordnote.ui.practice

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyTabScreen

/** S-08. Not built in step 1. */
@Composable
fun PracticeScreen() {
    EmptyTabScreen(
        title = stringResource(R.string.tab_practice),
        emptyTitle = stringResource(R.string.practice_unavailable_title),
    )
}
