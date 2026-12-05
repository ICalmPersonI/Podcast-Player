package com.calmperson.podcast_index.api

sealed interface NetworkError {

    data object Connection : NetworkError

    data object Timeout : NetworkError

    data class EmptyBody(
        val code: Int,
        val message: String? = null
    ) : NetworkError

    data class Http(
        val code: Int,
        val message: String? = null
    ) : NetworkError

    data class Api(
        val description: String? = null
    ) : NetworkError

    data object Serialization : NetworkError

    data class Unknown(
        val cause: Throwable
    ) : NetworkError
}