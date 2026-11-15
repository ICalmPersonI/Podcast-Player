package com.calmperson.podcast_index.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EpisodeList(
    @SerialName("status")
    override val status: Boolean,

    @SerialName("description")
    override val description: String,

    @SerialName("items")
    val items: List<EpisodeList.Episode>,

    @SerialName("count")
    val count: Int
): ApiResponse {
    @Serializable
    data class Episode(
        @SerialName("id")
        val id: Long,

        @SerialName("title")
        val title: String,

        @SerialName("description")
        val description: String,

        @SerialName("image")
        val artworkUrl: String,

        @SerialName("enclosureUrl")
        val sourceUrl: String
    )
}