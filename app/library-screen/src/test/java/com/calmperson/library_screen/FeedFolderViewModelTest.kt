package com.calmperson.library_screen

import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import com.calmperson.library_screen.folder.feed.FeedFolderViewModel
import com.calmperson.library_screen.folder.feed.FeedListFilterState
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.local_persistence.api.FeedRepository
import com.calmperson.local_persistence.api.filter.FeedSortBy
import com.calmperson.local_persistence.api.filter.OrderBy
import com.calmperson.local_persistence.api.model.FeedLocal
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

@OptIn(ExperimentalCoroutinesApi::class)
class FeedFolderViewModelTest {

    private companion object {
        const val FEED_ID = 123L
        const val ARTWORK_URL = "https://example.com/artwork.jpg"
    }

    private val dispatcher = StandardTestDispatcher()

    private val feedRepository = mockk<FeedRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    private fun createViewModel(): FeedFolderViewModel {
        return FeedFolderViewModel(
            feedRepository = feedRepository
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
            FeedListFilterState(),
            vm.feedListFilterState.value
        )
    }

    @Test
    fun `updateFeedListFilterState updates filter state`() = runTest(dispatcher) {
        // Given
        val filterState = FeedListFilterState(
            isDescend = true,
            sortBy = FeedListFilterState.SortBy.AUTHOR
        )

        val vm = createViewModel()

        // When
        vm.updateFeedListFilterState(filterState)

        // Then
        assertEquals(
            filterState,
            vm.feedListFilterState.value
        )
    }

    @Test
    fun `feedList emits mapped feeds when repository returns feeds`() =
        runTest(dispatcher) {
            // Given
            val feeds = listOf(
                testFeedLocal(
                    id = 1L,
                    title = "Podcast 1"
                ),
                testFeedLocal(
                    id = 2L,
                    title = "Podcast 2"
                )
            )

            every {
                feedRepository.getFeeds(any(), any())
            } returns flowOf(PagingData.from(feeds))

            val vm = createViewModel()

            // When
            val pagingData = vm.feedList.first()
            val result = flowOf(pagingData).asSnapshot()

            // Then
            assertEquals(
                listOf(
                    feeds[0].toExpectedUiModel(),
                    feeds[1].toExpectedUiModel()
                ),
                result
            )
        }

    @Test
    fun `feedList requests feeds with ascending order and title sort`() =
        runTest(dispatcher) {
            // Given
            val filterState = FeedListFilterState(
                isDescend = false,
                sortBy = FeedListFilterState.SortBy.TITLE
            )

            every {
                feedRepository.getFeeds(
                    orderBy = OrderBy.ASCEND,
                    sortBy = FeedSortBy.TITLE
                )
            } returns flowOf(PagingData.from(emptyList()))

            val vm = createViewModel()

            vm.updateFeedListFilterState(filterState)

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.feedList.collect {}
            }

            // When
            runCurrent()

            // Then
            verify(exactly = 1) {
                feedRepository.getFeeds(
                    orderBy = OrderBy.ASCEND,
                    sortBy = FeedSortBy.TITLE
                )
            }

            subscription.cancel()
        }

    @Test
    fun `feedList requests feeds with descending order and author sort`() =
        runTest(dispatcher) {
            // Given
            val filterState = FeedListFilterState(
                isDescend = true,
                sortBy = FeedListFilterState.SortBy.AUTHOR
            )

            every {
                feedRepository.getFeeds(
                    orderBy = OrderBy.DESCEND,
                    sortBy = FeedSortBy.AUTHOR
                )
            } returns flowOf(PagingData.from(emptyList()))

            val vm = createViewModel()

            vm.updateFeedListFilterState(filterState)

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.feedList.collect {}
            }

            // When
            runCurrent()

            // Then
            verify(exactly = 1) {
                feedRepository.getFeeds(
                    orderBy = OrderBy.DESCEND,
                    sortBy = FeedSortBy.AUTHOR
                )
            }

            subscription.cancel()
        }

    @Test
    fun `feedList requests feeds with ascending order and saved date sort`() =
        runTest(dispatcher) {
            // Given
            val filterState = FeedListFilterState(
                isDescend = false,
                sortBy = FeedListFilterState.SortBy.SAVED_DATE
            )

            every {
                feedRepository.getFeeds(
                    orderBy = OrderBy.ASCEND,
                    sortBy = FeedSortBy.SAVED_DATE
                )
            } returns flowOf(PagingData.from(emptyList()))

            val vm = createViewModel()

            vm.updateFeedListFilterState(filterState)

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.feedList.collect {}
            }

            // When
            runCurrent()

            // Then
            verify(exactly = 1) {
                feedRepository.getFeeds(
                    orderBy = OrderBy.ASCEND,
                    sortBy = FeedSortBy.SAVED_DATE
                )
            }

            subscription.cancel()
        }

    @Test
    fun `updateFeedListFilterState requests feeds with updated filter values`() =
        runTest(dispatcher) {
            // Given
            val initialFilterState = FeedListFilterState(
                isDescend = false,
                sortBy = FeedListFilterState.SortBy.TITLE
            )

            val updatedFilterState = FeedListFilterState(
                isDescend = true,
                sortBy = FeedListFilterState.SortBy.AUTHOR
            )

            every {
                feedRepository.getFeeds(
                    orderBy = OrderBy.ASCEND,
                    sortBy = FeedSortBy.TITLE
                )
            } returns flowOf(PagingData.from(emptyList()))

            every {
                feedRepository.getFeeds(
                    orderBy = OrderBy.DESCEND,
                    sortBy = FeedSortBy.AUTHOR
                )
            } returns flowOf(PagingData.from(emptyList()))

            val vm = createViewModel()

            vm.updateFeedListFilterState(initialFilterState)

            val subscription = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.feedList.collect {}
            }

            runCurrent()

            // When
            vm.updateFeedListFilterState(updatedFilterState)
            runCurrent()

            // Then
            assertEquals(
                updatedFilterState,
                vm.feedListFilterState.value
            )

            verify(exactly = 1) {
                feedRepository.getFeeds(
                    orderBy = OrderBy.ASCEND,
                    sortBy = FeedSortBy.TITLE
                )
            }

            verify(exactly = 1) {
                feedRepository.getFeeds(
                    orderBy = OrderBy.DESCEND,
                    sortBy = FeedSortBy.AUTHOR
                )
            }

            subscription.cancel()
        }

    @Test
    fun `deleteFeed deletes feed from repository`() = runTest(dispatcher) {
        // Given
        coEvery {
            feedRepository.deleteById(FEED_ID)
        } just Runs

        val vm = createViewModel()

        // When
        vm.deleteFeed(FEED_ID)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) {
            feedRepository.deleteById(FEED_ID)
        }
    }

    private fun testFeedLocal(
        id: Long,
        title: String
    ) = FeedLocal(
        id = id,
        title = title,
        author = "Test author",
        description = "Test description",
        artworkUrl = ARTWORK_URL
    )

    private fun FeedLocal.toExpectedUiModel() = FeedUiModel(
        id = id,
        title = title,
        author = author,
        description = description,
        imageUrl = URI(artworkUrl),
        savedAt = savedAt
    )
}
