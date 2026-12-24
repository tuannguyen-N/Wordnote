package com.example.wordnote.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.ui.theme.Spacing

@Composable
fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screen, vertical = Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (actions != null) {
            Column(
                modifier = Modifier.padding(top = Spacing.l),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) { actions() }
        }
    }
}

@PreviewLightDark
@Composable
private fun EmptyStatePreview() = ComponentPreview {
    EmptyState(title = "Bộ này chưa có từ", message = "Thêm từ mới hoặc chọn từ bạn đã lưu.") {
        PrimaryButton("Thêm từ", {})
        SecondaryButton("Chọn từ có sẵn", {})
    }
}

@Composable
internal fun IllustratedEmptyCard(
    drawing: Drawing,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actions: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .wordnoteCard()
            .padding(Spacing.screen),
    ) {
        Illustration(
            drawing = drawing,
            modifier = Modifier
                .padding(top = Spacing.xs)
                .width(176.dp)
                .aspectRatio(drawing.width / drawing.height)
                .align(Alignment.CenterHorizontally),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(top = Spacing.l)
                .semantics { heading() },
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(
            Modifier.padding(top = Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            content = actions,
        )
    }
}

@PreviewLightDark
@Composable
private fun IllustratedEmptyCardPreview() = ComponentPreview {
    IllustratedEmptyCard(Illustrations.notebook, "Chưa có từ nào", "Gặp từ mới ở đâu thì lưu lại ở đây.") {
        PrimaryButton("Thêm từ", {}, Modifier.fillMaxWidth())
    }
}
