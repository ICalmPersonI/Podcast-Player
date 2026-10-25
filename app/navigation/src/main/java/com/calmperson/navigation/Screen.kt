package com.calmperson.navigation

import kotlinx.serialization.Serializable
import com.calmperson.typography.R

@Serializable
data class PodcastDetails(
    val feedId: Long,
    val title: String,
    val author: String,
    val imageUrl: String
)

@Serializable
sealed class BottomBarItem(val title: String, val iconResId: Int) {
    @Serializable
    object Discover : BottomBarItem("Discover", R.drawable.home)
    @Serializable
    object Library : BottomBarItem("Library", R.drawable.library)
}