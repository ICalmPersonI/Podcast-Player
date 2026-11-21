package com.calmperson.local_persistence.api

import com.calmperson.local_persistence.api.model.FeedLocal
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    suspend fun put(vararg feed: FeedLocal)
    suspend fun delete(feed: FeedLocal)
    fun getAll(): Flow<List<FeedLocal>>
    fun findById(id: Long): Flow<FeedLocal?>
    suspend fun findByPrefix(prefix: String): List<FeedLocal>
    suspend fun deleteById(id: Long)
}