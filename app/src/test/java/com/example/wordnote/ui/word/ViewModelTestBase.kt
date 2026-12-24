package com.example.wordnote.ui.word

import com.example.wordnote.domain.model.Deck
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.Word
import com.example.wordnote.domain.model.WordDetails
import com.example.wordnote.ui.vocabulary.FakeDeckRepository
import com.example.wordnote.ui.vocabulary.FakeWordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before

@OptIn(ExperimentalCoroutinesApi::class)
abstract class ViewModelTestBase {
    protected val words = FakeWordRepository()
    protected val decks = FakeDeckRepository()

    protected val happy = WordDetails(
        word = Word(
            id = "1",
            text = "happy",
            ipa = "/ˈhæpi/",
            meanings = listOf(
                Meaning("m1", "tính từ", "vui", "Glad.", listOf("One.", "Two.")),
                Meaning("m2", meaningVi = "may mắn"),
            ),
            note = "note",
        ),
        decks = listOf(Deck("d1", "Du lịch"), Deck("d2", "Sách")),
    )

    @Before
    fun setUpMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    protected fun TestScope.collect(flow: Flow<*>) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect {} }
    }
}
