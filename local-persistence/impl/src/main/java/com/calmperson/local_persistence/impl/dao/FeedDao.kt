package com.calmperson.local_persistence.impl.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.calmperson.local_persistence.impl.entity.FeedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedDao {
    @Query("SELECT * FROM feedentity")
    fun getAll(): Flow<List<FeedEntity>>
    @Query("SELECT * FROM feedentity WHERE id == :id")
    fun findById(id: Long): FeedEntity?
    @Delete
    fun delete(entity: FeedEntity)
    @Insert
    fun insert(vararg entity: FeedEntity)
}