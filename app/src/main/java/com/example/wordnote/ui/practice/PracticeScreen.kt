package com.example.wordnote.ui.practice

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyTabScreen
import com.example.wordnote.ui.component.ScreenPreview

@Composable
fun PracticeScreen() {
    EmptyTabScreen(
        title = stringResource(R.string.tab_practice),
        emptyTitle = stringResource(R.string.practice_unavailable_title),
    )
}

@PreviewLightDark
@Composable
private fun PracticeScreenPreview() = ScreenPreview { PracticeScreen() }
