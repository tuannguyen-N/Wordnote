package com.example.wordnote.ui.word

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.domain.model.Deck
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.model.WordProgress
import com.example.wordnote.ui.component.CircleIconButton
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.LabelChip
import com.example.wordnote.ui.component.MeaningCard
import com.example.wordnote.ui.component.MenuAction
import com.example.wordnote.ui.component.OverflowMenu
import com.example.wordnote.ui.component.PrimaryButton
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.StatusLabel
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun WordDetailRoute(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: (wordId: String, word: String) -> Unit,
    viewModel: WordDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = state.isDeleting) {}
    LaunchedEffect(state.deleted) {
        val deleted = state.deleted ?: return@LaunchedEffect
        viewModel.onDeletedHandled()
        onDeleted(deleted.id, deleted.text)
    }

    WordDetailScreen(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onDelete = viewModel::delete,
        onRetry = viewModel::retry,
    )
}

@Composable
fun WordDetailScreen(
    state: WordDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(
            navigationIcon = WordnoteIcons.Back,
            navigationDescription = stringResource(R.string.back),
            onNavigate = { if (!state.isDeleting) onBack() },
        ) {
            if (state.content is WordDetailContent.Loaded) {
                CircleIconButton(WordnoteIcons.Edit, stringResource(R.string.edit), onEdit)
                OverflowMenu(listOf(MenuAction(stringResource(R.string.delete_word), onDelete)))
            }
        }
        when (val content = state.content) {
            WordDetailContent.Loading -> Box(
                Modifier.fillMaxWidth().padding(Spacing.xxl),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            WordDetailContent.LoadFailed ->
                EmptyState(title = stringResource(R.string.word_load_failed)) {
                    PrimaryButton(stringResource(R.string.retry), onRetry)
                }

            WordDetailContent.NotFound ->
                EmptyState(title = stringResource(R.string.word_not_found))

            is WordDetailContent.Loaded -> Details(content.details, state.deleteFailed)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Details(details: WordDetails, deleteFailed: Boolean) {
    val word = details.word
    val secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screen)
            .padding(bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.l),
    ) {
        if (deleteFailed) {
            Text(
                text = stringResource(R.string.delete_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                text = word.text,
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.semantics { heading() },
            )
            if (word.ipa.isNotBlank()) {
                Text(word.ipa, style = WordnoteTextStyles.phonetic, color = secondaryColor)
            }
            StatusLabel(word.progress.status)
        }
        val primary = word.primaryMeaning ?: Meaning()
        MeaningCard(
            partOfSpeech = primary.partOfSpeech,
            vietnameseMeaning = primary.meaningVi,
            englishDefinition = primary.definitionEn,
            examples = primary.examples,
            isPrimary = true,
        )
        word.meanings.drop(1).forEachIndexed { index, meaning ->
            key(meaning.id ?: index) {
                var expanded by rememberSaveable { mutableStateOf(false) }
                MeaningCard(
                    partOfSpeech = meaning.partOfSpeech,
                    vietnameseMeaning = meaning.meaningVi,
                    englishDefinition = meaning.definitionEn,
                    examples = meaning.examples,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                )
            }
        }
        if (details.decks.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                SectionTitle(stringResource(R.string.decks_section))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    verticalArrangement = Arrangement.spacedBy(Spacing.s),
                ) {
                    details.decks.forEach { LabelChip(it.name) }
                }
            }
        }
        if (word.note.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                SectionTitle(stringResource(R.string.field_note))
                Text(
                    text = word.note,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wordnoteCard()
                        .padding(horizontal = Spacing.screen, vertical = Spacing.l),
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            SectionTitle(stringResource(R.string.next_review))
            Text(
                text = word.progress.dueDate?.format(dateFormat)
                    ?: stringResource(
                        if (word.isStudiable) {
                            R.string.never_reviewed
                        } else {
                            R.string.cannot_review_yet
                        },
                    ),
                style = MaterialTheme.typography.bodyLarge,
                color = secondaryColor,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() },
    )
}

private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private val previewDetails = WordDetails(
    word = Word(
        id = "1",
        text = "reluctant",
        ipa = "/ɹɪˈlʌk.tənt/",
        meanings = listOf(
            Meaning(
                id = "a",
                partOfSpeech = "tính từ",
                meaningVi = "miễn cưỡng",
                definitionEn = "Not wanting to take some action; unwilling.",
                examples = listOf("She was reluctant to lend him the money."),
            ),
            Meaning(id = "b", partOfSpeech = "tính từ", definitionEn = "Hard to move."),
        ),
        note = "Đi với to V.",
        progress = WordProgress(intervalDays = 4, dueDate = LocalDate.of(2026, 12, 28)),
    ),
    decks = listOf(Deck("d", "Du lịch"), Deck("e", "Từ trong sách")),
)

@Composable
private fun PreviewOf(state: WordDetailUiState) = ScreenPreview {
    WordDetailScreen(state, {}, {}, {}, {})
}

@PreviewLightDark
@Composable
private fun WordDetailPreview() = PreviewOf(
    WordDetailUiState(WordDetailContent.Loaded(previewDetails)),
)

@PreviewLightDark
@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun WordDetailNoMeaningPreview() = PreviewOf(
    WordDetailUiState(
        WordDetailContent.Loaded(
            WordDetails(Word("2", "pneumonoultramicroscopicsilicovolcanoconiosis"), emptyList()),
        ),
    ),
)

@PreviewLightDark
@Composable
private fun WordDetailLoadingPreview() = PreviewOf(WordDetailUiState())

@PreviewLightDark
@Composable
private fun WordDetailNotFoundPreview() = PreviewOf(
    WordDetailUiState(WordDetailContent.NotFound),
)

@PreviewLightDark
@Composable
private fun WordDetailLoadFailedPreview() = PreviewOf(
    WordDetailUiState(WordDetailContent.LoadFailed),
)
