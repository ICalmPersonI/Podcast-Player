package com.calmperson.local_persistence.impl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.RoomRawQuery
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.filter.FeedSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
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

    override fun getFeeds(orderBy: OrderBy, sortBy: FeedSortBy): Flow<PagingData<FeedLocal>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                val column = when (sortBy) {
                    FeedSortBy.TITLE -> "title"
                    FeedSortBy.AUTHOR -> "author"
                    FeedSortBy.SAVED_DATE -> "savedAt"
                }

                val direction = when (orderBy) {
                    OrderBy.ASCEND -> "ASC"
                    OrderBy.DESCEND -> "DESC"
                }

                val query = RoomRawQuery(
                    "SELECT * FROM feedentity ORDER BY $column $direction"
                )
                dao.getFeeds(query)
            }
        ).flow.map { pagingData -> pagingData.map { it.toModel() }  }
    }

    override fun findById(id: Long): Flow<FeedLocal?> {
        return dao.findById(id).map { it?.toModel() }
    }

    override suspend fun findBy(query: String): List<FeedLocal> {
        return dao.findBy(query).map { it.toModel() }
    }

    override suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

}