package com.example.wordnote.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.wordnote.R
import com.example.wordnote.ui.theme.Spacing
import kotlinx.coroutines.flow.first

@Composable
fun DeckNameDialog(
    title: String,
    onConfirm: (name: String) -> Unit,
    onDismiss: () -> Unit,
    initialName: String = "",
    isSaving: Boolean = false,
    failed: Boolean = false,
) {
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialName, TextRange(initialName.length)))
    }

    WordnoteDialog(title, onDismiss) {
        val focusRequester = remember { FocusRequester() }
        val windowInfo = LocalWindowInfo.current
        LaunchedEffect(Unit) {
            // The keyboard only opens once the dialog window itself has focus.
            snapshotFlow { windowInfo.isWindowFocused }.first { it }
            focusRequester.requestFocus()
        }
        DeckNameForm(
            field = field,
            onFieldChange = { field = it },
            onConfirm = { onConfirm(field.text) },
            onDismiss = onDismiss,
            canConfirm = field.text.isNotBlank() && !isSaving,
            failed = failed,
            modifier = Modifier.focusRequester(focusRequester),
        )
    }
}

@Composable
private fun DeckNameForm(
    field: TextFieldValue,
    onFieldChange: (TextFieldValue) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    canConfirm: Boolean,
    failed: Boolean,
    modifier: Modifier = Modifier,
) {
    WordnoteTextField(
        value = field,
        onValueChange = onFieldChange,
        label = stringResource(R.string.deck_name),
        modifier = Modifier.padding(top = Spacing.l),
        fieldModifier = modifier,
        placeholder = stringResource(R.string.deck_name_hint),
        errorMessage = if (failed) stringResource(R.string.save_failed) else null,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { if (canConfirm) onConfirm() }),
    )
    PairedDialogActions(
        primaryLabel = stringResource(R.string.save),
        onPrimary = onConfirm,
        secondaryLabel = stringResource(R.string.cancel),
        onSecondary = onDismiss,
        primaryEnabled = canConfirm,
    )
}

@PreviewLightDark
@Composable
private fun DeckNameDialogPreview() = ComponentPreview {
    DialogCard("Đổi tên bộ") {
        DeckNameForm(TextFieldValue("Du lịch hè"), {}, {}, {}, canConfirm = true, failed = false)
    }
}
