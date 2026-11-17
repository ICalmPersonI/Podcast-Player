package com.calmperson.local_persistence.api

import com.calmperson.local_persistence.api.model.Feed
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    suspend fun put(vararg feed: Feed)
    suspend fun remove(feed: Feed)
    fun getAll(): Flow<List<Feed>>
    fun findById(id: Long): Flow<Feed?>
    suspend fun findByPrefix(prefix: String): List<Feed>
}