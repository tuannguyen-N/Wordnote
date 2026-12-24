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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles
import com.example.wordnote.ui.theme.WordnoteTheme

/**
 * BR-08 warning block for a primary meaning without Vietnamese.
 *
 * The explanation depends on the screen, so the caller gives it. `input` is the optional field
 * for typing the meaning, usually a [WordnoteTextField].
 */
@Composable
fun MissingVietnameseWarning(
    modifier: Modifier = Modifier,
    message: String? = null,
    input: (@Composable () -> Unit)? = null,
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
                        text = stringResource(R.string.missing_vietnamese),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (message != null) {
                        Text(
                            text = message,
                            style = WordnoteTextStyles.warningBody,
                            modifier = Modifier.padding(top = Spacing.xs),
                        )
                    }
                }
            }
            if (input != null) {
                Column(Modifier.padding(top = 14.dp)) { input() }
            }
        }
    }
}

/** Short inline note, shown right where a meaning is missing. */
@Composable
internal fun MissingMeaningNote(
    text: String,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true,
) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showIcon) {
            Icon(WordnoteIcons.Warning, null, Modifier.size(18.dp), tint = color)
        }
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
private fun MissingVietnameseWarningPreview() = ComponentPreview {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
        MissingVietnameseWarning()
        MissingVietnameseWarning(
            message = "Từ điển chỉ có định nghĩa tiếng Anh cho nghĩa chính. " +
                "Bạn vẫn lưu và ôn được.",
        ) {
            WordnoteTextField(
                value = "",
                onValueChange = {},
                label = "Nghĩa tiếng Việt (không bắt buộc)",
                placeholder = "Ví dụ: tò mò",
            )
        }
    }
}
