package com.calmperson.podcast_index.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Episodes(
    @SerialName("items")
    val items: List<Episode>
) {

    @Serializable
    data class Episode(
        @SerialName("id")
        val id: Long,

        @SerialName("title")
        val title: String,

        @SerialName("link")
        val link: String,

        @SerialName("description")
        val description: String,

        @SerialName("image")
        val image: String
    )

}