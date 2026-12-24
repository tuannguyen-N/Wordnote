package com.example.wordnote.ui.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyTabScreen
import com.example.wordnote.ui.component.ScreenPreview

@Composable
fun TodayScreen(onAddWord: () -> Unit) {
    EmptyTabScreen(
        title = stringResource(R.string.tab_today),
        emptyTitle = stringResource(R.string.today_unavailable_title),
        emptyMessage = stringResource(R.string.today_unavailable_message),
        onAdd = onAddWord,
    )
}

@PreviewLightDark
@Composable
private fun TodayScreenPreview() = ScreenPreview { TodayScreen(onAddWord = {}) }
