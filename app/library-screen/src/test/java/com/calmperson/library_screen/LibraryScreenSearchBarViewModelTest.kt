package com.calmperson.library_screen

import com.calmperson.library_screen.folder.Folder
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBarViewModel
import com.calmperson.library_screen.search_bar.SearchResult
import com.calmperson.local_persistence.api.EpisodeRepository
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.model.EpisodeLocal
import com.calmperson.local_persistence.api.model.FeedLocal
import com.calmperson.typography.UiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryScreenSearchBarViewModelTest {

    private companion object {
        const val SEARCH_QUERY = "Android"
        const val SECOND_SEARCH_QUERY = "Podcast"

        const val FEED_ID = 123L
        const val EPISODE_ID = 456L

        const val ARTWORK_URL = "https://example.com/artwork.jpg"
        const val SOURCE_URL = "https://example.com/episode.mp3"
    }

    private val dispatcher = StandardTestDispatcher()

    private val feedRepository = mockk<FeedRepository>()
    private val episodeRepository = mockk<EpisodeRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    private fun createViewModel(): LibraryScreenSearchBarViewModel {
        return LibraryScreenSearchBarViewModel(
            feedRepository = feedRepository,
            episodeRepository = episodeRepository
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
    fun `updateSearchBarTextField updates search bar text`() =
        runTest(dispatcher) {
            // Given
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
    fun `searchResult emits Feeds when feed folder is selected`() =
        runTest(dispatcher) {
            // Given
            val feed = testFeedLocal()

            coEvery {
                feedRepository.findBy(SEARCH_QUERY)
            } returns listOf(feed)

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.searchResult.collect()
            }

            runCurrent()

            // When
            vm.updateSearchBarTextField(SEARCH_QUERY)

            advanceTimeBy(400.milliseconds)
            runCurrent()
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    SearchResult.Feeds(
                        listOf(feed.toExpectedUiModel())
                    )
                ),
                vm.searchResult.value
            )

            coVerify(exactly = 1) {
                feedRepository.findBy(SEARCH_QUERY)
            }

            coVerify(exactly = 0) {
                episodeRepository.findBy(any())
            }
        }

    @Test
    fun `searchResult emits Episodes when episode folder is selected`() =
        runTest(dispatcher) {
            // Given
            val episode = testEpisodeLocal()

            coEvery {
                episodeRepository.findBy(SEARCH_QUERY)
            } returns listOf(episode)

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.searchResult.collect()
            }

            runCurrent()

            // When
            vm.setFolder(Folder.Episodes)
            vm.updateSearchBarTextField(SEARCH_QUERY)

            advanceTimeBy(400.milliseconds)
            runCurrent()
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    SearchResult.Episodes(
                        listOf(episode.toExpectedUiModel())
                    )
                ),
                vm.searchResult.value
            )

            coVerify(exactly = 1) {
                episodeRepository.findBy(SEARCH_QUERY)
            }

            coVerify(exactly = 0) {
                feedRepository.findBy(any())
            }
        }

    @Test
    fun `setFolder updates search result when folder changes`() =
        runTest(dispatcher) {
            // Given
            val feed = testFeedLocal()
            val episode = testEpisodeLocal()

            coEvery {
                feedRepository.findBy(SEARCH_QUERY)
            } returns listOf(feed)

            coEvery {
                episodeRepository.findBy(SEARCH_QUERY)
            } returns listOf(episode)

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.searchResult.collect()
            }

            runCurrent()

            // When
            vm.updateSearchBarTextField(SEARCH_QUERY)

            advanceTimeBy(400.milliseconds)
            runCurrent()
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    SearchResult.Feeds(
                        listOf(feed.toExpectedUiModel())
                    )
                ),
                vm.searchResult.value
            )

            // When
            vm.setFolder(Folder.Episodes)
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    SearchResult.Episodes(
                        listOf(episode.toExpectedUiModel())
                    )
                ),
                vm.searchResult.value
            )

            coVerify(exactly = 1) {
                feedRepository.findBy(SEARCH_QUERY)
            }

            coVerify(exactly = 1) {
                episodeRepository.findBy(SEARCH_QUERY)
            }
        }

    @Test
    fun `searchResult emits Idle when search query is blank`() =
        runTest(dispatcher) {
            // Given
            val feed = testFeedLocal()

            coEvery {
                feedRepository.findBy(SEARCH_QUERY)
            } returns listOf(feed)

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.searchResult.collect()
            }

            runCurrent()

            // When
            vm.updateSearchBarTextField(SEARCH_QUERY)

            advanceTimeBy(400.milliseconds)
            runCurrent()
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    SearchResult.Feeds(
                        listOf(feed.toExpectedUiModel())
                    )
                ),
                vm.searchResult.value
            )

            // When
            vm.updateSearchBarTextField("   ")

            advanceTimeBy(400.milliseconds)
            runCurrent()
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Idle,
                vm.searchResult.value
            )

            coVerify(exactly = 1) {
                feedRepository.findBy(SEARCH_QUERY)
            }

            coVerify(exactly = 0) {
                feedRepository.findBy("   ")
            }
        }

    @Test
    fun `searchResult updates only after debounce timeout`() =
        runTest(dispatcher) {
            // Given
            val feed = testFeedLocal()

            coEvery {
                feedRepository.findBy(SEARCH_QUERY)
            } returns listOf(feed)

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.searchResult.collect()
            }

            runCurrent()

            // When
            vm.updateSearchBarTextField(SEARCH_QUERY)

            advanceTimeBy(399.milliseconds)
            runCurrent()

            // Then
            coVerify(exactly = 0) {
                feedRepository.findBy(SEARCH_QUERY)
            }

            assertEquals(
                UiState.Idle,
                vm.searchResult.value
            )

            // When
            advanceTimeBy(1.milliseconds)
            runCurrent()
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    SearchResult.Feeds(
                        listOf(feed.toExpectedUiModel())
                    )
                ),
                vm.searchResult.value
            )

            coVerify(exactly = 1) {
                feedRepository.findBy(SEARCH_QUERY)
            }
        }

    @Test
    fun `searchResult searches only with latest query after debounce`() =
        runTest(dispatcher) {
            // Given
            val feed = testFeedLocal()

            coEvery {
                feedRepository.findBy(SEARCH_QUERY)
            } returns listOf(feed)

            val vm = createViewModel()

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.searchResult.collect()
            }

            runCurrent()

            // When
            vm.updateSearchBarTextField(SECOND_SEARCH_QUERY)

            advanceTimeBy(200.milliseconds)

            vm.updateSearchBarTextField(SEARCH_QUERY)

            advanceTimeBy(399.milliseconds)
            runCurrent()

            // Then
            coVerify(exactly = 0) {
                feedRepository.findBy(any())
            }

            // When
            advanceTimeBy(1.milliseconds)
            runCurrent()
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Success(
                    SearchResult.Feeds(
                        listOf(feed.toExpectedUiModel())
                    )
                ),
                vm.searchResult.value
            )

            coVerify(exactly = 1) {
                feedRepository.findBy(SEARCH_QUERY)
            }

            coVerify(exactly = 0) {
                feedRepository.findBy(SECOND_SEARCH_QUERY)
            }
        }

    private fun testFeedLocal() = FeedLocal(
        id = FEED_ID,
        title = "Test podcast",
        author = "Test author",
        description = "Test description",
        artworkUrl = ARTWORK_URL
    )

    private fun testEpisodeLocal() = EpisodeLocal(
        id = EPISODE_ID,
        title = "Test episode",
        author = "Test author",
        description = "Test description",
        artworkUrl = ARTWORK_URL,
        sourceUrl = SOURCE_URL,
        publishedAt = 100L.seconds
    )

    private fun FeedLocal.toExpectedUiModel() = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = URI(artworkUrl),
        savedAt = savedAt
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
