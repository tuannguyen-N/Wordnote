package com.example.wordnote.di

import android.content.Context
import androidx.room.Room
import com.example.wordnote.data.local.WordnoteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    // No destructive fallback: a schema change without a migration must fail, not erase words.
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): WordnoteDatabase =
        Room.databaseBuilder(context, WordnoteDatabase::class.java, "wordnote.db").build()

    @Provides
    fun clock(): Clock = Clock.systemUTC()
}
