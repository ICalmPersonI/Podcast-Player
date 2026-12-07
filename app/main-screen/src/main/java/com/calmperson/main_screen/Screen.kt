package com.calmperson.main_screen

import kotlinx.serialization.Serializable
import com.calmperson.typography.R


@Serializable
data class PlayerControlScreen(val episodeId: Long)
@Serializable
data class FeedViewScreen(val feedId: Long)

@Serializable
data class FeedGridScreen(val categoryId: Int, val title: String)

@Serializable
sealed class BottomBarItem(val title: String, val iconResId: Int) {
    @Serializable
    object DiscoverScreen : BottomBarItem("Discover", R.drawable.home)
    @Serializable
    object LibraryScreen : BottomBarItem("Library", R.drawable.library)
}