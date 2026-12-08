package com.calmperson.podcast_index.di

import android.util.Log
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkErrorLogger
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.impl.auth.RetrofitFactory
import com.calmperson.podcast_index.impl.repo.PodcastIndexRepositoryImpl
import com.calmperson.podcast_index.impl.service.PodcastIndexService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class PodcastIndexModule {

    @Provides
    @Singleton
    fun providePodcastIndexRepository(): PodcastIndexRepository {
        val retrofit = RetrofitFactory
            .createRetrofit("https://api.podcastindex.org/api/1.0/")

        return PodcastIndexRepositoryImpl(
            service = retrofit.create(PodcastIndexService::class.java),
            logger = object : NetworkErrorLogger {
                val tag = PodcastIndexRepository::class.simpleName!!
                override fun log(error: NetworkError) {
                    when (error) {
                        NetworkError.Connection -> {
                            Log.w(tag, "Network error: No internet connection")
                        }

                        NetworkError.Timeout -> {
                            Log.w(tag, "Network error: Request timeout")
                        }

                        NetworkError.Serialization -> {
                            Log.e(tag, "Network error: Response serialization failed")
                        }

                        is NetworkError.Api -> {
                            Log.e(tag, "Network error: API error. Description: ${error.description}")
                        }

                        is NetworkError.EmptyBody -> {
                            Log.w(tag,
                                "Network error: Empty response body. " +
                                        "Code: ${error.code}, Message: ${error.message}"
                            )
                        }

                        is NetworkError.Http -> {
                            val message = "Network error: HTTP ${error.code}. " +
                                    "Message: ${error.message}"

                            if (error.code == 429 || error.code in 500..599) {
                                Log.w(tag, message)
                            } else {
                                Log.e(tag, message)
                            }
                        }

                        is NetworkError.Unknown -> {
                            Log.e(tag, "Network error: Unknown exception", error.cause)
                        }
                    }
                }
            }
        )
    }


}