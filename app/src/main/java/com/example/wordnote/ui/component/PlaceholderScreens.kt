package com.example.wordnote.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wordnote.ui.theme.Spacing

/** A tab root that only has a title and an empty state. */
@Composable
internal fun EmptyTabScreen(
    title: String,
    emptyTitle: String,
    emptyMessage: String? = null,
    onAdd: (() -> Unit)? = null,
) {
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screen)
                .padding(bottom = if (onAdd != null) Spacing.fabClearance else 0.dp),
        ) {
            TabHeader(title)
            EmptyState(title = emptyTitle, message = emptyMessage)
        }
        if (onAdd != null) {
            AddButton(
                onClick = onAdd,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = Spacing.screen, bottom = Spacing.l),
            )
        }
    }
}
