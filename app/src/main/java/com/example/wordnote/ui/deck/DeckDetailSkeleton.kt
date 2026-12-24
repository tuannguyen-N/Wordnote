package com.example.wordnote.ui.deck

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wordnote.ui.component.SkeletonBar
import com.example.wordnote.ui.component.WordListSkeleton
import com.example.wordnote.ui.component.loadingSemantics
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.Spacing

@Composable
internal fun DeckDetailSkeleton() {
    Column(
        Modifier.loadingSemantics(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = Spacing.screen)
                .fillMaxWidth()
                .wordnoteCard()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(Spacing.l),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .width(120.dp)
                    .height(101.dp)
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small),
            )
            Column(Modifier.weight(1f)) {
                SkeletonBar(0.7f, 16.dp)
                SkeletonBar(0.4f, 12.dp, Modifier.padding(top = 10.dp))
            }
        }
        WordListSkeleton()
    }
}
