package com.calmperson.local_persistence.impl

import androidx.room.Database
import androidx.room.RoomDatabase
import com.calmperson.local_persistence.impl.dao.EpisodeDao
import com.calmperson.local_persistence.impl.dao.FeedDao
import com.calmperson.local_persistence.impl.entity.EpisodeEntity
import com.calmperson.local_persistence.impl.entity.FeedEntity

@Database(entities = [FeedEntity::class, EpisodeEntity::class], version = 1)
abstract class LocalPersistenceDatabase : RoomDatabase() {
    abstract fun feedDao(): FeedDao
    abstract fun episodeDao(): EpisodeDao
}