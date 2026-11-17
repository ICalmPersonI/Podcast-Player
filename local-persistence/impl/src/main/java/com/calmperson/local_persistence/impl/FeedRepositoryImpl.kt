package com.calmperson.local_persistence.impl

import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.Feed
import com.calmperson.local_persistence.impl.dao.FeedDao
import com.calmperson.local_persistence.impl.entity.map.FeedMapper.toEntity
import com.calmperson.local_persistence.impl.entity.map.FeedMapper.toModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FeedRepositoryImpl(
    private val dao: FeedDao
) : FeedRepository {

    override suspend fun put(vararg feed: Feed) {
        val entities = feed.map { it.toEntity() }.toTypedArray()
        dao.insert(*entities)
    }

    override suspend fun remove(feed: Feed) {
        dao.delete(feed.toEntity())
    }

    override fun getAll(): Flow<List<Feed>> {
        return dao.getAll().map { list -> list.map { it.toModel() } }
    }

    override fun findById(id: Long): Flow<Feed?> {
        return dao.findById(id).map { it?.toModel() }
    }

    override suspend fun findByPrefix(prefix: String): List<Feed> {
        return dao.findByPrefix(prefix).map { it.toModel() }
    }

}