package com.example.wordnote.ui.word

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import com.example.wordnote.R
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.component.englishText
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.Spacing

@Composable
internal fun MeaningSection(
    word: String,
    meanings: List<Meaning>,
    warning: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = meanings.firstOrNull() ?: Meaning()
    val others = meanings.drop(1)
    var othersOpen by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier
            .fillMaxWidth()
            .wordnoteCard()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp)
            .padding(bottom = if (others.isEmpty()) 20.dp else 10.dp),
    ) {
        PrimaryMeaning(word, primary)
        warning()
        if (others.isNotEmpty()) {
            val expandedState = stringResource(
                if (othersOpen) R.string.state_open else R.string.state_closed,
            )
            Row(
                modifier = Modifier
                    .padding(top = Spacing.s)
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { othersOpen = !othersOpen }
                    .semantics { stateDescription = expandedState }
                    .heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = pluralStringResource(
                        R.plurals.other_meanings,
                        others.size,
                        others.size,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    if (othersOpen) WordnoteIcons.ExpandLess else WordnoteIcons.ExpandMore,
                    contentDescription = null,
                )
            }
            if (othersOpen) {
                others.forEach { OtherMeaning(word, it) }
            }
        }
    }
}

@Composable
private fun PrimaryMeaning(word: String, meaning: Meaning) {
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    Column {
        if (meaning.meaningVi.isNotBlank()) {
            Text(meaning.meaningVi, style = MaterialTheme.typography.headlineMedium)
            if (meaning.definitionEn.isNotBlank()) {
                Text(
                    text = englishText(meaning.definitionEn),
                    style = MaterialTheme.typography.bodyLarge,
                    color = secondary,
                    modifier = Modifier.padding(top = Spacing.xs),
                )
            }
        } else if (meaning.definitionEn.isNotBlank()) {
            Text(englishText(meaning.definitionEn), style = MaterialTheme.typography.titleLarge)
        }
        Examples(word, meaning.examples)
    }
}

@Composable
private fun OtherMeaning(word: String, meaning: Meaning) {
    Column(Modifier.padding(top = Spacing.m, bottom = Spacing.s)) {
        if (meaning.partOfSpeech.isNotBlank()) {
            Text(
                text = meaning.partOfSpeech,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (meaning.meaningVi.isNotBlank()) {
            Text(meaning.meaningVi, style = MaterialTheme.typography.titleMedium)
        }
        if (meaning.definitionEn.isNotBlank()) {
            Text(
                text = englishText(meaning.definitionEn),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Examples(word, meaning.examples)
    }
}

@Composable
private fun Examples(word: String, examples: List<String>) {
    if (examples.isEmpty()) return
    Column(
        Modifier.padding(top = Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        examples.forEach { sentence ->
            val text = buildAnnotatedString {
                pushStyle(SpanStyle(localeList = LocaleList("en")))
                append(sentence)
                occurrences(sentence, word).forEach {
                    addStyle(SpanStyle(fontWeight = FontWeight.Bold), it.first, it.last + 1)
                }
                pop()
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                    .padding(horizontal = 18.dp, vertical = Spacing.l),
            )
        }
    }
}
