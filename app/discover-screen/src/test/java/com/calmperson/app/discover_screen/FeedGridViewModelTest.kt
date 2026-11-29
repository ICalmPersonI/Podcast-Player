package com.calmperson.app.discover_screen

import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenViewModel
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.URI


@OptIn(ExperimentalCoroutinesApi::class)
class FeedGridViewModelTest {

    private companion object {
        const val CATEGORY_ID = 10
        const val MAX_FEEDS = 20
        const val FIRST_FEED_ID = 1L
        const val SECOND_FEED_ID = 2L
        const val ARTWORK_URL = "https://example.com/image.jpg"
    }

    private val dispatcher = StandardTestDispatcher()

    private val repository = mockk<PodcastIndexRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    private fun createViewModel(): FeedGridScreenViewModel {
        return FeedGridScreenViewModel(
            podcastIndexRepository = repository,
            categoryId = CATEGORY_ID
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state is Loading before feeds are loaded`() = runTest(dispatcher) {
        // Given
        coEvery {
            repository.getTrendingByCategoryId(CATEGORY_ID, MAX_FEEDS)
        } returns flowOf(NetworkResult.Success(emptyList()))

        val vm = createViewModel()

        // When
        // The scheduled request has not been executed yet.

        // Then
        assertEquals(
            UiState.Loading,
            vm.state.value
        )
    }

    @Test
    fun `loadFeeds emits Success when feeds are loaded`() = runTest(dispatcher) {
        // Given
        val feeds = listOf(
            testFeedRemote(
                id = FIRST_FEED_ID,
                title = "Podcast 1"
            ),
            testFeedRemote(
                id = SECOND_FEED_ID,
                title = "Podcast 2"
            )
        )

        coEvery {
            repository.getTrendingByCategoryId(CATEGORY_ID, MAX_FEEDS)
        } returns flowOf(NetworkResult.Success(feeds))

        val vm = createViewModel()

        // When
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Success(
                listOf(
                    feeds[0].toExpectedUiModel(),
                    feeds[1].toExpectedUiModel()
                )
            ),
            vm.state.value
        )
    }

    @Test
    fun `loadFeeds emits Error when request fails`() = runTest(dispatcher) {
        // Given
        val error = mockk<NetworkError>()

        coEvery {
            repository.getTrendingByCategoryId(CATEGORY_ID, MAX_FEEDS)
        } returns flowOf(NetworkResult.Error(error))

        val vm = createViewModel()

        // When
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Error(error),
            vm.state.value
        )
    }

    @Test
    fun `loadFeeds requests feeds with correct category id and limit`() = runTest(dispatcher) {
        // Given
        coEvery {
            repository.getTrendingByCategoryId(CATEGORY_ID, MAX_FEEDS)
        } returns flowOf(NetworkResult.Success(emptyList()))

        val vm = createViewModel()

        // When
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) {
            repository.getTrendingByCategoryId(
                CATEGORY_ID,
                MAX_FEEDS
            )
        }
    }

    @Test
    fun `loadFeeds emits Error when flow emits Success followed by Error`() = runTest(dispatcher) {
        // Given
        val error = mockk<NetworkError>()

        coEvery {
            repository.getTrendingByCategoryId(CATEGORY_ID, MAX_FEEDS)
        } returns flow {
            emit(NetworkResult.Success(emptyList()))
            emit(NetworkResult.Error(error))
        }

        val vm = createViewModel()

        // When
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Error(error),
            vm.state.value
        )
    }

    @Test
    fun `loadFeeds cancels previous request and emits data from latest request`() =
        runTest(dispatcher) {
            // Given
            var firstFlowCancelled = false

            val firstFeed = testFeedRemote(
                id = FIRST_FEED_ID,
                title = "First request"
            )

            val secondFeed = testFeedRemote(
                id = SECOND_FEED_ID,
                title = "Second request"
            )

            coEvery {
                repository.getTrendingByCategoryId(CATEGORY_ID, MAX_FEEDS)
            } returnsMany listOf(
                flow {
                    try {
                        emit(NetworkResult.Success(listOf(firstFeed)))
                        awaitCancellation()
                    } finally {
                        firstFlowCancelled = true
                    }
                },
                flowOf(
                    NetworkResult.Success(listOf(secondFeed))
                )
            )

            val vm = createViewModel()

            // When
            // Start the first request.
            runCurrent()

            // Then
            assertEquals(
                UiState.Success(listOf(firstFeed.toExpectedUiModel())),
                vm.state.value
            )

            // When
            // Start the second request.
            vm.loadFeeds()
            advanceUntilIdle()

            // Then
            assertTrue(firstFlowCancelled)

            assertEquals(
                UiState.Success(listOf(secondFeed.toExpectedUiModel())),
                vm.state.value
            )

            coVerify(exactly = 2) {
                repository.getTrendingByCategoryId(
                    CATEGORY_ID,
                    MAX_FEEDS
                )
            }
        }

    private fun testFeedRemote(
        id: Long,
        title: String
    ) = FeedRemote(
        id = id,
        title = title,
        author = "Test author",
        description = "Test description",
        artworkUrl = ARTWORK_URL
    )

    private fun FeedRemote.toExpectedUiModel() = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = URI(artworkUrl)
    )
}

