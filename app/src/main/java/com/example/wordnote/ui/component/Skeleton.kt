package com.example.wordnote.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.ui.theme.Spacing

@Composable
internal fun Modifier.loadingSemantics(): Modifier {
    val loading = stringResource(R.string.loading)
    return clearAndSetSemantics {
        contentDescription = loading
        liveRegion = LiveRegionMode.Polite
    }
}

@Composable
internal fun SkeletonBar(widthFraction: Float, height: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(8.dp)),
    )
}

@Composable
internal fun WordListSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier
            .padding(horizontal = Spacing.screen)
            .wordnoteCard()
            .padding(horizontal = Spacing.screen, vertical = Spacing.m),
    ) {
        listOf(0.46f, 0.34f, 0.4f, 0.52f).forEach { width ->
            Column(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(vertical = 14.dp)) {
                SkeletonBar(width, 16.dp)
                SkeletonBar(width - 0.12f, 12.dp, Modifier.padding(top = 10.dp))
            }
        }
    }
}
