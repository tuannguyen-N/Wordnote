package com.example.wordnote.ui.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { WordnoteTextButton(confirmLabel, onConfirm) },
        dismissButton = { WordnoteTextButton(dismissLabel, onDismiss) },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyLarge) },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@PreviewLightDark
@Composable
private fun ConfirmDialogPreview() = ComponentPreview {
    ConfirmDialog(
        title = "Bỏ thay đổi?",
        message = "Những gì bạn vừa nhập sẽ không được lưu.",
        confirmLabel = "Bỏ",
        onConfirm = {},
        dismissLabel = "Sửa tiếp",
        onDismiss = {},
    )
}
