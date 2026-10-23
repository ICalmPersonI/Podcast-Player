package com.calmperson.podcast_index.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PodcastSearchResponse(
    @SerialName("status")
    val status: String?,

    @SerialName("feeds")
    val feeds: List<PodcastFeed>?,

    @SerialName("count")
    val count: Int?
) {
    @Serializable
    data class PodcastFeed(
        @SerialName("id")
        val id: Long?,

        @SerialName("title")
        val title: String?,

        @SerialName("url")
        val url: String?,

        @SerialName("author")
        val author: String?,

        @SerialName("description")
        val description: String?
    )
}