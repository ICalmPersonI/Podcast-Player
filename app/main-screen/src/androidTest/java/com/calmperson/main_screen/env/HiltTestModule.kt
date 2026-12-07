package com.calmperson.main_screen.env

import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.PlayerStateRepository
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


    @Singleton
    @Provides
    fun providePlayerStateRepository(): PlayerStateRepository = mockk<PlayerStateRepository>()

    @Singleton
    @Provides
    fun provideFeedRepository(): FeedRepository = mockk<FeedRepository>()

    @Singleton
    @Provides
    fun provideEpisodeRepository(): EpisodeRepository = mockk<EpisodeRepository>()

}