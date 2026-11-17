package com.calmperson.local_persistence.impl

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import com.calmperson.local_persistence.api.PlayerStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlayerStateRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : PlayerStateRepository {

    companion object {
        private val EPISODE_ID = longPreferencesKey("episode_id")
    }

    override suspend fun setEpisodeId(episodeId: Long) {
        dataStore.updateData {
            it.toMutablePreferences().also { pref ->
                pref[EPISODE_ID] = episodeId
            }
        }
    }

    override fun getEpisodeId(): Flow<Long?> = dataStore.data.map { pref -> pref[EPISODE_ID] }

}