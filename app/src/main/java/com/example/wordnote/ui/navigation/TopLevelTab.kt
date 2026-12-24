package com.example.wordnote.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.wordnote.R
import com.example.wordnote.ui.component.WordnoteIcons

/** The four tabs, in the order of the navigation bar. The first one is the start tab. */
enum class TopLevelTab(
    val route: Any,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Today(TodayRoute, R.string.tab_today, WordnoteIcons.Today),
    Vocabulary(VocabularyRoute, R.string.tab_vocabulary, WordnoteIcons.Vocabulary),
    Practice(PracticeRoute, R.string.tab_practice, WordnoteIcons.Practice),
    Reading(ReadingRoute, R.string.tab_reading, WordnoteIcons.Reading),
}
