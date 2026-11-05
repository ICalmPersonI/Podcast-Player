package com.calmperson.local_persistence.impl.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.calmperson.local_persistence.impl.entity.EpisodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EpisodeDao {
    @Query("SELECT * FROM episodeentity")
    fun getAll(): Flow<List<EpisodeEntity>>
    @Delete
    fun delete(entity: EpisodeEntity)
    @Insert
    fun insert(vararg entity: EpisodeEntity)
}