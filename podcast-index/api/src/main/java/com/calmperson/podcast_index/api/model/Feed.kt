package com.calmperson.podcast_index.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Feed(
    @SerialName("feed")
    val feed: Feed.Data
) {
    @Serializable
    data class Data(
        @SerialName("id")
        val id: Long,

        @SerialName("title")
        val title: String,

        @SerialName("author")
        val author: String,

        @SerialName("description")
        val description: String,

        @SerialName("image")
        val imageUrl: String

    )
}