package com.calmperson.library_screen

import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import com.calmperson.library_screen.folder.episode.EpisodeFolderViewModel
import com.calmperson.library_screen.folder.episode.EpisodeListFilterState
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.filter.EpisodeSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
import com.calmperson.local_persistence.api.model.EpisodeLocal
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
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
class EpisodeFolderViewModelTest {

    private companion object {
        const val EPISODE_ID = 456L
        const val ARTWORK_URL = "https://example.com/artwork.jpg"
        const val SOURCE_URL = "https://example.com/episode.mp3"
    }

    private val dispatcher = StandardTestDispatcher()

    private val episodeRepository = mockk<EpisodeRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    private fun createViewModel(): EpisodeFolderViewModel {
        return EpisodeFolderViewModel(
            episodeRepository = episodeRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state contains default filter values`() = runTest(dispatcher) {
        // Given
        val vm = createViewModel()

        // When
        // The initial filter state has not been changed.

        // Then
        assertEquals(
            EpisodeListFilterState(),
            vm.episodeListFilterState.value
        )
    }

    @Test
    fun `updateEpisodeListFilterState updates filter state`() =
        runTest(dispatcher) {
            // Given
            val filterState = EpisodeListFilterState(
                isDescend = true,
                sortBy = EpisodeListFilterState.SortBy.RELEASE_DATE
            )

            val vm = createViewModel()

            // When
            vm.updateEpisodeListFilterState(filterState)

            // Then
            assertEquals(
                filterState,
                vm.episodeListFilterState.value
            )
        }

    @Test
    fun `episodeList emits mapped episodes when repository returns episodes`() =
        runTest(dispatcher) {
            // Given
            val episodes = listOf(
                testEpisodeLocal(
                    id = 1L,
                    title = "Episode 1"
                ),
                testEpisodeLocal(
                    id = 2L,
                    title = "Episode 2"
                )
            )

            every {
                episodeRepository.getEpisodes(any(), any())
            } returns flowOf(PagingData.from(episodes))

            val vm = createViewModel()

            // When
            val pagingData = vm.episodeList.first()
            val result = flowOf(pagingData).asSnapshot()

            // Then
            assertEquals(
                listOf(
                    episodes[0].toExpectedUiModel(),
                    episodes[1].toExpectedUiModel()
                ),
                result
            )
        }

    @Test
    fun `episodeList requests episodes with ascending order and title sort`() =
        runTest(dispatcher) {
            // Given
            val filterState = EpisodeListFilterState(
                isDescend = false,
                sortBy = EpisodeListFilterState.SortBy.TITLE
            )

            every {
                episodeRepository.getEpisodes(
                    orderBy = OrderBy.ASCEND,
                    sortBy = EpisodeSortBy.TITLE
                )
            } returns flowOf(PagingData.from(emptyList()))

            val vm = createViewModel()

            vm.updateEpisodeListFilterState(filterState)

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodeList.collect {}
            }

            // When
            runCurrent()

            // Then
            verify(exactly = 1) {
                episodeRepository.getEpisodes(
                    orderBy = OrderBy.ASCEND,
                    sortBy = EpisodeSortBy.TITLE
                )
            }

            subscription.cancel()
        }

    @Test
    fun `episodeList requests episodes with descending order and author sort`() =
        runTest(dispatcher) {
            // Given
            val filterState = EpisodeListFilterState(
                isDescend = true,
                sortBy = EpisodeListFilterState.SortBy.AUTHOR
            )

            every {
                episodeRepository.getEpisodes(
                    orderBy = OrderBy.DESCEND,
                    sortBy = EpisodeSortBy.AUTHOR
                )
            } returns flowOf(PagingData.from(emptyList<EpisodeLocal>()))

            val vm = createViewModel()

            vm.updateEpisodeListFilterState(filterState)

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodeList.collect {}
            }

            // When
            runCurrent()

            // Then
            verify(exactly = 1) {
                episodeRepository.getEpisodes(
                    orderBy = OrderBy.DESCEND,
                    sortBy = EpisodeSortBy.AUTHOR
                )
            }

            subscription.cancel()
        }

    @Test
    fun `episodeList requests episodes with ascending order and saved date sort`() =
        runTest(dispatcher) {
            // Given
            val filterState = EpisodeListFilterState(
                isDescend = false,
                sortBy = EpisodeListFilterState.SortBy.SAVED_DATE
            )

            every {
                episodeRepository.getEpisodes(
                    orderBy = OrderBy.ASCEND,
                    sortBy = EpisodeSortBy.SAVED_DATE
                )
            } returns flowOf(PagingData.from(emptyList<EpisodeLocal>()))

            val vm = createViewModel()

            vm.updateEpisodeListFilterState(filterState)

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodeList.collect {}
            }

            // When
            runCurrent()

            // Then
            verify(exactly = 1) {
                episodeRepository.getEpisodes(
                    orderBy = OrderBy.ASCEND,
                    sortBy = EpisodeSortBy.SAVED_DATE
                )
            }

            subscription.cancel()
        }

    @Test
    fun `episodeList requests episodes with descending order and release date sort`() =
        runTest(dispatcher) {
            // Given
            val filterState = EpisodeListFilterState(
                isDescend = true,
                sortBy = EpisodeListFilterState.SortBy.RELEASE_DATE
            )

            every {
                episodeRepository.getEpisodes(
                    orderBy = OrderBy.DESCEND,
                    sortBy = EpisodeSortBy.RELEASE_DATE
                )
            } returns flowOf(PagingData.from(emptyList<EpisodeLocal>()))

            val vm = createViewModel()

            vm.updateEpisodeListFilterState(filterState)

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodeList.collect {}
            }

            // When
            runCurrent()

            // Then
            verify(exactly = 1) {
                episodeRepository.getEpisodes(
                    orderBy = OrderBy.DESCEND,
                    sortBy = EpisodeSortBy.RELEASE_DATE
                )
            }

            subscription.cancel()
        }

    @Test
    fun `updateEpisodeListFilterState requests episodes with updated filter values`() =
        runTest(dispatcher) {
            // Given
            val updatedFilterState = EpisodeListFilterState(
                isDescend = true,
                sortBy = EpisodeListFilterState.SortBy.RELEASE_DATE
            )

            every {
                episodeRepository.getEpisodes(any(), any())
            } returns flowOf(PagingData.from(emptyList<EpisodeLocal>()))

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.episodeList.collect {}
            }

            runCurrent()

            // When
            vm.updateEpisodeListFilterState(updatedFilterState)
            runCurrent()

            // Then
            assertEquals(
                updatedFilterState,
                vm.episodeListFilterState.value
            )

            verify(exactly = 1) {
                episodeRepository.getEpisodes(
                    orderBy = OrderBy.DESCEND,
                    sortBy = EpisodeSortBy.RELEASE_DATE
                )
            }

            subscription.cancel()
        }

    @Test
    fun `deleteEpisode deletes episode from repository`() = runTest(dispatcher) {
        // Given
        coEvery {
            episodeRepository.deleteById(EPISODE_ID)
        } just Runs

        val vm = createViewModel()

        // When
        vm.deleteEpisode(EPISODE_ID)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) {
            episodeRepository.deleteById(EPISODE_ID)
        }
    }

    private fun testEpisodeLocal(
        id: Long,
        title: String
    ) = EpisodeLocal(
        id = id,
        title = title,
        author = "Test author",
        description = "Test description",
        artworkUrl = ARTWORK_URL,
        sourceUrl = SOURCE_URL,
        publishedAt = 100L.seconds
    )

    private fun EpisodeLocal.toExpectedUiModel() = EpisodeUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        artworkUrl = URI(artworkUrl),
        sourceUrl = URI(sourceUrl),
        publishedAt = publishedAt,
        savedAt = savedAt
    )
}
