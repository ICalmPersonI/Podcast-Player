package com.calmperson.player

sealed interface PlayerState {
    object Idle : PlayerState
    object Preparing : PlayerState
    sealed class Ready : PlayerState
    object Playing : Ready()
    object Paused : Ready()
}