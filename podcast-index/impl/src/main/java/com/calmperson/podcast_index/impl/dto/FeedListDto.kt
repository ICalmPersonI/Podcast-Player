package com.calmperson.podcast_index.impl.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FeedListDto(
    @SerialName("status")
    override val status: Boolean,

    @SerialName("description")
    override val description: String,

    @SerialName("feeds")
    val feeds: List<Feed>,

    @SerialName("count")
    val count: Int
): ApiResponse {
    @Serializable
    data class Feed(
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