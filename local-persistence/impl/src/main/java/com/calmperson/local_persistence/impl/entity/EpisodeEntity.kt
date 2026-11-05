package com.calmperson.local_persistence.impl.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class EpisodeEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val description: String,
    val artworkUrl: String,
    val sourceUrl: String
)