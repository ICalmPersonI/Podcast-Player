package com.calmperson.podcast_index.api

interface NetworkErrorLogger {
    fun log(error: NetworkError)
}