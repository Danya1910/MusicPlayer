package com.example.musicplayer.data.di

import android.content.Context
import com.example.musicplayer.data.repositoryImpl.AudioOutputRepositoryImpl
import com.example.musicplayer.domain.repository.AudioOutputRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AudioModule {

    @Provides
    @Singleton
    fun provideAudioOutputRepository(
        @ApplicationContext context: Context
    ): AudioOutputRepository {
        return AudioOutputRepositoryImpl(context)
    }
}