package com.calmperson.player

import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.player.player_control_screen.PlayerControlScreenState
import com.calmperson.player.player_control_screen.PlayerControlScreenViewModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.EpisodeRemote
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
import kotlinx.coroutines.test.TestScope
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
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerControlScreenViewModelTest {

    private companion object {
        const val EPISODE_ID = 123L
        const val FEED_ID = 456L

        const val TITLE = "Test episode"
        const val AUTHOR = "Test author"
        const val DESCRIPTION = "Test description"
        const val ARTWORK_URL = "https://example.com/artwork.jpg"
        const val SOURCE_URL = "https://example.com/episode.mp3"

        const val PUBLISHED_AT = 1_700_000_000L
    }

    private val dispatcher = StandardTestDispatcher()

    private val episodeRepository = mockk<EpisodeRepository>()
    private val podcastIndexRepository = mockk<PodcastIndexRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): PlayerControlScreenViewModel =
        PlayerControlScreenViewModel(
            episodeRepository = episodeRepository,
            podcastIndexRepository = podcastIndexRepository,
            episodeId = EPISODE_ID
        )

    @Test
    fun `initial state is Idle`() = runTest(dispatcher) {
        // Given
        every { episodeRepository.findById(EPISODE_ID) } returns emptyFlow()
        every {
            podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
        } returns emptyFlow()

        val vm = createViewModel()

        // Then: init has been scheduled, but its coroutine has not run yet.
        assertEquals(UiState.Idle, vm.state.value)
    }

    @Test
    fun `load episode emits Loading when episode request is loading`() =
        runTest(dispatcher) {
            // Given
            every { episodeRepository.findById(EPISODE_ID) } returns emptyFlow()
            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Loading)

            val vm = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                vm.state.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(UiState.Loading, vm.state.value)
        }

    @Test
    fun `load episode emits Error when episode request fails`() =
        runTest(dispatcher) {
            // Given
            val error = NetworkError.Timeout
            every { episodeRepository.findById(EPISODE_ID) } returns emptyFlow()
            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Error(error))

            val vm = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                vm.state.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(UiState.Error(error), vm.state.value)
        }

    @Test
    fun `load episode emits Success when episode and feed are loaded`() =
        runTest(dispatcher) {
            // Given
            every { episodeRepository.findById(EPISODE_ID) } returns emptyFlow()
            val episode = testEpisodeRemote()
            val feed = testFeedRemote()

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Success(episode))
            every {
                podcastIndexRepository.getFeedByFeedId(FEED_ID)
            } returns flowOf(NetworkResult.Success(feed))

            val vm = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                vm.state.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(episode.toExpectedScreenState(feed)),
                vm.state.value
            )
        }

    @Test
    fun `load episode emits Loading when feed request is loading`() =
        runTest(dispatcher) {
            // Given
            every { episodeRepository.findById(EPISODE_ID) } returns emptyFlow()
            val episode = testEpisodeRemote()

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Success(episode))
            every {
                podcastIndexRepository.getFeedByFeedId(FEED_ID)
            } returns flowOf(NetworkResult.Loading)

            val vm = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                vm.state.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(UiState.Loading, vm.state.value)
        }

    @Test
    fun `load episode emits Error when feed request fails`() =
        runTest(dispatcher) {
            // Given
            val error = NetworkError.Connection
            every { episodeRepository.findById(EPISODE_ID) } returns emptyFlow()
            val episode = testEpisodeRemote()

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Success(episode))
            every {
                podcastIndexRepository.getFeedByFeedId(FEED_ID)
            } returns flowOf(NetworkResult.Error(error))

            val vm = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                vm.state.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(UiState.Error(error), vm.state.value)
        }

    @Test
    fun `isLiked is true when episode exists`() = runTest(dispatcher) {
        // Given
        every {
            podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
        } returns emptyFlow()
        every {
            episodeRepository.findById(EPISODE_ID)
        } returns flowOf(testEpisodeLocal())

        val vm = createViewModel()
        val subscription = backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            vm.isLiked.collect()
        }

        // When
        advanceUntilIdle()

        // Then
        assertTrue(vm.isLiked.value)
        subscription.cancel()
    }

    @Test
    fun `isLiked is false when episode does not exist`() = runTest(dispatcher) {
        // Given
        every {
            podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
        } returns emptyFlow()
        every {
            episodeRepository.findById(EPISODE_ID)
        } returns flowOf(null)

        val vm = createViewModel()
        val subscription = backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            vm.isLiked.collect()
        }

        // When
        advanceUntilIdle()

        // Then
        assertFalse(vm.isLiked.value)
        subscription.cancel()
    }

    @Test
    fun `like saves episode including sourceUrl into repository`() =
        runTest(dispatcher) {
            // Given
            every { episodeRepository.findById(EPISODE_ID) } returns emptyFlow()
            val episode = testEpisodeRemote()
            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Success(episode))
            coEvery { episodeRepository.put(any()) } just Runs

            val state = testScreenState()
            val vm = createViewModel()

            // Load the remote episode first; like() reads sourceUrl from episode.value.
            advanceUntilIdle()

            // When
            vm.like(state)
            advanceUntilIdle()

            // Then
            val savedSlot = slot<EpisodeLocal>()
            coVerify(exactly = 1) {
                episodeRepository.put(capture(savedSlot))
            }

            with(savedSlot.captured) {
                assertEquals(state.episodeId, id)
                assertEquals(state.title, title)
                assertEquals(state.author, author)
                assertEquals(state.description, description)
                assertEquals(state.artworkUrl.toString(), artworkUrl)
                assertEquals(SOURCE_URL, sourceUrl)
                assertEquals(state.publishedAt, publishedAt)
            }
        }

    @Test
    fun `like does not save episode when remote episode has not loaded`() =
        runTest(dispatcher) {
            // Given
            every { episodeRepository.findById(EPISODE_ID) } returns emptyFlow()
            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns emptyFlow()

            val vm = createViewModel()

            // When
            advanceUntilIdle()
            vm.like(testScreenState())
            advanceUntilIdle()

            // Then
            coVerify(exactly = 0) { episodeRepository.put(any()) }
        }

    @Test
    fun `unlike deletes episode from repository`() = runTest(dispatcher) {
        // Given
        every { episodeRepository.findById(EPISODE_ID) } returns emptyFlow()
        every {
            podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
        } returns emptyFlow()
        coEvery { episodeRepository.deleteById(EPISODE_ID) } just Runs

        val vm = createViewModel()

        // When
        vm.unlike(testScreenState())
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) {
            episodeRepository.deleteById(EPISODE_ID)
        }
    }

    private fun testEpisodeRemote() = EpisodeRemote(
        id = EPISODE_ID,
        feedId = FEED_ID,
        title = TITLE,
        description = DESCRIPTION,
        artworkUrl = ARTWORK_URL,
        sourceUrl = SOURCE_URL,
        publishedAt = PUBLISHED_AT.seconds
    )

    private fun testEpisodeLocal() = EpisodeLocal(
        id = EPISODE_ID,
        title = TITLE,
        author = AUTHOR,
        description = DESCRIPTION,
        artworkUrl = ARTWORK_URL,
        sourceUrl = SOURCE_URL,
        publishedAt = PUBLISHED_AT.seconds
    )

    private fun testFeedRemote() = FeedRemote(
        id = FEED_ID,
        title = "Test podcast",
        author = AUTHOR,
        description = DESCRIPTION,
        artworkUrl = ARTWORK_URL
    )

    private fun testScreenState() = PlayerControlScreenState(
        title = TITLE,
        author = AUTHOR,
        description = DESCRIPTION,
        artworkUrl = URI(ARTWORK_URL),
        feedId = FEED_ID,
        episodeId = EPISODE_ID,
        publishedAt = PUBLISHED_AT.seconds
    )

    private fun EpisodeRemote.toExpectedScreenState(
        feed: FeedRemote
    ) = PlayerControlScreenState(
        title = title,
        author = feed.author,
        description = description,
        artworkUrl = URI(artworkUrl),
        feedId = feed.id,
        episodeId = id,
        publishedAt = publishedAt
    )
}