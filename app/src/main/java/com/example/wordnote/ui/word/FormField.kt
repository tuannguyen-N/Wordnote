package com.example.wordnote.ui.word

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import com.example.wordnote.ui.component.WordnoteTextField

@Composable
internal fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        capitalization = KeyboardCapitalization.Sentences,
        imeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
    ),
) {
    // Local text state: a value echoed back through a Flow arrives late and moves the cursor.
    var field by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    WordnoteTextField(
        value = field,
        onValueChange = {
            val changed = it.text != field.text
            field = it
            if (changed) onValueChange(it.text)
        },
        label = label,
        modifier = modifier,
        fieldModifier = fieldModifier,
        placeholder = placeholder,
        singleLine = singleLine,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
    )
}

internal fun englishKeyboard(
    capitalization: KeyboardCapitalization,
    imeAction: ImeAction = ImeAction.Next,
) = KeyboardOptions(
    capitalization = capitalization,
    autoCorrectEnabled = false,
    imeAction = imeAction,
)
