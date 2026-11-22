package com.calmperson.local_persistence.impl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.RoomRawQuery
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.filter.EpisodeSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.local_persistence.impl.dao.EpisodeDao
import com.calmperson.local_persistence.impl.map.EpisodeMapper.toEntity
import com.calmperson.local_persistence.impl.map.EpisodeMapper.toModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.collections.map

class EpisodeRepositoryImpl(
    private val dao: EpisodeDao
) : EpisodeRepository {

    override suspend fun put(vararg episode: EpisodeLocal) {
        val entities = episode.map { it.toEntity() }.toTypedArray()
        dao.insert(*entities)
    }

    override suspend fun delete(episode: EpisodeLocal) {
        dao.delete(episode.toEntity())
    }

    override fun getAll(): Flow<List<EpisodeLocal>> {
        return dao.getAll().map { list -> list.map { it.toModel() } }
    }

    override fun getEpisodes(orderBy: OrderBy, sortBy: EpisodeSortBy): Flow<PagingData<EpisodeLocal>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                val column = when (sortBy) {
                    EpisodeSortBy.TITLE -> "title"
                    EpisodeSortBy.AUTHOR -> "author"
                    EpisodeSortBy.SAVED_DATE -> "savedAt"
                    EpisodeSortBy.RELEASE_DATE -> "publishedAt"
                }

                val direction = when (orderBy) {
                    OrderBy.ASCEND -> "ASC"
                    OrderBy.DESCEND -> "DESC"
                }

                val query = RoomRawQuery(
                    "SELECT * FROM episodeentity ORDER BY $column $direction"
                )
                dao.getEpisodes(query)
            }
        ).flow.map { pagingData -> pagingData.map { it.toModel() }  }
    }

    override fun observeLikedStatusForIds(episodeIds: List<Long>): Flow<List<Long>> {
        return dao.observeLikedStatusForIds(episodeIds)
    }

    override fun findById(id: Long): Flow<EpisodeLocal?> {
        return dao.findById(id).map { it?.toModel() }
    }

    override suspend fun findBy(query: String): List<EpisodeLocal> {
        return dao.findBy(query).map { it.toModel() }
    }

    override suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

}