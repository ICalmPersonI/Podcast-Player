package com.calmperson.typography

sealed interface UiState<out T, out E> {
    data object Idle : UiState<Nothing, Nothing>
    data object Loading : UiState<Nothing, Nothing>
    data class Success<T>(val data: T) : UiState<T, Nothing>
    data class Error<E>(val error: E) : UiState<Nothing, E>
}