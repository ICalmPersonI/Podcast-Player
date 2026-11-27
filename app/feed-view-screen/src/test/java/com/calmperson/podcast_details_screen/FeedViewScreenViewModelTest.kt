package com.calmperson.podcast_details_screen

import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.FeedRemote
import com.calmperson.typography.UiState
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.URI
import kotlin.time.Duration

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewScreenViewModelTest {

    private companion object {
        const val FEED_ID = 123L
        const val ARTWORK_URL = "https://example.com/artwork.jpg"
    }

    private val dispatcher = StandardTestDispatcher()

    private val podcastIndexRepository = mockk<PodcastIndexRepository>()
    private val feedRepository = mockk<FeedRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    private fun createViewModel(): FeedViewScreenViewModel {
        return FeedViewScreenViewModel(
            podcastIndexRepository = podcastIndexRepository,
            feedRepository = feedRepository,
            feedId = FEED_ID
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadFeed emits Success when feed is loaded`() = runTest(dispatcher) {
        // Given
        val remote = testFeedRemote()

        every {
            feedRepository.findById(FEED_ID)
        } returns emptyFlow()

        every {
            podcastIndexRepository.getFeedByFeedId(FEED_ID)
        } returns flowOf(NetworkResult.Success(remote))

        val vm = createViewModel()

        // When
        vm.loadFeed()
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Success(remote.toExpectedScreenState()),
            vm.state.value
        )
    }

    @Test
    fun `loadFeed emits Error when request fails`() = runTest(dispatcher) {
        // Given
        val error = mockk<NetworkError>()

        every {
            feedRepository.findById(FEED_ID)
        } returns emptyFlow()

        every {
            podcastIndexRepository.getFeedByFeedId(FEED_ID)
        } returns flowOf(NetworkResult.Error(error))

        val vm = createViewModel()

        // When
        vm.loadFeed()
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Error(error),
            vm.state.value
        )
    }

    @Test
    fun `isSubscribed is true when feed exists`() = runTest(dispatcher) {
        // Given
        every {
            podcastIndexRepository.getFeedByFeedId(FEED_ID)
        } returns emptyFlow()

        every {
            feedRepository.findById(FEED_ID)
        } returns flowOf(testFeedLocal())

        val vm = createViewModel()

        val subscription = backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            vm.isSubscribed.collect()
        }

        // When
        advanceUntilIdle()

        // Then
        assertTrue(vm.isSubscribed.value)

        subscription.cancel()
    }

    @Test
    fun `isSubscribed is false when feed does not exist`() = runTest(dispatcher) {
        // Given
        every {
            podcastIndexRepository.getFeedByFeedId(FEED_ID)
        } returns emptyFlow()

        every {
            feedRepository.findById(FEED_ID)
        } returns flowOf(null)

        val vm = createViewModel()

        val subscription = backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            vm.isSubscribed.collect()
        }

        // When
        advanceUntilIdle()

        // Then
        assertFalse(vm.isSubscribed.value)

        subscription.cancel()
    }

    @Test
    fun `subscribe saves feed into repository`() = runTest(dispatcher) {
        // Given
        every {
            podcastIndexRepository.getFeedByFeedId(FEED_ID)
        } returns emptyFlow()

        every {
            feedRepository.findById(FEED_ID)
        } returns emptyFlow()

        coEvery {
            feedRepository.put(any())
        } just Runs

        val state = testScreenState()

        val vm = createViewModel()

        // When
        vm.subscribe(state)
        advanceUntilIdle()

        // Then
        val savedSlot = slot<FeedLocal>()
        coVerify(exactly = 1) { feedRepository.put(capture(savedSlot)) }

        with(savedSlot.captured) {
            assertEquals(state.feedId, id)
            assertEquals(state.title, title)
            assertEquals(state.author, author)
            assertEquals(state.description, description)
            assertEquals(state.artworkUrl.toString(), artworkUrl)
            assertTrue(savedAt > Duration.ZERO)
        }
    }

    @Test
    fun `unsubscribe deletes feed from repository`() = runTest(dispatcher) {
        // Given
        every {
            podcastIndexRepository.getFeedByFeedId(FEED_ID)
        } returns emptyFlow()

        every {
            feedRepository.findById(FEED_ID)
        } returns emptyFlow()

        coEvery {
            feedRepository.deleteById(FEED_ID)
        } just Runs

        val vm = createViewModel()

        // When
        vm.unsubscribe(testScreenState())
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) {
            feedRepository.deleteById(FEED_ID)
        }
    }

    private fun testScreenState() = FeedViewScreenState(
        feedId = FEED_ID,
        title = "Test podcast",
        author = "Test author",
        description = "Test description",
        artworkUrl = URI(ARTWORK_URL)
    )

    private fun testFeedLocal() = FeedLocal(
        id = FEED_ID,
        title = "Test podcast",
        author = "Test author",
        description = "Test description",
        artworkUrl = ARTWORK_URL
    )

    private fun testFeedRemote() = FeedRemote(
        id = FEED_ID,
        title = "Test podcast",
        author = "Test author",
        description = "Test description",
        artworkUrl = ARTWORK_URL
    )

    private fun FeedRemote.toExpectedScreenState() = FeedViewScreenState(
        feedId = id,
        title = title,
        author = author,
        description = description,
        artworkUrl = URI(artworkUrl)
    )

}