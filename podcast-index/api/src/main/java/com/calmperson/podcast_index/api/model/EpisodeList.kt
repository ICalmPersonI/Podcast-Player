package com.calmperson.podcast_index.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EpisodeList(
    @SerialName("items")
    val items: List<EpisodeList.Episode>
) {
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