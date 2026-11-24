package com.calmperson.local_persistence.impl.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.RoomRawQuery
import com.calmperson.local_persistence.impl.entity.FeedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedDao {
    @Query(
"""
    SELECT * FROM feedentity 
    WHERE author LIKE '%' || :query || '%' COLLATE NOCASE
       OR title LIKE '%' || :query || '%' COLLATE NOCASE
       OR description LIKE '%' || :query || '%' COLLATE NOCASE
"""
    )
    suspend fun findBy(query: String): List<FeedEntity>
    @Query("SELECT * FROM feedentity")
    fun getAll(): Flow<List<FeedEntity>>

    @RawQuery(observedEntities = [FeedEntity::class])
    fun getFeeds(query: RoomRawQuery): PagingSource<Int, FeedEntity>

    @Query("SELECT * FROM feedentity WHERE id == :id")
    fun findById(id: Long): Flow<FeedEntity?>
    @Delete
    suspend fun delete(entity: FeedEntity)
    @Query("DELETE FROM feedentity WHERE id == :id")
    suspend fun deleteById(id: Long)
    @Insert
    suspend fun insert(vararg entity: FeedEntity)
}