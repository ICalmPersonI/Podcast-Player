package com.calmperson.local_persistence.api.model

data class FeedLocal(
    val id: Long,
    val title: String,
    val author: String,
    val description: String,
    val imageUrl: String
)