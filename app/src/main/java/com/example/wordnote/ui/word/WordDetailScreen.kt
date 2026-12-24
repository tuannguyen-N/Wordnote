package com.example.wordnote.ui.word

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordnote.R
import com.example.wordnote.domain.model.Deck
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.domain.model.WordProgress
import com.example.wordnote.ui.component.ActionChip
import com.example.wordnote.ui.component.CircleIconButton
import com.example.wordnote.ui.component.DelayedContent
import com.example.wordnote.ui.component.EmptyState
import com.example.wordnote.ui.component.LabelChip
import com.example.wordnote.ui.component.MenuAction
import com.example.wordnote.ui.component.OverflowMenu
import com.example.wordnote.ui.component.ReadError
import com.example.wordnote.ui.component.ScreenHeader
import com.example.wordnote.ui.component.ScreenPreview
import com.example.wordnote.ui.component.SectionHeader
import com.example.wordnote.ui.component.SkeletonBar
import com.example.wordnote.ui.component.StatusIcon
import com.example.wordnote.ui.component.WarningBlock
import com.example.wordnote.ui.component.WordListSkeleton
import com.example.wordnote.ui.component.WordnoteIcons
import com.example.wordnote.ui.component.labelRes
import com.example.wordnote.ui.component.loadingSemantics
import com.example.wordnote.ui.component.wordnoteCard
import com.example.wordnote.ui.theme.MinTouchTarget
import com.example.wordnote.ui.theme.Spacing
import com.example.wordnote.ui.theme.WordnoteTextStyles
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun WordDetailRoute(
    onBack: () -> Unit,
    onEdit: (focus: WordEditFocus?) -> Unit,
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
    onEdit: (focus: WordEditFocus?) -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = remember { LocalDate.now() },
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(
            navigationIcon = WordnoteIcons.Back,
            navigationDescription = stringResource(R.string.back),
            onNavigate = { if (!state.isDeleting) onBack() },
        ) {
            if (state.content is WordDetailContent.Loaded) {
                CircleIconButton(
                    WordnoteIcons.Edit,
                    stringResource(R.string.edit),
                    { onEdit(null) },
                )
                OverflowMenu(
                    listOf(
                        MenuAction(
                            stringResource(R.string.delete_word),
                            onDelete,
                            WordnoteIcons.Delete,
                        ),
                    ),
                )
            }
        }
        when (val content = state.content) {
            WordDetailContent.Loading -> DelayedContent { DetailSkeleton() }

            WordDetailContent.LoadFailed ->
                ReadError(stringResource(R.string.word_load_failed), onRetry)

            WordDetailContent.NotFound ->
                EmptyState(title = stringResource(R.string.word_not_found))

            is WordDetailContent.Loaded ->
                Details(content.details, state.deleteFailed, today, onEdit)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Details(
    details: WordDetails,
    deleteFailed: Boolean,
    today: LocalDate,
    onEdit: (focus: WordEditFocus?) -> Unit,
) {
    val word = details.word
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screen)
            .padding(bottom = Spacing.xl),
    ) {
        if (deleteFailed) {
            Text(
                text = stringResource(R.string.delete_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = Spacing.s),
            )
        }
        Headword(word.text, Modifier.fillMaxWidth())
        val partOfSpeech = word.primaryMeaning?.partOfSpeech.orEmpty()
        if (word.ipa.isNotBlank() || partOfSpeech.isNotBlank()) {
            FlowRow(
                modifier = Modifier.padding(top = Spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                if (word.ipa.isNotBlank()) {
                    Text(word.ipa, style = WordnoteTextStyles.phonetic, color = secondary)
                }
                if (partOfSpeech.isNotBlank()) {
                    Text(
                        text = partOfSpeech,
                        style = MaterialTheme.typography.labelMedium,
                        color = secondary,
                    )
                }
            }
        }
        MeaningSection(
            word = word.text,
            meanings = word.meanings,
            warning = { MeaningWarning(word, onEdit) },
            modifier = Modifier.padding(top = Spacing.l),
        )
        ReviewCard(word, today, Modifier.padding(top = Spacing.m))
        Section(stringResource(R.string.decks_section)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                if (details.decks.isEmpty()) {
                    ActionChip(
                        label = stringResource(R.string.add_to_deck),
                        onClick = { onEdit(WordEditFocus.Decks) },
                        icon = WordnoteIcons.Add,
                    )
                } else {
                    details.decks.forEach { LabelChip(it.name) }
                }
            }
        }
        if (word.note.isNotBlank()) {
            Section(stringResource(R.string.field_note)) {
                Text(word.note, style = MaterialTheme.typography.bodyLarge, color = secondary)
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    SectionHeader(title, Modifier.padding(top = Spacing.m))
    content()
}

@Composable
private fun MeaningWarning(word: Word, onEdit: (focus: WordEditFocus?) -> Unit) {
    val primary = word.primaryMeaning ?: Meaning()
    if (primary.meaningVi.isNotBlank()) return
    val hasDefinition = primary.definitionEn.isNotBlank()
    WarningBlock(
        title = stringResource(
            if (hasDefinition) R.string.missing_vietnamese else R.string.missing_meaning,
        ),
        message = stringResource(
            if (hasDefinition) {
                R.string.warning_review_by_definition
            } else {
                R.string.warning_needs_meaning
            },
        ),
        modifier = Modifier.padding(
            top = if (hasDefinition || primary.examples.isNotEmpty()) Spacing.m else 0.dp,
        ),
    ) {
        Button(
            onClick = { onEdit(WordEditFocus.VietnameseMeaning) },
            modifier = Modifier.heightIn(min = MinTouchTarget),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = Spacing.s),
        ) {
            Text(
                text = stringResource(
                    if (hasDefinition) R.string.add_vietnamese else R.string.add_meaning,
                ),
                style = MaterialTheme.typography.titleSmall,
            )
        }
    }
}

@Composable
private fun ReviewCard(word: Word, today: LocalDate, modifier: Modifier = Modifier) {
    val status = word.progress.status
    Row(
        modifier = modifier
            .fillMaxWidth()
            .wordnoteCard()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 20.dp, vertical = Spacing.s)
            .heightIn(min = 64.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusIcon(status, 24.dp)
        Column {
            Text(
                text = stringResource(status.labelRes),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = nextReviewText(nextReview(word, today), today),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun nextReviewText(review: NextReview, today: LocalDate): String = when (review) {
    NextReview.NeedsMeaning -> stringResource(R.string.cannot_review_yet)
    NextReview.NeverReviewed -> stringResource(R.string.never_reviewed)
    NextReview.DueToday -> stringResource(R.string.due_today)
    is NextReview.On -> {
        val pattern = if (review.date.year == today.year) "d/M" else "d/M/yyyy"
        stringResource(
            R.string.next_review_on,
            stringArrayResource(R.array.weekdays)[review.date.dayOfWeek.ordinal],
            review.date.format(DateTimeFormatter.ofPattern(pattern)),
        )
    }
}

@Composable
private fun DetailSkeleton() {
    Column(Modifier.loadingSemantics()) {
        Column(Modifier.padding(horizontal = Spacing.screen).padding(bottom = Spacing.l)) {
            SkeletonBar(0.6f, 32.dp)
            SkeletonBar(0.4f, 14.dp, Modifier.padding(top = Spacing.m))
        }
        WordListSkeleton()
    }
}

private val previewToday = LocalDate.of(2026, 12, 24)

private val previewDetails = WordDetails(
    word = Word(
        id = "1",
        text = "reluctant",
        ipa = "/ɹɪˈlʌktənt/",
        meanings = listOf(
            Meaning(
                id = "a",
                partOfSpeech = "tính từ",
                meaningVi = "miễn cưỡng",
                definitionEn = "Not wanting to take some action; unwilling to do something.",
                examples = listOf("She was reluctant to lend him the money."),
            ),
            Meaning(id = "b", partOfSpeech = "tính từ", definitionEn = "Hard to move."),
        ),
        note = "Hay đi với “to do something”.",
        progress = WordProgress(intervalDays = 4, dueDate = LocalDate.of(2026, 12, 26)),
    ),
    decks = listOf(Deck("d", "Du lịch"), Deck("e", "Từ trong sách")),
)

@Composable
private fun PreviewOf(state: WordDetailUiState) = ScreenPreview {
    WordDetailScreen(state, {}, {}, {}, {}, today = previewToday)
}

@PreviewLightDark
@Composable
private fun WordDetailPreview() = PreviewOf(
    WordDetailUiState(WordDetailContent.Loaded(previewDetails)),
)

@PreviewLightDark
@Composable
private fun WordDetailNoVietnamesePreview() = PreviewOf(
    WordDetailUiState(
        WordDetailContent.Loaded(
            WordDetails(
                Word(
                    id = "2",
                    text = "curious",
                    meanings = listOf(Meaning(definitionEn = "Tending to ask questions.")),
                ),
                emptyList(),
            ),
        ),
    ),
)

@PreviewLightDark
@Preview(fontScale = 2f, widthDp = 360)
@Composable
private fun WordDetailLongWordPreview() = PreviewOf(
    WordDetailUiState(
        WordDetailContent.Loaded(
            WordDetails(Word("3", "pneumonoultramicroscopicsilicovolcanoconiosis"), emptyList()),
        ),
    ),
)

@PreviewLightDark
@Composable
private fun WordDetailLoadingPreview() = ScreenPreview { DetailSkeleton() }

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
