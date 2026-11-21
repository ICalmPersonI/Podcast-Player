package com.calmperson.local_persistence.impl.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.calmperson.local_persistence.impl.entity.FeedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedDao {
    @Query("""
    SELECT * FROM feedentity 
    WHERE author LIKE :prefix || '%' 
       OR title LIKE :prefix || '%' 
       OR description LIKE :prefix || '%'
""")
    suspend fun findByPrefix(prefix: String): List<FeedEntity>
    @Query("SELECT * FROM feedentity")
    fun getAll(): Flow<List<FeedEntity>>
    @Query("SELECT * FROM feedentity WHERE id == :id")
    fun findById(id: Long): Flow<FeedEntity?>
    @Delete
    suspend fun delete(entity: FeedEntity)

    @Query("DELETE FROM feedentity WHERE id == :id")
    suspend fun deleteById(id: Long)
    @Insert
    suspend fun insert(vararg entity: FeedEntity)
}