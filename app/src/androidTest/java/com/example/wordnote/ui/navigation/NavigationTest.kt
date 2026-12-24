package com.example.wordnote.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavHostController
import com.example.wordnote.R
import com.example.wordnote.ui.component.EmptyTabScreen
import com.example.wordnote.ui.theme.WordnoteTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

private const val DECK_STUB = "deck detail"

class NavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val controllers = mutableMapOf<TopLevelTab, NavHostController>()

    @Composable
    private fun App() {
        WordnoteTheme {
            WordnoteApp(
                graph = { tab, controller ->
                    controllers[tab] = controller
                    wordnoteGraph(
                        tab,
                        controller,
                        deckDetail = { _, _, _, _, _ -> Text(DECK_STUB) },
                        wordEdit = { _, _ -> },
                    ) { onAddWord, _, _ ->
                        EmptyTabScreen(
                            title = string(R.string.tab_vocabulary),
                            emptyTitle = "vocabulary stub",
                            onAdd = { onAddWord(null) },
                        )
                    }
                },
            )
        }
    }

    private fun start() = compose.setContent { App() }

    private fun string(@StringRes id: Int) = compose.activity.getString(id)

    private fun tab(tab: TopLevelTab) = compose.onNode(
        hasText(string(tab.labelRes)) and
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab),
    )

    private fun back() {
        // BackHandler is only enabled after recomposition, so wait before pressing Back.
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    private fun openDeck(tab: TopLevelTab) {
        compose.runOnUiThread { controllers.getValue(tab).navigate(DeckDetailDestination("deck")) }
        compose.waitForIdle()
    }

    private fun assertDeckShown() =
        compose.onNodeWithText(DECK_STUB).assertIsDisplayed()

    @Test
    fun startTabIsToday_andBackThereIsNotHandled() {
        start()

        tab(TopLevelTab.Today).assertIsSelected()
        compose.runOnUiThread {
            assertFalse(compose.activity.onBackPressedDispatcher.hasEnabledCallbacks())
        }
    }

    @Test
    fun backAtRootOfAnotherTab_goesToToday() {
        start()
        tab(TopLevelTab.Reading).performClick()

        back()

        tab(TopLevelTab.Today).assertIsSelected()
    }

    @Test
    fun addWord_hidesTheBar_andBackReturnsToTheTab() {
        start()
        tab(TopLevelTab.Vocabulary).performClick()
        compose.onNodeWithContentDescription(string(R.string.add_word)).performClick()

        tab(TopLevelTab.Vocabulary).assertDoesNotExist()
        back()

        tab(TopLevelTab.Vocabulary).assertIsSelected()
    }

    @Test
    fun eachTabKeepsItsBackStack_andTappingItAgainReturnsToRoot() {
        start()
        tab(TopLevelTab.Vocabulary).performClick()
        openDeck(TopLevelTab.Vocabulary)

        tab(TopLevelTab.Today).performClick()
        tab(TopLevelTab.Vocabulary).performClick()
        assertDeckShown()

        tab(TopLevelTab.Vocabulary).performClick()
        compose.onNodeWithText(DECK_STUB).assertDoesNotExist()
    }

    @Test
    fun hiddenTabKeepsItsBackStack_afterTwoRecreations() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { App() }
        tab(TopLevelTab.Vocabulary).performClick()
        openDeck(TopLevelTab.Vocabulary)
        tab(TopLevelTab.Today).performClick()

        restoration.emulateSavedInstanceStateRestore()
        restoration.emulateSavedInstanceStateRestore()
        tab(TopLevelTab.Vocabulary).performClick()

        assertDeckShown()
    }
}
