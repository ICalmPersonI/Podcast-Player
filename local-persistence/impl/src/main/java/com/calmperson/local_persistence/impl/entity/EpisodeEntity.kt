package com.calmperson.local_persistence.impl.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class EpisodeEntity(
    @PrimaryKey
    val id: Long,
    val author: String,
    val title: String,
    val description: String,
    val artworkUrl: String,
    val sourceUrl: String,
    val publishedAt: Long,
    val savedAt: Long
)