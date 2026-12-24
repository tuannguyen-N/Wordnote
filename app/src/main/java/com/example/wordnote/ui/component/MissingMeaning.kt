package com.example.wordnote.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles
import com.example.wordnote.ui.theme.WordnoteTheme

@Composable
fun WarningBlock(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = WordnoteTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.warningContainer)
            .padding(Spacing.l),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onWarningContainer) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(WordnoteIcons.Warning, contentDescription = null)
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = message,
                        style = WordnoteTextStyles.warningBody,
                        modifier = Modifier.padding(top = Spacing.xs),
                    )
                }
            }
        }
        if (action != null) {
            Column(Modifier.padding(start = 34.dp, top = Spacing.m)) { action() }
        }
    }
}

@Composable
internal fun MissingMeaningNote(
    text: String,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(WordnoteIcons.Warning, null, Modifier.size(18.dp), tint = color)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = color,
        )
    }
}

@PreviewLightDark
@Composable
private fun WarningBlockPreview() = ComponentPreview {
    WarningBlock("Chưa có nghĩa tiếng Việt", "Bạn vẫn ôn được bằng định nghĩa tiếng Anh.")
}
