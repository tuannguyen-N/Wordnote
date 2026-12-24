package com.example.wordnote.ui.component

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp

data class PinnedBars(val header: Boolean, val footer: Boolean)

@Composable
fun HeightAware(modifier: Modifier = Modifier, content: @Composable (PinnedBars) -> Unit) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val line = with(LocalDensity.current) { 16.sp.toDp() }
        content(PinnedBars(header = maxHeight >= line * 12, footer = maxHeight >= line * 16))
    }
}
