package com.calmperson.local_persistence.impl

import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.local_persistence.impl.dao.EpisodeDao
import com.calmperson.local_persistence.impl.entity.map.EpisodeMapper.toEntity
import com.calmperson.local_persistence.impl.entity.map.EpisodeMapper.toModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.collections.map

class EpisodeRepositoryImpl(
    private val dao: EpisodeDao
) : EpisodeRepository {

    override suspend fun put(vararg episode: Episode) {
        val entities = episode.map { it.toEntity() }.toTypedArray()
        dao.insert(*entities)
    }

    override suspend fun remove(episode: Episode) {
        dao.delete(episode.toEntity())
    }

    override fun getAll(): Flow<List<Episode>> {
        return dao.getAll().map { list -> list.map { it.toModel() } }
    }

    override fun observeLikedStatusForIds(episodeIds: List<Long>): Flow<List<Long>> {
        return dao.observeLikedStatusForIds(episodeIds)
    }

    override fun findById(id: Long): Flow<Episode?> {
        return dao.findById(id).map { it?.toModel() }
    }

    override suspend fun findByPrefix(prefix: String): List<Episode> {
        return dao.findByPrefix(prefix).map { it.toModel() }
    }

}