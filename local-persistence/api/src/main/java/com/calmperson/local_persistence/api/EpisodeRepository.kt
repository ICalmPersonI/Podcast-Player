package com.calmperson.local_persistence.api

import androidx.paging.PagingData
import com.calmperson.local_persistence.api.filter.EpisodeSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
import com.calmperson.local_persistence.api.model.EpisodeLocal
import kotlinx.coroutines.flow.Flow

interface EpisodeRepository {
    suspend fun put(vararg episode: EpisodeLocal)
    suspend fun delete(episode: EpisodeLocal)
    fun getAll(): Flow<List<EpisodeLocal>>
    fun getEpisodes(orderBy: OrderBy, sortBy: EpisodeSortBy): Flow<PagingData<EpisodeLocal>>
    fun observeLikedStatusForIds(episodeIds: List<Long>): Flow<List<Long>>
    fun findById(id: Long): Flow<EpisodeLocal?>
    suspend fun findBy(query: String): List<EpisodeLocal>
    suspend fun deleteById(id: Long)
}