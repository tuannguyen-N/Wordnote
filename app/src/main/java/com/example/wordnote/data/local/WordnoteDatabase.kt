package com.example.wordnote.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        WordEntity::class,
        MeaningEntity::class,
        WordProgressEntity::class,
        DeckEntity::class,
        WordDeckEntity::class,
    ],
    version = 1,
)
abstract class WordnoteDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao

    abstract fun deckDao(): DeckDao
}
