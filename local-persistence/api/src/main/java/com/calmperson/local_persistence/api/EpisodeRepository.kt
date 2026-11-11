package com.calmperson.local_persistence.api

import com.calmperson.local_persistence.api.model.Episode
import kotlinx.coroutines.flow.Flow

interface EpisodeRepository {
    fun put(vararg episode: Episode)
    fun remove(episode: Episode)
    fun getAll(): Flow<List<Episode>>
    fun observeLikedStatusForIds(episodeIds: List<Long>): Flow<List<Long>>
    fun findById(id: Long): Flow<Episode?>
    fun findByPrefix(prefix: String): List<Episode>
}