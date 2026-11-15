package com.calmperson.podcast_index.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Feed(
    @SerialName("status")
    override val status: Boolean,

    @SerialName("description")
    override val description: String,

    @SerialName("feed")
    val feed: Feed.Data
): ApiResponse {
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