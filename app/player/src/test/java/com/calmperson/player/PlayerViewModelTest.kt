package com.calmperson.player

import com.calmperson.local_persistence.api.PlayerStateRepository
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
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {

    private companion object {
        const val EPISODE_ID = 123L
        const val FEED_ID = 456L
        const val EPISODE_TITLE = "Test episode"
        const val FEED_AUTHOR = "Test author"
        const val ARTWORK_URL = "https://example.com/artwork.jpg"
        const val SOURCE_URL = "https://example.com/episode.mp3"
    }

    private val dispatcher = StandardTestDispatcher()

    private val podcastIndexRepository = mockk<PodcastIndexRepository>()
    private val playerStateRepository = mockk<PlayerStateRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    private fun createViewModel(): PlayerViewModel {
        return PlayerViewModel(
            podcastIndexRepository = podcastIndexRepository,
            playerStateRepository = playerStateRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should be idle when episode id is not available`() =
        runTest(dispatcher) {
            // Given
            every {
                playerStateRepository.getEpisodeId()
            } returns MutableStateFlow(null)

            val vm = createViewModel()

            // When
            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.mediaMetadata.collect()
            }

            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Idle,
                vm.mediaMetadata.value
            )

            verify(exactly = 0) {
                podcastIndexRepository.getEpisodeByEpisodeId(any())
            }

            subscription.cancel()
        }

    @Test
    fun `metadataUiState emits loading when episode request is loading`() =
        runTest(dispatcher) {
            // Given
            val episodeIdFlow = MutableStateFlow<Long?>(EPISODE_ID)

            every {
                playerStateRepository.getEpisodeId()
            } returns episodeIdFlow

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Loading)

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.mediaMetadata.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Loading,
                vm.mediaMetadata.value
            )

            verify(exactly = 1) {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            }

            subscription.cancel()
        }

    @Test
    fun `metadataUiState emits error when episode request fails`() =
        runTest(dispatcher) {
            // Given
            val expectedError = mockk<NetworkError>()

            every {
                playerStateRepository.getEpisodeId()
            } returns MutableStateFlow(EPISODE_ID)

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Error(expectedError))

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.mediaMetadata.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Error(expectedError),
                vm.mediaMetadata.value
            )

            subscription.cancel()
        }

    @Test
    fun `metadataUiState emits success with mapped episode metadata`() =
        runTest(dispatcher) {
            // Given
            val episode = testEpisodeRemote()

            every {
                playerStateRepository.getEpisodeId()
            } returns MutableStateFlow(EPISODE_ID)

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Success(episode))

            every {
                podcastIndexRepository.getFeedByFeedId(FEED_ID)
            } returns flowOf(
                NetworkResult.Success(testFeedRemote())
            )

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.mediaMetadata.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(episode.toExpectedMetadata()),
                vm.mediaMetadata.value
            )

            verify(exactly = 1) {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            }

            verify(exactly = 1) {
                podcastIndexRepository.getFeedByFeedId(FEED_ID)
            }

            subscription.cancel()
        }

    @Test
    fun `metadataUiState emits loading when feed request is loading`() =
        runTest(dispatcher) {
            // Given
            val episode = testEpisodeRemote()

            every {
                playerStateRepository.getEpisodeId()
            } returns MutableStateFlow(EPISODE_ID)

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Success(episode))

            every {
                podcastIndexRepository.getFeedByFeedId(FEED_ID)
            } returns flowOf(NetworkResult.Loading)

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.mediaMetadata.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Loading,
                vm.mediaMetadata.value
            )

            subscription.cancel()
        }

    @Test
    fun `metadataUiState emits error when feed request fails`() =
        runTest(dispatcher) {
            // Given
            val episode = testEpisodeRemote()
            val expectedError = mockk<NetworkError>()

            every {
                playerStateRepository.getEpisodeId()
            } returns MutableStateFlow(EPISODE_ID)

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(EPISODE_ID)
            } returns flowOf(NetworkResult.Success(episode))

            every {
                podcastIndexRepository.getFeedByFeedId(FEED_ID)
            } returns flowOf(NetworkResult.Error(expectedError))

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.mediaMetadata.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Error(expectedError),
                vm.mediaMetadata.value
            )

            subscription.cancel()
        }

    @Test
    fun `metadataUiState updates when episode id changes`() =
        runTest(dispatcher) {
            // Given
            val firstEpisodeId = 1L
            val secondEpisodeId = 2L

            val firstEpisode = testEpisodeRemote(
                id = firstEpisodeId,
                title = "First episode"
            )

            val secondEpisode = testEpisodeRemote(
                id = secondEpisodeId,
                title = "Second episode"
            )

            val episodeIdFlow = MutableStateFlow<Long?>(firstEpisodeId)

            every {
                playerStateRepository.getEpisodeId()
            } returns episodeIdFlow

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(firstEpisodeId)
            } returns flowOf(NetworkResult.Success(firstEpisode))

            every {
                podcastIndexRepository.getEpisodeByEpisodeId(secondEpisodeId)
            } returns flowOf(NetworkResult.Success(secondEpisode))

            every {
                podcastIndexRepository.getFeedByFeedId(FEED_ID)
            } returns flowOf(
                NetworkResult.Success(testFeedRemote())
            )

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.mediaMetadata.collect()
            }

            runCurrent()

            // When
            episodeIdFlow.value = secondEpisodeId
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(secondEpisode.toExpectedMetadata()),
                vm.mediaMetadata.value
            )

            verifyOrder {
                podcastIndexRepository.getEpisodeByEpisodeId(firstEpisodeId)
                podcastIndexRepository.getEpisodeByEpisodeId(secondEpisodeId)
            }

            subscription.cancel()
        }

    @Test
    fun `setEpisode saves episode id into player state repository`() =
        runTest(dispatcher) {
            // Given
            every {
                playerStateRepository.getEpisodeId()
            } returns emptyFlow()

            coEvery {
                playerStateRepository.setEpisodeId(EPISODE_ID)
            } just Runs

            val vm = createViewModel()

            // When
            vm.setEpisode(EPISODE_ID)
            advanceUntilIdle()

            // Then
            coVerify(exactly = 1) {
                playerStateRepository.setEpisodeId(EPISODE_ID)
            }
        }

    private fun testEpisodeRemote(
        id: Long = EPISODE_ID,
        title: String = EPISODE_TITLE
    ) = EpisodeRemote(
        id = id,
        feedId = FEED_ID,
        title = title,
        description = "Test description",
        artworkUrl = ARTWORK_URL,
        sourceUrl = SOURCE_URL,
        publishedAt = 100L.seconds
    )

    private fun testFeedRemote() = FeedRemote(
        id = FEED_ID,
        title = "Test podcast",
        author = FEED_AUTHOR,
        description = "Test feed description",
        artworkUrl = ARTWORK_URL
    )

    private fun EpisodeRemote.toExpectedMetadata() = PlayerMediaMetadata(
        mediaId = id,
        title = title,
        author = FEED_AUTHOR,
        description = description,
        artworkUrl = URI(artworkUrl),
        sourceUrl = URI(sourceUrl)
    )
}
