package com.example.wordnote.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
    onDismiss: () -> Unit,
) {
    WordnoteDialog(title, onDismiss) {
        DialogMessage(message)
        StackedDialogActions(primaryLabel, onPrimary, secondaryLabel, onSecondary)
    }
}

@PreviewLightDark
@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun ConfirmDialogPreview() = ComponentPreview {
    DialogCard("Bỏ thay đổi?") {
        DialogMessage("Những gì bạn vừa nhập sẽ không được lưu.")
        StackedDialogActions("Sửa tiếp", {}, "Bỏ thay đổi", {})
    }
}
