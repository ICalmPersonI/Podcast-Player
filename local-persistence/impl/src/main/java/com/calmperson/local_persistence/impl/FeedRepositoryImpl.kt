package com.calmperson.local_persistence.impl

import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.local_persistence.impl.dao.FeedDao
import com.calmperson.local_persistence.impl.map.FeedMapper.toEntity
import com.calmperson.local_persistence.impl.map.FeedMapper.toModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FeedRepositoryImpl(
    private val dao: FeedDao
) : FeedRepository {

    override suspend fun put(vararg feed: FeedLocal) {
        val entities = feed.map { it.toEntity() }.toTypedArray()
        dao.insert(*entities)
    }

    override suspend fun delete(feed: FeedLocal) {
        dao.delete(feed.toEntity())
    }

    override fun getAll(): Flow<List<FeedLocal>> {
        return dao.getAll().map { list -> list.map { it.toModel() } }
    }

    override fun findById(id: Long): Flow<FeedLocal?> {
        return dao.findById(id).map { it?.toModel() }
    }

    override suspend fun findByPrefix(prefix: String): List<FeedLocal> {
        return dao.findByPrefix(prefix).map { it.toModel() }
    }

    override suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

}