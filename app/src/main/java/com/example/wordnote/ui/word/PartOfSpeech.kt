package com.example.wordnote.ui.word

import androidx.annotation.StringRes
import com.example.wordnote.R

enum class PartOfSpeech(val stored: String, @param:StringRes val labelRes: Int) {
    Noun("danh từ", R.string.pos_noun),
    Verb("động từ", R.string.pos_verb),
    Adjective("tính từ", R.string.pos_adjective),
    Adverb("trạng từ", R.string.pos_adverb),
    ;

    companion object {
        fun of(value: String): PartOfSpeech? = entries.find { it.stored == value.trim() }
    }
}
