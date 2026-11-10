package com.calmperson.library_screen.search_bar

sealed interface SearchBarMode {
    object Feeds : SearchBarMode
    object Episodes : SearchBarMode
}