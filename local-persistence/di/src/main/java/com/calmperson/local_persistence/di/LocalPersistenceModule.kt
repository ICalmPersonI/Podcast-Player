package com.calmperson.local_persistence.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.PlayerStateRepository
import com.calmperson.local_persistence.impl.EpisodeRepositoryImpl
import com.calmperson.local_persistence.impl.FeedRepositoryImpl
import com.calmperson.local_persistence.impl.LocalPersistenceDatabase
import com.calmperson.local_persistence.impl.PlayerStateRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "player_state_store")

@Module
@InstallIn(SingletonComponent::class)
class LocalPersistenceModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): LocalPersistenceDatabase {
        val db = Room
            .databaseBuilder(context, LocalPersistenceDatabase::class.java, "local-persistance-db")
            .build()
        return db
    }

    @Provides
    @Singleton
    fun provideFeedRepository(db: LocalPersistenceDatabase ): FeedRepository {
        return FeedRepositoryImpl(db.feedDao())
    }

    @Provides
    @Singleton
    fun provideEpisodeRepository(db: LocalPersistenceDatabase ): EpisodeRepository {
        return EpisodeRepositoryImpl(db.episodeDao())
    }

    @Provides
    @Singleton
    fun providePlayerStateRepository(@ApplicationContext context: Context): PlayerStateRepository {
        return PlayerStateRepositoryImpl(context.dataStore)
    }

}