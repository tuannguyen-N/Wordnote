package com.example.wordnote.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.wordnote.R
import com.example.wordnote.ui.component.WordnoteIcons

enum class TopLevelTab(
    val route: Any,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Today(TodayDestination, R.string.tab_today, WordnoteIcons.Today),
    Vocabulary(VocabularyDestination, R.string.tab_vocabulary, WordnoteIcons.Vocabulary),
    Practice(PracticeDestination, R.string.tab_practice, WordnoteIcons.Practice),
    Reading(ReadingDestination, R.string.tab_reading, WordnoteIcons.Reading),
}
