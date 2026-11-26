package com.calmperson.app.discover_screen

import com.calmperson.app.discover_screen.discover.search_bar.DiscoverScreenSearchBarViewModel
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.net.URI
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverScreenSearchBarViewModelTest {

    @MockK
    private lateinit var repository: PodcastIndexRepository

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        MockKAnnotations.init(this)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): DiscoverScreenSearchBarViewModel {
        return DiscoverScreenSearchBarViewModel(
            podcastIndexRepository = repository
        )
    }

    /**
     * Processes the initial empty value emitted by searchBarTextField.
     * This prevents the initial debounce from interfering with direct search() calls.
     */
    private fun TestScope.advancePastInitialDebounce() {
        runCurrent()
        advanceTimeBy(400.milliseconds)
        runCurrent()
    }

    @Test
    fun `initial state should be idle`() = runTest {
        val viewModel = createViewModel()

        assertEquals(
            "",
            viewModel.searchBarTextField.value
        )

        assertEquals(
            UiState.Idle,
            viewModel.searchResult.value
        )
    }

    @Test
    fun `should update search bar text field`() = runTest {
        every {
            repository.searchFeeds("Android", 10)
        } returns flowOf(NetworkResult.Loading)

        val viewModel = createViewModel()

        viewModel.updateSearchBarTextField("Android")

        assertEquals(
            "Android",
            viewModel.searchBarTextField.value
        )
    }

    @Test
    fun `should emit success with mapped feeds`() = runTest {
        val feeds = listOf(
            createFeedRemote(id = 1, title = "Podcast 1"),
            createFeedRemote(id = 2, title = "Podcast 2")
        )

        every {
            repository.searchFeeds("Android", 10)
        } returns flowOf(NetworkResult.Success(feeds))

        val viewModel = createViewModel()

        advancePastInitialDebounce()

        viewModel.search("Android")

        advanceUntilIdle()

        val expectedResult = UiState.Success(
            listOf(
                feeds[0].toUiModel(),
                feeds[1].toUiModel()
            )
        )

        assertEquals(
            expectedResult,
            viewModel.searchResult.value
        )
    }

    @Test
    fun `should emit error when repository returns error`() = runTest {
        val expectedError = mockk<NetworkError>()

        every {
            repository.searchFeeds("Android", 10)
        } returns flowOf(NetworkResult.Error(expectedError))

        val viewModel = createViewModel()

        advancePastInitialDebounce()

        viewModel.search("Android")

        advanceUntilIdle()

        assertEquals(
            UiState.Error(expectedError),
            viewModel.searchResult.value
        )
    }

    @Test
    fun `should reset result to idle when query is blank`() = runTest {
        val feeds = listOf(
            createFeedRemote(id = 1, title = "Podcast 1")
        )

        every {
            repository.searchFeeds("Android", 10)
        } returns flowOf(NetworkResult.Success(feeds))

        val viewModel = createViewModel()

        advancePastInitialDebounce()

        viewModel.search("Android")
        advanceUntilIdle()

        assertEquals(
            UiState.Success(listOf(feeds[0].toUiModel())),
            viewModel.searchResult.value
        )

        viewModel.search("   ")

        assertEquals(
            UiState.Idle,
            viewModel.searchResult.value
        )

        verify(exactly = 1) {
            repository.searchFeeds("Android", 10)
        }
    }

    @Test
    fun `should request feeds with correct parameters`() = runTest {
        every {
            repository.searchFeeds("Android", 10)
        } returns flowOf(NetworkResult.Success(emptyList()))

        val viewModel = createViewModel()

        advancePastInitialDebounce()

        viewModel.search("Android")

        advanceUntilIdle()

        verify(exactly = 1) {
            repository.searchFeeds("Android", 10)
        }
    }

    @Test
    fun `should update state when flow emits multiple results`() = runTest {
        val feeds = listOf(
            createFeedRemote(id = 1, title = "Podcast 1")
        )
        val expectedError = mockk<NetworkError>()

        every {
            repository.searchFeeds("Android", 10)
        } returns flow {
            emit(NetworkResult.Success(feeds))
            emit(NetworkResult.Error(expectedError))
        }

        val viewModel = createViewModel()

        advancePastInitialDebounce()

        viewModel.search("Android")

        advanceUntilIdle()

        assertEquals(
            UiState.Error(expectedError),
            viewModel.searchResult.value
        )
    }

    @Test
    fun `should debounce text changes and search only with latest query`() = runTest {
        val feeds = listOf(
            createFeedRemote(id = 1, title = "Android Podcast")
        )

        every {
            repository.searchFeeds("Android", 10)
        } returns flowOf(NetworkResult.Success(feeds))

        val viewModel = createViewModel()

        // Start collecting the search bar text.
        runCurrent()

        // Update the query for the first time.
        viewModel.updateSearchBarTextField("Pod")

        advanceTimeBy(200.milliseconds)

        // Update the query before the debounce timeout.
        viewModel.updateSearchBarTextField("Android")

        advanceTimeBy(399.milliseconds)
        runCurrent()

        // No search should have been triggered yet.
        verify(exactly = 0) {
            repository.searchFeeds(any(), any())
        }

        // Complete the debounce timeout.
        advanceTimeBy(1.milliseconds)
        advanceUntilIdle()

        assertEquals(
            UiState.Success(listOf(feeds[0].toUiModel())),
            viewModel.searchResult.value
        )

        // Only the latest query should have been searched.
        verify(exactly = 1) {
            repository.searchFeeds("Android", 10)
        }

        verify(exactly = 0) {
            repository.searchFeeds("Pod", 10)
        }
    }

    @Test
    fun `should cancel previous request and emit data from latest request`() = runTest {
        var firstFlowCancelled = false

        val firstFeed = createFeedRemote(
            id = 1,
            title = "First request"
        )

        val secondFeed = createFeedRemote(
            id = 2,
            title = "Second request"
        )

        every {
            repository.searchFeeds(any(), 10)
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

        val viewModel = createViewModel()

        advancePastInitialDebounce()

        viewModel.search("First")

        runCurrent()

        assertEquals(
            UiState.Success(listOf(firstFeed.toUiModel())),
            viewModel.searchResult.value
        )

        // Start the second request. The first request should be cancelled.
        viewModel.search("Second")

        advanceUntilIdle()

        assertEquals(true, firstFlowCancelled)

        // Verify that StateFlow contains the data from the second request.
        assertEquals(
            UiState.Success(listOf(secondFeed.toUiModel())),
            viewModel.searchResult.value
        )

        verifyOrder {
            repository.searchFeeds("First", 10)
            repository.searchFeeds("Second", 10)
        }

        verify(exactly = 2) {
            repository.searchFeeds(any(), 10)
        }
    }

    private fun createFeedRemote(
        id: Long,
        title: String
    ) = FeedRemote(
        id = id,
        title = title,
        author = "Author",
        description = "Description",
        artworkUrl = "https://example.com/image.jpg"
    )

    private fun FeedRemote.toUiModel(): FeedUiModel = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = URI(artworkUrl)
    )
}