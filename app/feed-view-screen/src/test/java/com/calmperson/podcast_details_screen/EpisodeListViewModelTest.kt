package com.calmperson.podcast_details_screen

import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.podcast_details_screen.episode_list.EpisodeListViewModel
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterState
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.EpisodeRemote
import com.calmperson.typography.UiState
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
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
import org.junit.Before
import org.junit.Test
import java.net.URI
import kotlin.time.Duration.Companion.seconds


@OptIn(ExperimentalCoroutinesApi::class)
class EpisodeListViewModelTest {

    private companion object {
        const val FEED_ID = 123L
        const val EPISODE_ID = 456L
        const val ARTWORK_URL = "https://example.com/artwork.jpg"
        const val SOURCE_URL = "https://example.com/episode.mp3"
    }

    private val dispatcher = StandardTestDispatcher()

    private val podcastIndexRepository = mockk<PodcastIndexRepository>()
    private val episodeRepository = mockk<EpisodeRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    private fun createViewModel(): EpisodeListViewModel {
        return EpisodeListViewModel(
            podcastIndexRepository = podcastIndexRepository,
            episodeRepository = episodeRepository,
            feedId = FEED_ID
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `updateEpisodeListFilterState updates filter state`() = runTest(dispatcher) {
        // Given
        every {
            podcastIndexRepository.getEpisodesByFeedId(any(), any(), any())
        } returns emptyFlow()

        val filterState = EpisodeListFilterState(
            maxItems = 25,
            isDescend = false
        )

        val vm = createViewModel()

        // When
        vm.updateEpisodeListFilterState(filterState)
        advanceUntilIdle()

        // Then
        assertEquals(filterState, vm.filterState.value)

        verify(exactly = 1) {
            podcastIndexRepository.getEpisodesByFeedId(
                id = FEED_ID,
                max = filterState.maxItems,
                since = filterState.since
            )
        }
    }

    @Test
    fun `loadEpisodes emits Success when episodes are loaded in ascending order`() = runTest(dispatcher) {
            // Given
            val olderEpisode = testEpisodeRemote(
                id = 1L,
                publishedAt = 100L
            )
            val newerEpisode = testEpisodeRemote(
                id = 2L,
                publishedAt = 200L
            )

            every {
                podcastIndexRepository.getEpisodesByFeedId(any(), any(), any())
            } returns flowOf(
                NetworkResult.Success(listOf(newerEpisode, olderEpisode))
            )

            every {
                episodeRepository.observeLikedStatusForIds(any())
            } returns flowOf(emptyList())

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodes.collect()
            }

            val filterState = EpisodeListFilterState(
                isDescend = false
            )

            // When
            vm.updateEpisodeListFilterState(filterState)
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    listOf(
                        olderEpisode.toExpectedUiModel(isLiked = false),
                        newerEpisode.toExpectedUiModel(isLiked = false)
                    )
                ),
                vm.episodes.value
            )

            verify(exactly = 1) {
                podcastIndexRepository.getEpisodesByFeedId(
                    id = FEED_ID,
                    max = filterState.maxItems,
                    since = filterState.since
                )
            }

