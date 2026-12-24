package com.example.wordnote.ui.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.wordnote.ui.deck.DeckDetailScreen
import com.example.wordnote.ui.practice.PracticeScreen
import com.example.wordnote.ui.reading.ReadingScreen
import com.example.wordnote.ui.today.TodayScreen
import com.example.wordnote.ui.vocabulary.VocabularyScreen
import com.example.wordnote.ui.word.WordDetailScreen
import com.example.wordnote.ui.word.WordEditScreen

/**
 * The destinations of one tab: its root, plus the screens that any tab can open.
 * `dropUnlessResumed` ignores a second tap while the first navigation is still running.
 */
fun NavGraphBuilder.wordnoteGraph(tab: TopLevelTab, navController: NavHostController) {
    when (tab) {
        TopLevelTab.Today -> composable<TodayRoute> {
            TodayScreen(
                onAddWord = dropUnlessResumed { navController.navigate(WordEditRoute()) },
            )
        }

        TopLevelTab.Vocabulary -> composable<VocabularyRoute> {
            VocabularyScreen(
                onAddWord = dropUnlessResumed { navController.navigate(WordEditRoute()) },
            )
        }

        TopLevelTab.Practice -> composable<PracticeRoute> { PracticeScreen() }

        TopLevelTab.Reading -> composable<ReadingRoute> { ReadingScreen() }
    }

    composable<DeckDetailRoute> { entry ->
        val deckId = entry.toRoute<DeckDetailRoute>().deckId
        DeckDetailScreen(
            onBack = dropUnlessResumed { navController.popBackStack() },
            onAddWord = dropUnlessResumed {
                navController.navigate(WordEditRoute(deckId = deckId))
            },
        )
    }

    composable<WordDetailRoute> { entry ->
        val wordId = entry.toRoute<WordDetailRoute>().wordId
        WordDetailScreen(
            onBack = dropUnlessResumed { navController.popBackStack() },
            onEdit = dropUnlessResumed {
                navController.navigate(WordEditRoute(wordId = wordId))
            },
        )
    }

    composable<WordEditRoute> { entry ->
        WordEditScreen(
            isEditing = entry.toRoute<WordEditRoute>().wordId != null,
            onClose = dropUnlessResumed { navController.popBackStack() },
        )
    }
}
