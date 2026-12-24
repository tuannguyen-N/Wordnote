package com.example.wordnote.ui.reading

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyTabScreen
import com.example.wordnote.ui.component.ScreenPreview

@Composable
fun ReadingScreen() {
    EmptyTabScreen(
        title = stringResource(R.string.tab_reading),
        emptyTitle = stringResource(R.string.reading_unavailable_title),
    )
}

@PreviewLightDark
@Composable
private fun ReadingScreenPreview() = ScreenPreview { ReadingScreen() }
