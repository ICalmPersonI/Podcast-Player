package com.calmperson.podcast_index.di

import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.impl.auth.AuthInterceptor
import com.calmperson.podcast_index.impl.service.PodcastIndexService
import com.calmperson.podcast_index.impl.repo.PodcastIndexRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class PodcastIndexModule {

    @Provides
    @Singleton
    fun providePodcastIndexRepository(): PodcastIndexRepository {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .build()

        val json = Json {
            ignoreUnknownKeys = true
        }
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.podcastindex.org/api/1.0/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

        return PodcastIndexRepositoryImpl(
            service = retrofit.create(PodcastIndexService::class.java)
        )
    }

}