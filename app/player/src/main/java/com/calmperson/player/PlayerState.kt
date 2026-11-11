package com.calmperson.player

sealed interface PlayerState {
    object Idle : PlayerState

    sealed interface WithMedia : PlayerState {
        val mediaId: Long
    }

    data class Preparing(override val mediaId: Long) : WithMedia
    data class Playing(override val mediaId: Long) : WithMedia
    data class Paused(override val mediaId: Long) : WithMedia
}