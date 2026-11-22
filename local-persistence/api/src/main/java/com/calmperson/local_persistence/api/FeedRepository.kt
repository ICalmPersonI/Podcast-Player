package com.calmperson.local_persistence.api

import androidx.paging.PagingData
import com.calmperson.local_persistence.api.filter.FeedSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
import com.calmperson.local_persistence.api.model.FeedLocal
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    suspend fun put(vararg feed: FeedLocal)
    suspend fun delete(feed: FeedLocal)
    fun getAll(): Flow<List<FeedLocal>>
    fun getFeeds(orderBy: OrderBy, sortBy: FeedSortBy): Flow<PagingData<FeedLocal>>
    fun findById(id: Long): Flow<FeedLocal?>
    suspend fun findBy(query: String): List<FeedLocal>
    suspend fun deleteById(id: Long)
}