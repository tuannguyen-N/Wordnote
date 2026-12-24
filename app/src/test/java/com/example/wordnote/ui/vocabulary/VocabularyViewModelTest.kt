package com.example.wordnote.ui.vocabulary

import androidx.lifecycle.SavedStateHandle
import com.example.wordnote.domain.model.Deck
import com.example.wordnote.domain.model.DeckSummary
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.MeaningGap
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordProgress
import com.example.wordnote.domain.model.WordStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VocabularyViewModelTest {
    private val words = FakeWordRepository()
    private val decks = FakeDeckRepository()

    private val happy = Word(
        id = "1",
        text = "happy",
        meanings = listOf(Meaning(meaningVi = "vui")),
        progress = WordProgress(intervalDays = 30),
    )
    private val curious = Word(
        id = "2",
        text = "curious",
        meanings = listOf(Meaning(definitionEn = "Wanting to know.")),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(saved: SavedStateHandle = SavedStateHandle()) =
        VocabularyViewModel(words, decks, saved).also {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { it.uiState.collect {} }
        }

    private val VocabularyViewModel.loaded
        get() = uiState.value.content as VocabularyContent.Loaded

    @Test
    fun beforeCollection_stateIsLoading_notEmpty() {
        val viewModel = VocabularyViewModel(words, decks, SavedStateHandle())

        assertEquals(VocabularyContent.Loading, viewModel.uiState.value.content)
    }

    @Test
    fun noSavedWords_isReportedApartFromNothingFound() = runTest {
        val viewModel = viewModel()
        assertTrue(viewModel.loaded.hasNoWords)

        words.words.value = listOf(happy)
        viewModel.onSearchChange("zebra")

        assertEquals(false, viewModel.loaded.hasNoWords)
        assertEquals(emptyList<WordItem>(), viewModel.loaded.words)
        assertEquals("zebra", viewModel.loaded.search)
    }

    @Test
    fun wordsAndDecks_areMappedForTheScreen() = runTest {
        words.words.value = listOf(happy, curious)
        decks.decks.value = listOf(DeckSummary(Deck("d", "Du lịch"), newCount = 2, masteredCount = 1))

        val content = viewModel().loaded

        assertEquals(listOf(DeckItem("d", "Du lịch", 3)), content.decks)
        assertEquals(WordStatus.MASTERED, content.words[0].status)
        assertEquals("vui", content.words[0].vietnameseMeaning)
        assertNull(content.words[1].vietnameseMeaning)
        assertTrue(content.words[1].hasEnglishDefinition)
    }

    @Test
    fun br02_eachFilterAsksForItsOwnQuery() = runTest {
        words.words.value = listOf(happy, curious)
        val viewModel = viewModel()

        viewModel.onFilterChange(VocabularyFilter.MissingVietnamese)

        assertEquals(MeaningGap.MISSING_VIETNAMESE, words.lastQuery?.gap)
        assertEquals(listOf("curious"), viewModel.loaded.words.map { it.text })

        viewModel.onFilterChange(VocabularyFilter.MissingMeaning)

        assertEquals(MeaningGap.MISSING_MEANING, words.lastQuery?.gap)
        assertEquals(emptyList<WordItem>(), viewModel.loaded.words)

        viewModel.onFilterChange(VocabularyFilter.Mastered)

        assertEquals(WordStatus.MASTERED, words.lastQuery?.status)
        assertEquals(listOf("happy"), viewModel.loaded.words.map { it.text })
    }

    @Test
    fun searchAndFilter_surviveARecreatedViewModel() = runTest {
        words.words.value = listOf(happy, curious)
        val saved = SavedStateHandle()
        viewModel(saved).apply {
            onSearchChange("cur")
            onFilterChange(VocabularyFilter.New)
        }

        val restored = viewModel(saved)

        assertEquals("cur", restored.uiState.value.search)
        assertEquals(VocabularyFilter.New, restored.uiState.value.filter)
        assertEquals(listOf("curious"), restored.loaded.words.map { it.text })
    }

    @Test
    fun readFailure_showsError_andRetryReadsAgain() = runTest {
        words.failing = true
        val viewModel = viewModel()
        assertEquals(VocabularyContent.Error, viewModel.uiState.value.content)

        words.failing = false
        viewModel.retry()

        assertTrue(viewModel.uiState.value.content is VocabularyContent.Loaded)
    }
}
