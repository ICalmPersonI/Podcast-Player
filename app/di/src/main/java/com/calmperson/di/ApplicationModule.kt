package com.calmperson.di

import com.calmperson.remote_repository.api.RemoteRepository
import com.calmperson.remote_repository.impl.PodcastIndexService
import com.calmperson.remote_repository.impl.RemoteRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class ApplicationModule {

    @Provides
    @Singleton
    fun provideRemoteRepository(): RemoteRepository {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.podcastindex.org")
            .build()

        return RemoteRepositoryImpl(
            service = retrofit.create(PodcastIndexService::class.java)
        )
    }

}