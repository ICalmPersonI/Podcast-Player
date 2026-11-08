package com.calmperson.local_persistence.api.model

data class Episode(
    val id: Long,
    val author: String,
    val title: String,
    val description: String,
    val artworkUrl: String,
    val sourceUrl: String
)