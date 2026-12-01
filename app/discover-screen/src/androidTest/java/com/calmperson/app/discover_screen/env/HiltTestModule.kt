package com.calmperson.app.discover_screen.env

import com.calmperson.podcast_index.api.PodcastIndexRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.mockk.mockk
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class HiltTestModule {

    @Singleton
    @Provides
    fun providePodcastIndexRepository(): PodcastIndexRepository = mockk<PodcastIndexRepository>()
}