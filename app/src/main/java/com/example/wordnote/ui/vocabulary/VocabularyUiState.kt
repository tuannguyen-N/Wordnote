package com.example.wordnote.ui.vocabulary

import androidx.annotation.StringRes
import com.example.wordnote.R
import com.example.wordnote.domain.model.MeaningGap
import com.example.wordnote.domain.model.WordQuery
import com.example.wordnote.domain.model.WordStatus

enum class VocabularyFilter(
    @param:StringRes val labelRes: Int,
    private val status: WordStatus? = null,
    private val gap: MeaningGap? = null,
) {
    All(R.string.filter_all),
    New(R.string.status_new, status = WordStatus.NEW),
    Learning(R.string.status_learning, status = WordStatus.LEARNING),
    Mastered(R.string.status_mastered, status = WordStatus.MASTERED),
    MissingMeaning(R.string.missing_meaning, gap = MeaningGap.MISSING_MEANING),
    MissingVietnamese(R.string.filter_missing_vietnamese, gap = MeaningGap.MISSING_VIETNAMESE);

    fun toQuery(search: String) = WordQuery(search = search, status = status, gap = gap)
}

data class WordItem(
    val id: String,
    val text: String,
    val status: WordStatus,
    val vietnameseMeaning: String?,
    val hasEnglishDefinition: Boolean,
)

data class DeckItem(val id: String, val name: String, val wordCount: Int)

data class VocabularyUiState(
    val search: String = "",
    val filter: VocabularyFilter = VocabularyFilter.All,
    val content: VocabularyContent = VocabularyContent.Loading,
)

sealed interface VocabularyContent {
    data object Loading : VocabularyContent

    data object Error : VocabularyContent

    data class Loaded(
        val decks: List<DeckItem>,
        val words: List<WordItem>,
        val search: String,
        val filter: VocabularyFilter,
        val hasNoWords: Boolean,
    ) : VocabularyContent
}
