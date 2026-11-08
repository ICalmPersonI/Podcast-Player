package com.calmperson.local_persistence.api.model

data class Feed(
    val id: Long,
    val title: String,
    val author: String,
    val description: String,
    val imageUrl: String
)