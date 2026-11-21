package com.calmperson.local_persistence.api

import com.calmperson.local_persistence.api.model.EpisodeLocal
import kotlinx.coroutines.flow.Flow

interface EpisodeRepository {
    suspend fun put(vararg episode: EpisodeLocal)
    suspend fun delete(episode: EpisodeLocal)
    fun getAll(): Flow<List<EpisodeLocal>>
    fun observeLikedStatusForIds(episodeIds: List<Long>): Flow<List<Long>>
    fun findById(id: Long): Flow<EpisodeLocal?>
    suspend fun findByPrefix(prefix: String): List<EpisodeLocal>
    suspend fun deleteById(id: Long)
}