            subscription.cancel()
        }

    @Test
    fun `loadEpisodes emits Success when episodes are loaded in descending order`() = runTest(dispatcher) {
            // Given
            val olderEpisode = testEpisodeRemote(
                id = 1L,
                publishedAt = 100L
            )
            val newerEpisode = testEpisodeRemote(
                id = 2L,
                publishedAt = 200L
            )

            every {
                podcastIndexRepository.getEpisodesByFeedId(any(), any(), any())
            } returns flowOf(
                NetworkResult.Success(listOf(olderEpisode, newerEpisode))
            )

            every {
                episodeRepository.observeLikedStatusForIds(any())
            } returns flowOf(emptyList())

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodes.collect()
            }

            val filterState = EpisodeListFilterState(
                isDescend = true
            )

            // When
            vm.updateEpisodeListFilterState(filterState)
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    listOf(
                        newerEpisode.toExpectedUiModel(isLiked = false),
                        olderEpisode.toExpectedUiModel(isLiked = false)
                    )
                ),
                vm.episodes.value
            )

            verify(exactly = 1) {
                podcastIndexRepository.getEpisodesByFeedId(
                    id = FEED_ID,
                    max = filterState.maxItems,
                    since = filterState.since
                )
            }

            subscription.cancel()
        }

    @Test
    fun `episodes emits Loading when request is in progress`() = runTest(dispatcher) {
            // Given
            every {
                podcastIndexRepository.getEpisodesByFeedId(any(), any(), any())
            } returns flowOf(NetworkResult.Loading)

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodes.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Loading,
                vm.episodes.value
            )

            subscription.cancel()
        }

    @Test
    fun `episodes emits Error when request fails`() = runTest(dispatcher) {
            // Given
            val error = mockk<NetworkError>()

            every {
                podcastIndexRepository.getEpisodesByFeedId(any(), any(), any())
            } returns flowOf(NetworkResult.Error(error))

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodes.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Error(error),
                vm.episodes.value
            )

            subscription.cancel()
        }

    @Test
    fun `episodes emits Success with liked status when episodes are loaded`() = runTest(dispatcher) {
            // Given
            val likedEpisode = testEpisodeRemote(id = 1L)
            val unlikedEpisode = testEpisodeRemote(id = 2L)

            every {
                podcastIndexRepository.getEpisodesByFeedId(any(), any(), any())
            } returns flowOf(
                NetworkResult.Success(
                    listOf(likedEpisode, unlikedEpisode)
                )
            )

            every {
                episodeRepository.observeLikedStatusForIds(
                    listOf(likedEpisode.id, unlikedEpisode.id)
                )
            } returns flowOf(listOf(likedEpisode.id))

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodes.collect()
            }

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    listOf(
                        likedEpisode.toExpectedUiModel(isLiked = true),
                        unlikedEpisode.toExpectedUiModel(isLiked = false)
                    )
                ),
                vm.episodes.value
            )

            subscription.cancel()
        }

    @Test
    fun `likeEpisode saves episode into repository`() = runTest(dispatcher) {
        // Given
        every {
            podcastIndexRepository.getEpisodesByFeedId(any(), any(), any())
        } returns emptyFlow()

        coEvery {
            episodeRepository.put(any())
        } just Runs

        val episode = testEpisodeUiModel()
        val author = "Test author"

        val vm = createViewModel()
        advanceUntilIdle()

        // When
        vm.likeEpisode(
            data = episode,
            author = author
        )

        // Then
        val savedSlot = slot<EpisodeLocal>()

        coVerify(timeout = 1_000, exactly = 1) {
            episodeRepository.put(capture(savedSlot))
        }

        with(savedSlot.captured) {
            assertEquals(episode.id, id)
            assertEquals(episode.title, title)
            assertEquals(author, this.author)
            assertEquals(episode.description, description)
            assertEquals(episode.artworkUrl.toString(), artworkUrl)
            assertEquals(episode.sourceUrl.toString(), sourceUrl)
            assertEquals(episode.publishedAt, publishedAt)
        }
    }

    @Test
    fun `unlikeEpisode deletes episode from repository`() = runTest(dispatcher) {
        // Given
        every {
            podcastIndexRepository.getEpisodesByFeedId(any(), any(), any())
        } returns emptyFlow()

        coEvery {
            episodeRepository.deleteById(EPISODE_ID)
        } just Runs

        val episode = testEpisodeUiModel()
        val vm = createViewModel()
        advanceUntilIdle()

        // When
        vm.unlikeEpisode(episode)

        // Then
        coVerify(timeout = 1_000, exactly = 1) {
            episodeRepository.deleteById(EPISODE_ID)
        }
    }

    private fun testEpisodeRemote(
        id: Long = EPISODE_ID,
        publishedAt: Long = 100L
    ) = EpisodeRemote(
        id = id,
        title = "Test episode $id",
        description = "Test description",
        artworkUrl = ARTWORK_URL,
        sourceUrl = SOURCE_URL,
        publishedAt = publishedAt.seconds,
        feedId = FEED_ID,
    )

    private fun testEpisodeUiModel() = EpisodeUiModel(
        id = EPISODE_ID,
        title = "Test episode",
        description = "Test description",
        artworkUrl = URI(ARTWORK_URL),
        sourceUrl = URI(SOURCE_URL),
        publishedAt = 100L.seconds,
        isLiked = false
    )

    private fun EpisodeRemote.toExpectedUiModel(
        isLiked: Boolean
    ) = EpisodeUiModel(
        id = id,
        title = title,
        description = description,
        artworkUrl = URI(artworkUrl),
        sourceUrl = URI(sourceUrl),
        publishedAt = publishedAt,
        isLiked = isLiked
    )
}
