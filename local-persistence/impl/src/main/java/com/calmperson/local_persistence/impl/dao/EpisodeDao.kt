package com.calmperson.local_persistence.impl.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.RoomRawQuery
import com.calmperson.local_persistence.impl.entity.EpisodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EpisodeDao {

    @Query(
"""
    SELECT * FROM episodeentity 
    WHERE author LIKE '%' || :query || '%' COLLATE NOCASE
       OR title LIKE '%' || :query || '%' COLLATE NOCASE
       OR description LIKE '%' || :query || '%' COLLATE NOCASE
"""
    )
    suspend fun findBy(query: String): List<EpisodeEntity>

    @Query("SELECT * FROM episodeentity WHERE id == :id")
    fun findById(id: Long): Flow<EpisodeEntity?>

    @Query("SELECT * FROM episodeentity")
    fun getAll(): Flow<List<EpisodeEntity>>

    @RawQuery(observedEntities = [EpisodeEntity::class])
    fun getEpisodes(query: RoomRawQuery): PagingSource<Int, EpisodeEntity>

    @Query("SELECT id FROM episodeentity WHERE id IN (:episodeIds)")
    fun observeLikedStatusForIds(episodeIds: List<Long>): Flow<List<Long>>

    @Delete
    suspend fun delete(entity: EpisodeEntity)

    @Query("DELETE FROM episodeentity WHERE id == :id")
    suspend fun deleteById(id: Long)

    @Insert
    suspend fun insert(vararg entity: EpisodeEntity)
}