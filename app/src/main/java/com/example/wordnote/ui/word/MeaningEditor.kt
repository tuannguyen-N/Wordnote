package com.example.wordnote.ui.word

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.example.wordnote.R
import com.example.wordnote.ui.component.DeckChip
import com.example.wordnote.ui.component.MissingMeaningNote
import com.example.wordnote.ui.component.WarningBlock
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.component.WordnoteTextButton
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.MinTouchTarget
import com.example.wordnote.ui.theme.Spacing

@Composable
internal fun OpenMeaningCard(
    meaning: MeaningForm,
    isPrimary: Boolean,
    hasSeveral: Boolean,
    showPrimaryWarning: Boolean,
    examplesOpen: Boolean,
    onChange: ((MeaningForm) -> MeaningForm) -> Unit,
    onMakePrimary: () -> Unit,
    onRemove: () -> Unit,
    onToggleExamples: () -> Unit,
    vietnameseFocus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .wordnoteCard()
            .padding(start = Spacing.l, end = Spacing.l, top = 18.dp, bottom = Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.l),
    ) {
        if (hasSeveral) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(isPrimary, role = Role.RadioButton, onClick = onMakePrimary)
                    .heightIn(min = MinTouchTarget),
                horizontalArrangement = Arrangement.spacedBy(Spacing.m),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Radio(isPrimary)
                Text(
                    text = stringResource(
                        if (isPrimary) R.string.primary_meaning else R.string.make_primary,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        FormField(
            value = meaning.meaningVi,
            onValueChange = { value -> onChange { it.copy(meaningVi = value) } },
            label = stringResource(R.string.field_vietnamese),
            placeholder = stringResource(R.string.field_vietnamese_hint),
            singleLine = false,
            fieldModifier = Modifier.focusRequester(vietnameseFocus),
        )
        if (meaning.meaningVi.isBlank()) {
            if (isPrimary && showPrimaryWarning) {
                WarningBlock(
                    title = stringResource(R.string.missing_vietnamese),
                    message = stringResource(
                        if (meaning.definitionEn.isBlank()) {
                            R.string.warning_not_studiable
                        } else {
                            R.string.warning_still_studiable
                        },
                    ),
                )
            } else if (!isPrimary && !meaning.isBlank) {
                MissingMeaningNote(stringResource(R.string.missing_vietnamese))
            }
        }
        FormField(
            value = meaning.definitionEn,
            onValueChange = { value -> onChange { it.copy(definitionEn = value) } },
            label = stringResource(R.string.field_definition),
            placeholder = stringResource(R.string.field_definition_hint),
            singleLine = false,
            keyboardOptions = englishKeyboard(KeyboardCapitalization.Sentences, ImeAction.Default),
        )
        PartOfSpeechPicker(meaning, onChange)
        Column {
            ExamplesRow(meaning.exampleCount, examplesOpen, onToggleExamples)
            if (examplesOpen) {
                FormField(
                    value = meaning.examples,
                    onValueChange = { value -> onChange { it.copy(examples = value) } },
                    label = stringResource(R.string.field_examples),
                    placeholder = stringResource(R.string.field_examples_hint),
                    singleLine = false,
                    keyboardOptions = englishKeyboard(
                        KeyboardCapitalization.Sentences,
                        ImeAction.Default,
                    ),
                )
            }
            if (hasSeveral) {
                WordnoteTextButton(stringResource(R.string.remove_meaning), onRemove)
            }
        }
    }
}

@Composable
private fun PartOfSpeechPicker(
    meaning: MeaningForm,
    onChange: ((MeaningForm) -> MeaningForm) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Text(
            text = stringResource(R.string.field_part_of_speech),
            style = MaterialTheme.typography.titleSmall,
        )
        Row(
            modifier = Modifier
                .bleed(Spacing.l)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = Spacing.l),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            PartOfSpeech.entries.forEach { choice ->
                DeckChip(
                    label = stringResource(choice.labelRes),
                    selected = meaning.selectedPartOfSpeech == choice,
                    onSelectedChange = { onChange { it.togglePartOfSpeech(choice) } },
                )
            }
            DeckChip(
                label = stringResource(R.string.pos_other),
                selected = meaning.isOtherPartOfSpeech,
                onSelectedChange = { onChange { it.toggleOtherPartOfSpeech() } },
            )
        }
        if (meaning.isOtherPartOfSpeech) {
            FormField(
                value = meaning.partOfSpeech,
                onValueChange = { value ->
                    onChange { it.copy(partOfSpeech = value, otherPartOfSpeech = true) }
                },
                label = stringResource(R.string.field_other_part_of_speech),
                placeholder = stringResource(R.string.field_other_part_of_speech_hint),
            )
        }
    }
}

private fun Modifier.bleed(horizontal: Dp) = layout { measurable, constraints ->
    val extra = horizontal.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = extra * 2))
    layout(placeable.width - extra * 2, placeable.height) { placeable.place(-extra, 0) }
}

@Composable
private fun ExamplesRow(count: Int, open: Boolean, onToggle: () -> Unit) {
    val state = stringResource(if (open) R.string.state_open else R.string.state_closed)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics { stateDescription = state }
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (count == 0) {
                stringResource(R.string.add_examples)
            } else {
                pluralStringResource(R.plurals.example_count, count, count)
            },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Icon(
            if (open) WordnoteIcons.ExpandLess else WordnoteIcons.ExpandMore,
            contentDescription = null,
        )
    }
}

@Composable
internal fun FoldedMeaningCard(
    meaning: MeaningForm,
    isPrimary: Boolean,
    onMakePrimary: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val makePrimary = stringResource(
        if (isPrimary) R.string.primary_meaning else R.string.make_primary,
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .wordnoteCard()
            .padding(start = 3.dp, end = Spacing.s, top = Spacing.m, bottom = Spacing.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(MinTouchTarget)
                .clip(CircleShape)
                .selectable(isPrimary, role = Role.RadioButton, onClick = onMakePrimary)
                .semantics { contentDescription = makePrimary },
            contentAlignment = Alignment.Center,
        ) { Radio(isPrimary) }
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable(
                    onClickLabel = stringResource(R.string.expand_meaning),
                    role = Role.Button,
                    onClick = onOpen,
                )
                .heightIn(min = MinTouchTarget),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                if (meaning.partOfSpeech.isNotBlank()) {
                    Text(
                        text = meaning.partOfSpeech,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = meaning.meaningVi.ifBlank { meaning.definitionEn }
                        .ifBlank { stringResource(R.string.empty_meaning) },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(Modifier.size(MinTouchTarget), contentAlignment = Alignment.Center) {
                Icon(WordnoteIcons.ExpandMore, contentDescription = null)
            }
        }
    }
}

@Composable
private fun Radio(selected: Boolean) {
    Box(
        Modifier
            .size(22.dp)
            .then(
                if (selected) {
                    Modifier.border(7.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                } else {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
                },
            )
    )
}
