package com.calmperson.app.discover_screen

import com.calmperson.app.discover_screen.feed_grid.FeedGridViewModel
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.verify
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

    private fun createViewModel(): FeedGridViewModel {
        return FeedGridViewModel(
            podcastIndexRepository = repository,
            categoryId = 10
        )
    }

    @Test
    fun `initial state should be loading`() = runTest {
        coEvery {
            repository.getTrendingByCategoryId(10, 20)
        } returns flowOf(NetworkResult.Success(emptyList()))

        val viewModel = createViewModel()

        assertEquals(
            UiState.Loading,
            viewModel.state.value
        )
    }

    @Test
    fun `should emit success with mapped feeds`() = runTest {
        val feeds = listOf(
            createFeedRemote(id = 1, title = "Podcast 1"),
            createFeedRemote(id = 2, title = "Podcast 2")
        )

        coEvery {
            repository.getTrendingByCategoryId(10, 20)
        } returns flowOf(NetworkResult.Success(feeds))

        val viewModel = createViewModel()

        advanceUntilIdle()

        val state = viewModel.state.value

        assertTrue(state is UiState.Success)

        val result = (state as UiState.Success).data

        assertEquals(2, result.size)
        assertEquals(1, result[0].id)
        assertEquals("Podcast 1", result[0].title)
        assertEquals(2, result[1].id)
        assertEquals("Podcast 2", result[1].title)
    }

    @Test
    fun `should emit error when repository returns error`() = runTest {
        val expectedError = mockk<NetworkError>()

        coEvery {
            repository.getTrendingByCategoryId(10, 20)
        } returns flowOf(NetworkResult.Error(expectedError))

        val viewModel = createViewModel()

        advanceUntilIdle()

        assertEquals(
            UiState.Error(expectedError),
            viewModel.state.value
        )
    }

    @Test
    fun `should request feeds with correct parameters`() = runTest {
        coEvery {
            repository.getTrendingByCategoryId(10, 20)
        } returns flowOf(NetworkResult.Success(emptyList()))

        createViewModel()

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.getTrendingByCategoryId(10, 20)
        }
    }

    @Test
    fun `should update state when flow emits multiple results`() = runTest {
        val expectedError = mockk<NetworkError>()

        coEvery {
            repository.getTrendingByCategoryId(10, 20)
        } returns flow {
            emit(NetworkResult.Success(emptyList()))
            emit(NetworkResult.Error(expectedError))
        }

        val viewModel = createViewModel()

        advanceUntilIdle()

        assertEquals(
            UiState.Error(expectedError),
            viewModel.state.value
        )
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
            repository.getTrendingByCategoryId(10, 20)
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

        // Start the first request and receive its Loading/Success result.
        runCurrent()

        assertEquals(
            UiState.Success(listOf(firstFeed.toUiModel())),
            viewModel.state.value
        )

        // Start the second request. The first request should be cancelled.
        viewModel.loadFeeds()
        advanceUntilIdle()

        assertTrue(firstFlowCancelled)

        // Verify that StateFlow contains the data from the second request.
        val state = viewModel.state.value

        assertEquals(
            UiState.Success(listOf(secondFeed.toUiModel())),
            state
        )

        verify(exactly = 2) {
            repository.getTrendingByCategoryId(10, 20)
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
