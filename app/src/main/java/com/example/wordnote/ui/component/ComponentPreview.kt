package com.example.wordnote.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTheme

@Composable
internal fun ComponentPreview(content: @Composable () -> Unit) {
    WordnoteTheme {
        Surface {
            Box(Modifier.padding(Spacing.screen)) { content() }
        }
    }
}

@Composable
internal fun ScreenPreview(content: @Composable () -> Unit) {
    WordnoteTheme {
        Surface(content = content)
    }
}
