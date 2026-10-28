package com.calmperson.player

sealed interface PlayerState {
    object Idle : PlayerState
    object Preparing : PlayerState
    object Playing : PlayerState
    object Paused : PlayerState
}