package com.example.wordnote.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.wordnote.ui.deck.DeckDetailScreen
import com.example.wordnote.ui.practice.PracticeScreen
import com.example.wordnote.ui.reading.ReadingScreen
import com.example.wordnote.ui.today.TodayScreen
import com.example.wordnote.ui.vocabulary.VocabularyRoute
import com.example.wordnote.ui.word.WordDetailScreen
import com.example.wordnote.ui.word.WordEditScreen

typealias VocabularySlot = @Composable (
    onAddWord: (prefillText: String?) -> Unit,
    onOpenWord: (wordId: String) -> Unit,
    onOpenDeck: (deckId: String) -> Unit,
) -> Unit

fun NavGraphBuilder.wordnoteGraph(
    tab: TopLevelTab,
    navController: NavHostController,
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
        DeckDetailScreen(
            onBack = dropUnlessResumed { navController.popBackStack() },
            onAddWord = dropUnlessResumed {
                navController.navigate(WordEditDestination(deckId = deckId))
            },
        )
    }

    composable<WordDetailDestination> { entry ->
        val wordId = entry.toRoute<WordDetailDestination>().wordId
        WordDetailScreen(
            onBack = dropUnlessResumed { navController.popBackStack() },
            onEdit = dropUnlessResumed {
                navController.navigate(WordEditDestination(wordId = wordId))
            },
        )
    }

    composable<WordEditDestination> { entry ->
        WordEditScreen(
            isEditing = entry.toRoute<WordEditDestination>().wordId != null,
            onClose = dropUnlessResumed { navController.popBackStack() },
        )
    }
}
