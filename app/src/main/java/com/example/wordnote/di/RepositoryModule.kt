package com.example.wordnote.di

import com.example.wordnote.data.repository.RoomDeckRepository
import com.example.wordnote.data.repository.RoomWordRepository
import com.example.wordnote.domain.repository.DeckRepository
import com.example.wordnote.domain.repository.WordRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Binds
    fun wordRepository(impl: RoomWordRepository): WordRepository

    @Binds
    fun deckRepository(impl: RoomDeckRepository): DeckRepository
}
