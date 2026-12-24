package com.example.wordnote.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.ui.theme.MinTouchTarget
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles

@Composable
fun WordnoteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null,
) {
    var fieldState by remember { mutableStateOf(TextFieldValue(value)) }
    val fieldValue = fieldState.copy(text = value)
    WordnoteTextField(
        value = fieldValue,
        onValueChange = {
            fieldState = it
            if (it.text != value) onValueChange(it.text)
        },
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        errorMessage = errorMessage,
        enabled = enabled,
        singleLine = singleLine,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        trailing = trailing,
    )
}

@Composable
fun WordnoteTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
    placeholder: String = "",
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    val borderColor = when {
        errorMessage != null -> colors.error
        focused -> colors.onSurface
        else -> colors.outline
    }
    Column(modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = Spacing.s),
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = fieldModifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = label
                    if (errorMessage != null) error(errorMessage)
                },
            enabled = enabled,
            textStyle = textStyle.copy(color = colors.onSurface),
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(colors.onSurface),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .background(colors.surfaceContainerLowest)
                        .border(
                            width = if (focused || errorMessage != null) 2.dp else 1.dp,
                            color = borderColor,
                            shape = MaterialTheme.shapes.medium,
                        )
                        .heightIn(min = 60.dp)
                        .padding(start = 18.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(top = Spacing.m, bottom = Spacing.m, end = Spacing.m),
                    ) {
                        if (value.text.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        innerTextField()
                    }
                    trailing?.invoke()
                }
            },
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.error,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
    }
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(R.string.search_hint),
    onSearch: () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = placeholder },
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.onSurface),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(colors.surfaceContainerLowest)
                    .border(
                        width = 2.dp,
                        color = if (focused) colors.onSurface else colors.surfaceContainerLowest,
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                    .heightIn(min = 56.dp)
                    .padding(start = Spacing.screen, end = Spacing.s),
                horizontalArrangement = Arrangement.spacedBy(Spacing.m),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(WordnoteIcons.Search, null, tint = colors.onSurfaceVariant)
                Box(Modifier.weight(1f).padding(vertical = Spacing.m)) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    innerTextField()
                }
                if (query.isNotEmpty()) {
                    CircleIconButton(
                        icon = WordnoteIcons.Close,
                        contentDescription = stringResource(R.string.clear_search),
                        onClick = { onQueryChange("") },
                        modifier = Modifier.heightIn(min = MinTouchTarget),
                    )
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun TextFieldsPreview() = ComponentPreview {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
        SearchField(query = "", onQueryChange = {})
        SearchField(query = "reluctant", onQueryChange = {})
        WordnoteTextField(
            value = "curious",
            onValueChange = {},
            label = "Từ tiếng Anh",
            textStyle = WordnoteTextStyles.headwordInput,
        )
        WordnoteTextField("", {}, label = "Ghi chú", placeholder = "Thêm ghi chú")
        WordnoteTextField("", {}, label = "Tên bộ từ", errorMessage = "Nhập tên bộ từ")
    }
}
