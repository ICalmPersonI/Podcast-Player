package com.calmperson.podcast_index.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Episode(
    @SerialName("status")
    override val status: Boolean,

    @SerialName("description")
    override val description: String,

    @SerialName("episode")
    val episode: Episode.Data
): ApiResponse {
    @Serializable
    data class Data(
        @SerialName("id")
        val id: Long,

        @SerialName("title")
        val title: String,

        @SerialName("description")
        val description: String,

        @SerialName("image")
        val artworkUrl: String,

        @SerialName("enclosureUrl")
        val sourceUrl: String,

        @SerialName("feedId")
        val feedId: Long
    )
}