package com.example.wordnote.ui.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyTabScreen

/** S-02. Reviews arrive in a later step; adding a word already works from here. */
@Composable
fun TodayScreen(onAddWord: () -> Unit) {
    EmptyTabScreen(
        title = stringResource(R.string.tab_today),
        emptyTitle = stringResource(R.string.today_unavailable_title),
        emptyMessage = stringResource(R.string.today_unavailable_message),
        onAdd = onAddWord,
    )
}
