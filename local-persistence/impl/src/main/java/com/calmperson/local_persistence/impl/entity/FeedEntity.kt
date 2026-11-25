package com.calmperson.local_persistence.impl.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class FeedEntity(
    @PrimaryKey
    val id: Long,
    val title: String,
    val author: String,
    val description: String,
    val artworkUrl: String,
    val savedAt: Long
)