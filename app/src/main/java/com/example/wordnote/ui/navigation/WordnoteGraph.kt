package com.example.wordnote.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.wordnote.ui.deck.DeckDetailRoute
import com.example.wordnote.ui.deck.WordPickerRoute
import com.example.wordnote.ui.practice.PracticeScreen
import com.example.wordnote.ui.reading.ReadingScreen
import com.example.wordnote.ui.today.TodayScreen
import com.example.wordnote.ui.vocabulary.VocabularyRoute
import com.example.wordnote.ui.word.WordDetailRoute
import com.example.wordnote.ui.word.WordEditFocus
import com.example.wordnote.ui.word.WordEditRoute

typealias VocabularySlot = @Composable (
    onAddWord: (prefillText: String?) -> Unit,
    onOpenWord: (wordId: String) -> Unit,
    onOpenDeck: (deckId: String) -> Unit,
) -> Unit

typealias DeckDetailSlot = @Composable (
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    onAddWord: () -> Unit,
    onPickWords: () -> Unit,
    onOpenWord: (wordId: String) -> Unit,
) -> Unit

typealias WordDetailSlot = @Composable (
    onBack: () -> Unit,
    onEdit: (focus: WordEditFocus?) -> Unit,
    onDeleted: (wordId: String, word: String) -> Unit,
) -> Unit

typealias WordEditSlot = @Composable (
    onClose: () -> Unit,
    onOpenExisting: (wordId: String) -> Unit,
) -> Unit

fun NavGraphBuilder.wordnoteGraph(
    tab: TopLevelTab,
    navController: NavHostController,
    onWordDeleted: (wordId: String, word: String) -> Unit = { _, _ -> },
    deckDetail: DeckDetailSlot = { onBack, onDeleted, onAddWord, onPickWords, onOpenWord ->
        DeckDetailRoute(onBack, onDeleted, onAddWord, onPickWords, onOpenWord)
    },
    wordDetail: WordDetailSlot = { onBack, onEdit, onDeleted ->
        WordDetailRoute(onBack, onEdit, onDeleted)
    },
    wordEdit: WordEditSlot = { onClose, onOpenExisting -> WordEditRoute(onClose, onOpenExisting) },
    vocabulary: VocabularySlot = { onAddWord, onOpenWord, onOpenDeck ->
        VocabularyRoute(onAddWord, onOpenWord, onOpenDeck)
    },
) {
    when (tab) {
        TopLevelTab.Today -> composable<TodayDestination> {
            TodayScreen(
                onAddWord = dropUnlessResumed { navController.navigate(WordEditDestination()) },
            )
        }

        TopLevelTab.Vocabulary -> composable<VocabularyDestination> { entry ->
            fun open(route: Any) {
                if (entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    navController.navigate(route)
                }
            }
            vocabulary(
                { prefillText -> open(WordEditDestination(prefillText = prefillText)) },
                { wordId -> open(WordDetailDestination(wordId)) },
                { deckId -> open(DeckDetailDestination(deckId)) },
            )
        }

        TopLevelTab.Practice -> composable<PracticeDestination> { PracticeScreen() }

        TopLevelTab.Reading -> composable<ReadingDestination> { ReadingScreen() }
    }

    composable<DeckDetailDestination> { entry ->
        val deckId = entry.toRoute<DeckDetailDestination>().deckId
        deckDetail(
            dropUnlessResumed { navController.popBackStack() },
            { navController.popBackStack() },
            dropUnlessResumed { navController.navigate(WordEditDestination(deckId = deckId)) },
            dropUnlessResumed { navController.navigate(WordPickerDestination(deckId)) },
            { wordId ->
                if (entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    navController.navigate(WordDetailDestination(wordId))
                }
            },
        )
    }

    composable<WordPickerDestination> {
        WordPickerRoute(onClose = { navController.popBackStack() })
    }

    composable<WordDetailDestination> { entry ->
        val wordId = entry.toRoute<WordDetailDestination>().wordId
        wordDetail(
            dropUnlessResumed { navController.popBackStack() },
            { focus ->
                if (entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    navController.navigate(
                        WordEditDestination(wordId = wordId, focus = focus?.name),
                    )
                }
            },
            { id, word ->
                onWordDeleted(id, word)
                navController.popBackStack()
            },
        )
    }

    composable<WordEditDestination> {
        wordEdit(
            { navController.popBackStack() },
            { existingId ->
                navController.navigate(WordDetailDestination(existingId)) {
                    popUpTo<WordEditDestination> { inclusive = true }
                }
            },
        )
    }
}
