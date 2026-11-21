package com.calmperson.local_persistence.impl.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.calmperson.local_persistence.impl.entity.EpisodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EpisodeDao {

    @Query("""
    SELECT * FROM episodeentity 
    WHERE author LIKE :prefix || '%' 
       OR title LIKE :prefix || '%' 
       OR description LIKE :prefix || '%'
""")
    suspend fun findByPrefix(prefix: String): List<EpisodeEntity>

    @Query("SELECT * FROM episodeentity WHERE id == :id")
    fun findById(id: Long): Flow<EpisodeEntity?>

    @Query("SELECT * FROM episodeentity")
    fun getAll(): Flow<List<EpisodeEntity>>

    @Query("SELECT id FROM episodeentity WHERE id IN (:episodeIds)")
    fun observeLikedStatusForIds(episodeIds: List<Long>): Flow<List<Long>>

    @Delete
    suspend fun delete(entity: EpisodeEntity)

    @Query("DELETE FROM episodeentity WHERE id == :id")
    suspend fun deleteById(id: Long)

    @Insert
    suspend fun insert(vararg entity: EpisodeEntity)
}