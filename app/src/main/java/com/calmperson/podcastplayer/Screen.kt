package com.calmperson.podcastplayer

import com.calmperson.typography.R

sealed class Screen(val route: String) {
    sealed class BottomBarScreen(route: String, val title: String, val iconResId: Int) : Screen(route) {
        object Discover : BottomBarScreen("discover_tab", "Discover", R.drawable.home)
        object Library : BottomBarScreen("library_tab", "Library", R.drawable.library)
    }

    object Player : Screen("player_fullscreen")
}