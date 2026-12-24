package com.example.wordnote.ui.deck

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.wordnote.R
import com.example.wordnote.ui.component.AddButton
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.theme.Spacing

@Composable
fun DeckDetailScreen(onBack: () -> Unit, onAddWord: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column {
            ScreenHeader(
                navigationIcon = WordnoteIcons.Back,
                navigationDescription = stringResource(R.string.back),
                onNavigate = onBack,
                title = stringResource(R.string.deck_detail_title),
            )
            EmptyState(title = stringResource(R.string.screen_unfinished))
        }
        AddButton(
            onClick = onAddWord,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = Spacing.screen, bottom = Spacing.l),
        )
    }
}

@PreviewLightDark
@Composable
private fun DeckDetailScreenPreview() = ScreenPreview { DeckDetailScreen(onBack = {}, onAddWord = {}) }
