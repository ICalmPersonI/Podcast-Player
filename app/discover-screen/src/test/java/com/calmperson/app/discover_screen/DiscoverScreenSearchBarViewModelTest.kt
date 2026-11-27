package com.calmperson.app.discover_screen

import com.calmperson.app.discover_screen.discover.search_bar.DiscoverScreenSearchBarViewModel
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
import kotlin.time.Duration.Companion.milliseconds


@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverScreenSearchBarViewModelTest {

    private companion object {
        const val SEARCH_QUERY = "Android"
        const val MAX_RESULTS = 10
        const val ARTWORK_URL = "https://example.com/image.jpg"
    }

    private val dispatcher = StandardTestDispatcher()

    private val repository = mockk<PodcastIndexRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    private fun createViewModel(): DiscoverScreenSearchBarViewModel {
        return DiscoverScreenSearchBarViewModel(
            podcastIndexRepository = repository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Idle`() = runTest(dispatcher) {
        // Given
        val vm = createViewModel()

        // When
        // The initial state has not been changed.

        // Then
        assertEquals(
            "",
            vm.searchBarTextField.value
        )

        assertEquals(
            UiState.Idle,
            vm.searchResult.value
        )
    }

    @Test
    fun `updateSearchBarTextField updates search bar text`() = runTest(dispatcher) {
        // Given
        every {
            repository.searchFeeds(SEARCH_QUERY, MAX_RESULTS)
        } returns emptyFlow()

        val vm = createViewModel()

        // When
        vm.updateSearchBarTextField(SEARCH_QUERY)

        // Then
        assertEquals(
            SEARCH_QUERY,
            vm.searchBarTextField.value
        )
    }

    @Test
    fun `search emits Success when feeds are found`() = runTest(dispatcher) {
        // Given
        val feeds = listOf(
            testFeedRemote(
                id = 1L,
                title = "Podcast 1"
            ),
            testFeedRemote(
                id = 2L,
                title = "Podcast 2"
            )
        )

        every {
            repository.searchFeeds(SEARCH_QUERY, MAX_RESULTS)
        } returns flowOf(NetworkResult.Success(feeds))

        val vm = createViewModel()

        // Process the initial empty value emitted by searchBarTextField.
        runCurrent()
        advanceTimeBy(400.milliseconds)
        runCurrent()

        // When
        vm.search(SEARCH_QUERY)
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Success(
                listOf(
                    feeds[0].toExpectedUiModel(),
                    feeds[1].toExpectedUiModel()
                )
            ),
            vm.searchResult.value
        )
    }

    @Test
    fun `search emits Error when request fails`() = runTest(dispatcher) {
        // Given
        val error = mockk<NetworkError>()

        every {
            repository.searchFeeds(SEARCH_QUERY, MAX_RESULTS)
        } returns flowOf(NetworkResult.Error(error))

        val vm = createViewModel()

        // Process the initial empty value emitted by searchBarTextField.
        runCurrent()
        advanceTimeBy(400.milliseconds)
        runCurrent()

        // When
        vm.search(SEARCH_QUERY)
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Error(error),
            vm.searchResult.value
        )
    }

    @Test
    fun `search resets result to Idle when query is blank`() = runTest(dispatcher) {
        // Given
        val feeds = listOf(
            testFeedRemote(
                id = 1L,
                title = "Podcast 1"
            )
        )

        every {
            repository.searchFeeds(SEARCH_QUERY, MAX_RESULTS)
        } returns flowOf(NetworkResult.Success(feeds))

        val vm = createViewModel()

        // Process the initial empty value emitted by searchBarTextField.
        runCurrent()
        advanceTimeBy(400.milliseconds)
        runCurrent()

        // When
        vm.search(SEARCH_QUERY)
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Success(
                listOf(feeds[0].toExpectedUiModel())
            ),
            vm.searchResult.value
        )

        // When
        vm.search("   ")

        // Then
        assertEquals(
            UiState.Idle,
            vm.searchResult.value
        )

        verify(exactly = 1) {
            repository.searchFeeds(SEARCH_QUERY, MAX_RESULTS)
        }
    }

    @Test
    fun `search requests feeds with correct query and limit`() = runTest(dispatcher) {
        // Given
        every {
            repository.searchFeeds(SEARCH_QUERY, MAX_RESULTS)
        } returns flowOf(NetworkResult.Success(emptyList()))

        val vm = createViewModel()

        // Process the initial empty value emitted by searchBarTextField.
        runCurrent()
        advanceTimeBy(400.milliseconds)
        runCurrent()

        // When
        vm.search(SEARCH_QUERY)
        advanceUntilIdle()

        // Then
        verify(exactly = 1) {
            repository.searchFeeds(
                SEARCH_QUERY,
                MAX_RESULTS
            )
        }
    }

    @Test
    fun `search emits Error when flow emits Success followed by Error`() = runTest(dispatcher) {
        // Given
        val feeds = listOf(
            testFeedRemote(
                id = 1L,
                title = "Podcast 1"
            )
        )
        val error = mockk<NetworkError>()

        every {
            repository.searchFeeds(SEARCH_QUERY, MAX_RESULTS)
        } returns flow {
            emit(NetworkResult.Success(feeds))
            emit(NetworkResult.Error(error))
        }

        val vm = createViewModel()

        // Process the initial empty value emitted by searchBarTextField.
        runCurrent()
        advanceTimeBy(400.milliseconds)
        runCurrent()

        // When
        vm.search(SEARCH_QUERY)
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Error(error),
            vm.searchResult.value
        )
    }

    @Test
    fun `searchBarTextField triggers search only for latest query after debounce`() =
        runTest(dispatcher) {
            // Given
            val feeds = listOf(
                testFeedRemote(
                    id = 1L,
                    title = "Android Podcast"
                )
            )

            every {
                repository.searchFeeds(SEARCH_QUERY, MAX_RESULTS)
            } returns flowOf(NetworkResult.Success(feeds))

            val vm = createViewModel()

            // Start collecting searchBarTextField.
            runCurrent()

            // When
            // Update the query for the first time.
            vm.updateSearchBarTextField("Pod")

            advanceTimeBy(200.milliseconds)

            // Update the query before the debounce timeout.
            vm.updateSearchBarTextField(SEARCH_QUERY)

            advanceTimeBy(399.milliseconds)
            runCurrent()

            // Then
            // No search should have been triggered yet.
            verify(exactly = 0) {
                repository.searchFeeds(any(), any())
            }

            // When
            // Complete the debounce timeout.
            advanceTimeBy(1.milliseconds)
            runCurrent()
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    listOf(feeds[0].toExpectedUiModel())
                ),
                vm.searchResult.value
            )

            verify(exactly = 1) {
                repository.searchFeeds(SEARCH_QUERY, MAX_RESULTS)
            }

            verify(exactly = 0) {
                repository.searchFeeds("Pod", MAX_RESULTS)
            }
        }

    @Test
    fun `search cancels previous request and emits data from latest request`() =
        runTest(dispatcher) {
            // Given
            var firstFlowCancelled = false

            val firstFeed = testFeedRemote(
                id = 1L,
                title = "First request"
            )

            val secondFeed = testFeedRemote(
                id = 2L,
                title = "Second request"
            )

            every {
                repository.searchFeeds(any(), MAX_RESULTS)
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

            // Process the initial empty value emitted by searchBarTextField.
            runCurrent()
            advanceTimeBy(400.milliseconds)
            runCurrent()

            // When
            // Start the first request.
            vm.search("First")
            runCurrent()

            // Then
            assertEquals(
                UiState.Success(
                    listOf(firstFeed.toExpectedUiModel())
                ),
                vm.searchResult.value
            )

            // When
            // Start the second request.
            vm.search("Second")
            advanceUntilIdle()

            // Then
            assertTrue(firstFlowCancelled)

            assertEquals(
                UiState.Success(
                    listOf(secondFeed.toExpectedUiModel())
                ),
                vm.searchResult.value
            )

            verifyOrder {
                repository.searchFeeds("First", MAX_RESULTS)
                repository.searchFeeds("Second", MAX_RESULTS)
            }

            verify(exactly = 2) {
                repository.searchFeeds(any(), MAX_RESULTS)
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
