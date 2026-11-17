package com.calmperson.local_persistence.api

import kotlinx.coroutines.flow.Flow

interface PlayerStateRepository {
    suspend fun setEpisodeId(episodeId: Long)
    fun getEpisodeId(): Flow<Long?>
}