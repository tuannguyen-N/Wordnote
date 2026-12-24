package com.example.wordnote.ui.component

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.wordnote.R

@Composable
fun DeckNameDialog(
    title: String,
    confirmLabel: String,
    onConfirm: (name: String) -> Unit,
    onDismiss: () -> Unit,
    initialName: String = "",
    isSaving: Boolean = false,
    failed: Boolean = false,
) {
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialName, TextRange(initialName.length)))
    }
    val name = field.text
    val canConfirm = name.isNotBlank() && !isSaving

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            WordnoteTextButton(confirmLabel, { onConfirm(name) }, enabled = canConfirm)
        },
        dismissButton = { WordnoteTextButton(stringResource(R.string.cancel), onDismiss) },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            WordnoteTextField(
                value = field,
                onValueChange = { field = it },
                label = stringResource(R.string.deck_name),
                placeholder = stringResource(R.string.deck_name_hint),
                errorMessage = if (failed) stringResource(R.string.save_failed) else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (canConfirm) onConfirm(name) }),
            )
        },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
    )
}

@PreviewLightDark
@Composable
private fun DeckNameDialogPreview() = ComponentPreview {
    DeckNameDialog(title = "Bộ mới", confirmLabel = "Tạo", onConfirm = {}, onDismiss = {})
}
