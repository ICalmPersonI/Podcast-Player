package com.calmperson.app.discover_screen

import com.calmperson.app.discover_screen.discover.DiscoverScreenViewModel
import com.calmperson.app.discover_screen.model.CategoryGroup
import com.calmperson.app.discover_screen.model.CategoryGroupUiModel
import com.calmperson.app.discover_screen.model.CategoryId
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.podcast_index.api.NetworkResult
import com.calmperson.podcast_index.api.PodcastIndexRepository
import com.calmperson.podcast_index.api.model.CategoryRemote
import com.calmperson.typography.UiState
import io.mockk.every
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


@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverScreenViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private val repository = mockk<PodcastIndexRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    private fun createViewModel(): DiscoverScreenViewModel {
        return DiscoverScreenViewModel(
            podcastIndexRepository = repository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `categories is Loading before categories are loaded`() = runTest(dispatcher) {
        // Given
        every {
            repository.getCategories()
        } returns flowOf(NetworkResult.Success(emptyList()))

        val vm = createViewModel()

        // When
        // The scheduled request has not been executed yet.

        // Then
        assertEquals(
            UiState.Loading,
            vm.categories.value
        )
    }

    @Test
    fun `loadCategories emits Success when categories are loaded and grouped correctly`() =
        runTest(dispatcher) {
            // Given
            val categories = listOf(
                testCategoryRemote(id = 1),
                testCategoryRemote(id = 2),
                testCategoryRemote(id = 9),
                testCategoryRemote(id = 16),
                testCategoryRemote(id = 999),
                testCategoryRemote(id = 1000)
            )

            every {
                repository.getCategories()
            } returns flowOf(NetworkResult.Success(categories))

            val vm = createViewModel()

            // When
            advanceUntilIdle()

            // Then
            val expectedGroups = listOf(
                CategoryGroupUiModel(
                    group = CategoryGroup.ARTS,
                    categories = listOf(
                        CategoryId(1),
                        CategoryId(2)
                    )
                ),
                CategoryGroupUiModel(
                    group = CategoryGroup.BUSINESS,
                    categories = listOf(
                        CategoryId(9)
                    )
                ),
                CategoryGroupUiModel(
                    group = CategoryGroup.COMEDY,
                    categories = listOf(
                        CategoryId(16)
                    )
                ),
                CategoryGroupUiModel(
                    group = CategoryGroup.OTHER,
                    categories = listOf(
                        CategoryId(999),
                        CategoryId(1000)
                    )
                )
            )

            assertEquals(
                UiState.Success(expectedGroups),
                vm.categories.value
            )
        }

    @Test
    fun `loadCategories emits Error when request fails`() = runTest(dispatcher) {
        // Given
        val error = mockk<NetworkError>()

        every {
            repository.getCategories()
        } returns flowOf(NetworkResult.Error(error))

        val vm = createViewModel()

        // When
        advanceUntilIdle()

        // Then
        assertEquals(
            UiState.Error(error),
            vm.categories.value
        )
    }

    @Test
    fun `loadCategories requests categories from repository`() = runTest(dispatcher) {
        // Given
        every {
            repository.getCategories()
        } returns flowOf(NetworkResult.Success(emptyList()))

        val vm = createViewModel()

        // When
        advanceUntilIdle()

        // Then
        verify(exactly = 1) {
            repository.getCategories()
        }
    }

    @Test
    fun `loadCategories emits Error when flow emits Success followed by Error`() =
        runTest(dispatcher) {
            // Given
            val categories = listOf(
                testCategoryRemote(id = 1)
            )
            val error = mockk<NetworkError>()

            every {
                repository.getCategories()
            } returns flow {
                emit(NetworkResult.Success(categories))
                emit(NetworkResult.Error(error))
            }

            val vm = createViewModel()

            // When
            advanceUntilIdle()

            // Then
            assertEquals(
                UiState.Error(error),
                vm.categories.value
            )
        }

    @Test
    fun `loadCategories cancels previous request and emits data from latest request`() =
        runTest(dispatcher) {
            // Given
            var firstFlowCancelled = false

            val firstCategory = testCategoryRemote(id = 1)
            val secondCategory = testCategoryRemote(id = 2)

            every {
                repository.getCategories()
            } returnsMany listOf(
                flow {
                    try {
                        emit(NetworkResult.Success(listOf(firstCategory)))
                        awaitCancellation()
                    } finally {
                        firstFlowCancelled = true
                    }
                },
                flowOf(
                    NetworkResult.Success(listOf(secondCategory))
                )
            )

            val vm = createViewModel()

            // When
            // Start the first request.
            runCurrent()

            // Then
            assertEquals(
                UiState.Success(
                    listOf(
                        CategoryGroupUiModel(
                            group = CategoryGroup.ARTS,
                            categories = listOf(CategoryId(1))
                        )
                    )
                ),
                vm.categories.value
            )

            // When
            // Start the second request.
            vm.loadCategories()
            advanceUntilIdle()

            // Then
            assertTrue(firstFlowCancelled)

            assertEquals(
                UiState.Success(
                    listOf(
                        CategoryGroupUiModel(
                            group = CategoryGroup.ARTS,
                            categories = listOf(CategoryId(2))
                        )
                    )
                ),
                vm.categories.value
            )

            verify(exactly = 2) {
                repository.getCategories()
            }
        }

    private fun testCategoryRemote(id: Int): CategoryRemote {
        val category = mockk<CategoryRemote>()

        every {
            category.id
        } returns id

        return category
    }
}
