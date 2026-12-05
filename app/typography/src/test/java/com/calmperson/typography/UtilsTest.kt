package com.calmperson.typography

import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import org.junit.Assert.assertEquals
import org.junit.Test

class UtilsTest {

    @Test
    fun `toUiState maps all NetworkResult states correctly`() {
        val error = NetworkError.Timeout

        assertEquals(
            UiState.Loading,
            NetworkResult.Loading.toUiState { it }
        )

        assertEquals(
            UiState.Error(error),
            NetworkResult.Error(error).toUiState { it }
        )

        assertEquals(
            UiState.Success("10"),
            NetworkResult.Success(10).toUiState { it.toString() }
        )
    }

}