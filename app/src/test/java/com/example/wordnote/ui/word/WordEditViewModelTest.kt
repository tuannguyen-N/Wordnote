package com.example.wordnote.ui.word

import androidx.lifecycle.SavedStateHandle
import com.example.wordnote.domain.model.Meaning
import com.example.wordnote.domain.model.SaveWordResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordEditViewModelTest : ViewModelTestBase() {

    private fun TestScope.viewModel(saved: SavedStateHandle = SavedStateHandle()) =
        WordEditViewModel(words, decks, saved).also { collect(it.uiState) }

    private fun TestScope.editing(): WordEditViewModel {
        words.details.value = mapOf("1" to happy)
        return viewModel(SavedStateHandle(mapOf("wordId" to "1")))
    }

    private val WordEditViewModel.form
        get() = (uiState.value.content as WordEditContent.Editing).form

    @Test
    fun newWord_startsWithTheTypedTextAndTheDeck_andNothingToDiscard() = runTest {
        val viewModel = viewModel(
            SavedStateHandle(mapOf("prefillText" to "curious", "deckId" to "d1")),
        )

        assertEquals("curious", viewModel.form.text)
        assertEquals(setOf("d1"), viewModel.form.deckIds)
        assertFalse(viewModel.uiState.value.hasChanges)

        viewModel.onClose()

        assertEquals(WordEditExit.Close, viewModel.uiState.value.exit)
    }

    @Test
    fun editing_keepsDecksAndMeaningIds() = runTest {
        val viewModel = editing()

        viewModel.onFormChange { it.copy(note = "changed") }
        viewModel.onSave()

        val draft = words.drafts.single()
        assertEquals("1", draft.id)
        assertEquals(setOf("d1", "d2"), draft.deckIds)
        assertEquals(happy.word.meanings, draft.meanings)
        assertEquals("changed", draft.note)
        assertEquals(WordEditExit.Close, viewModel.uiState.value.exit)
    }

    @Test
    fun br03_makingAMeaningPrimaryMovesItFirst_andBlankOnesAreNotSaved() = runTest {
        val viewModel = editing()

        viewModel.onFormChange { it.makePrimary(it.meanings[1].key).addMeaning() }
        viewModel.onSave()

        assertEquals(listOf("m2", "m1"), words.drafts.single().meanings.map { it.id })
    }

    @Test
    fun br03_removingThePrimaryMeaningPromotesTheNext() = runTest {
        val viewModel = editing()

        viewModel.onFormChange { it.removeMeaning(it.meanings[0].key) }
        viewModel.onSave()

        assertEquals(listOf("m2"), words.drafts.single().meanings.map { it.id })
    }

    @Test
    fun theOpenMeaningFollowsAddAndDelete_butNotMakePrimary() = runTest {
        val viewModel = editing()
        fun open() = (viewModel.uiState.value.content as WordEditContent.Editing).openMeaningKey
        val (first, second) = viewModel.form.meanings.map { it.key }
        assertEquals(first, open())

        viewModel.onFormChange { it.makePrimary(second) }
        assertEquals(first, open())
        assertEquals(listOf(first, second), viewModel.form.meanings.map { it.key })

        viewModel.onAddMeaning()
        assertEquals(viewModel.form.meanings.last().key, open())

        viewModel.onRemoveMeaning(open())
        assertEquals(second, open())
    }

    @Test
    fun br07_partOfSpeechIsStoredAsPlainText() = runTest {
        words.details.value = mapOf(
            "1" to happy.copy(
                word = happy.word.copy(meanings = listOf(Meaning("m1", "thán từ", "ôi"))),
            ),
        )
        val viewModel = viewModel(SavedStateHandle(mapOf("wordId" to "1")))
        fun meaning() = viewModel.form.meanings.single()
        fun change(change: (MeaningForm) -> MeaningForm) =
            viewModel.onFormChange { it.updateMeaning(meaning().key, change) }
        assertTrue(meaning().isOtherPartOfSpeech)

        change { it.togglePartOfSpeech(PartOfSpeech.Noun) }
        assertEquals("danh từ", meaning().partOfSpeech)
        assertFalse(meaning().isOtherPartOfSpeech)

        change { it.togglePartOfSpeech(PartOfSpeech.Noun) }
        assertEquals("", meaning().partOfSpeech)

        change { it.toggleOtherPartOfSpeech() }
        assertTrue(meaning().isOtherPartOfSpeech)
        assertNull(meaning().selectedPartOfSpeech)
    }

    @Test
    fun br08_aWordWithoutAnyMeaningCanBeSaved() = runTest {
        val viewModel = viewModel()
        assertFalse(viewModel.uiState.value.canSave)

        viewModel.onFormChange { it.copy(text = "zephyr") }
        assertTrue(viewModel.uiState.value.canSave)
        viewModel.onSave()

        assertEquals(emptyList<Any>(), words.drafts.single().meanings)
    }

    @Test
    fun br01_duplicateAsksBeforeOpening_andKeepsTheForm() = runTest {
        words.saveResult = SaveWordResult.Duplicate("9")
        val viewModel = viewModel()
        viewModel.onFormChange { it.copy(text = " happy ", note = "typed") }

        viewModel.onSave()

        assertEquals(WordEditDialog.Duplicate("9", "happy"), viewModel.uiState.value.dialog)
        assertNull(viewModel.uiState.value.exit)

        viewModel.onDismissDialog()
        assertEquals("typed", viewModel.form.note)
        assertTrue(viewModel.uiState.value.canSave)

        viewModel.onSave()
        viewModel.onOpenExisting("9")
        assertEquals(WordEditExit.OpenExisting("9"), viewModel.uiState.value.exit)
    }

    @Test
    fun br01_duplicateDialogShowsTheSavedWord() = runTest {
        words.saveResult = SaveWordResult.Duplicate("1")
        words.details.value = mapOf("1" to happy)
        val viewModel = viewModel()
        viewModel.onFormChange { it.copy(text = "happy") }

        viewModel.onSave()

        val dialog = viewModel.uiState.value.dialog as WordEditDialog.Duplicate
        assertEquals("happy", dialog.saved?.text)
        assertEquals("vui", dialog.saved?.vietnameseMeaning)
    }

    @Test
    fun br01_duplicateDialogStillOpensWhenTheSavedWordCannotBeRead() = runTest {
        words.saveResult = SaveWordResult.Duplicate("1")
        val viewModel = viewModel()
        viewModel.onFormChange { it.copy(text = "happy") }
        words.readFailing = true

        viewModel.onSave()

        assertEquals(WordEditDialog.Duplicate("1", "happy"), viewModel.uiState.value.dialog)
        assertTrue(viewModel.uiState.value.canSave)
    }

    @Test
    fun unsavedChanges_askBeforeClosing() = runTest {
        val viewModel = editing()

        viewModel.onFormChange { it.toggleDeck("d1", false) }
        viewModel.onClose()

        assertEquals(WordEditDialog.Discard, viewModel.uiState.value.dialog)
        assertNull(viewModel.uiState.value.exit)

        viewModel.onDiscard()
        assertEquals(WordEditExit.Close, viewModel.uiState.value.exit)
        assertTrue(words.drafts.isEmpty())
    }

    @Test
    fun unsavedInput_survivesARecreatedViewModel() = runTest {
        val saved = SavedStateHandle(mapOf("wordId" to "1"))
        words.details.value = mapOf("1" to happy)
        viewModel(saved).onFormChange { it.copy(note = "not saved yet") }

        val restored = viewModel(saved)

        assertEquals("not saved yet", restored.form.note)
        assertTrue(restored.uiState.value.hasChanges)
    }

    @Test
    fun secondSaveTapIsIgnored_alsoAfterSuccess() = runTest {
        words.saveGate = CompletableDeferred()
        val viewModel = viewModel()
        viewModel.onFormChange { it.copy(text = "once") }

        viewModel.onSave()
        viewModel.onSave()
        words.saveGate?.complete(Unit)
        viewModel.onExitHandled()
        viewModel.onSave()

        assertEquals(1, words.drafts.size)
        assertNull(viewModel.uiState.value.exit)
    }

    @Test
    fun saveFailure_keepsTheFormAndCanRetry() = runTest {
        val viewModel = viewModel()
        viewModel.onFormChange { it.copy(text = "once") }
        words.failing = true

        viewModel.onSave()

        assertEquals(SaveError.Failed, viewModel.uiState.value.saveError)
        assertEquals("once", viewModel.form.text)
        assertTrue(viewModel.uiState.value.canSave)
    }

    @Test
    fun missingWord_andLoadFailure_areShown() = runTest {
        val gone = viewModel(SavedStateHandle(mapOf("wordId" to "nope")))
        assertEquals(WordEditContent.NotFound, gone.uiState.value.content)

        words.failing = true
        val broken = viewModel(SavedStateHandle(mapOf("wordId" to "1")))
        assertEquals(WordEditContent.LoadFailed, broken.uiState.value.content)

        words.failing = false
        words.details.value = mapOf("1" to happy)
        broken.retry()
        assertEquals("happy", broken.form.text)
    }

    @Test
    fun br07_changingOnlyTheTextWhileTheDeckListFails_keepsDecksAndMeanings() = runTest {
        decks.failing = true
        val viewModel = editing()

        viewModel.onFormChange { it.copy(text = "happier") }
        viewModel.onSave()

        val draft = words.drafts.single()
        assertEquals("1", draft.id)
        assertEquals("happier", draft.text)
        assertEquals(setOf("d1", "d2"), draft.deckIds)
        assertEquals(happy.word.meanings, draft.meanings)
    }

    @Test
    fun restoredFromSavedValuesOnly_stillAsksBeforeClosing_andSavesTheSameWord() = runTest {
        words.details.value = mapOf("1" to happy)
        val before = SavedStateHandle(mapOf("wordId" to "1"))
        viewModel(before).onFormChange { it.copy(note = "typed") }
        words.details.value = emptyMap()

        val restored = viewModel(
            SavedStateHandle(before.keys().associateWith { before.get<Any?>(it) }),
        )
        restored.onClose()
        assertEquals(WordEditDialog.Discard, restored.uiState.value.dialog)

        restored.onDismissDialog()
        restored.onSave()

        val draft = words.drafts.single()
        assertEquals("1", draft.id)
        assertEquals("typed", draft.note)
        assertEquals(setOf("d1", "d2"), draft.deckIds)
    }

    @Test
    fun closingWhileSaving_isIgnored_andAFailedSaveKeepsTheInput() = runTest {
        words.saveGate = CompletableDeferred()
        val viewModel = viewModel()
        viewModel.onFormChange { it.copy(text = "typed") }
        viewModel.onSave()

        viewModel.onClose()
        assertNull(viewModel.uiState.value.dialog)
        assertNull(viewModel.uiState.value.exit)

        words.failing = true
        words.saveGate?.complete(Unit)

        assertEquals("typed", viewModel.form.text)
        assertNull(viewModel.uiState.value.exit)
        viewModel.onClose()
        assertEquals(WordEditDialog.Discard, viewModel.uiState.value.dialog)
    }
}
