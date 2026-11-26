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
import io.mockk.MockKAnnotations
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

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverScreenViewModelTest {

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

    private fun createViewModel(): DiscoverScreenViewModel {
        return DiscoverScreenViewModel(
            podcastIndexRepository = repository
        )
    }

    @Test
    fun `initial state should be loading`() = runTest {
        every {
            repository.getCategories()
        } returns flowOf(NetworkResult.Success(emptyList()))

        val viewModel = createViewModel()

        assertEquals(
            UiState.Loading,
            viewModel.categories.value
        )
    }

    @Test
    fun `should emit success with categories grouped correctly`() = runTest {
        val categories = listOf(
            createCategoryRemote(id = 1),
            createCategoryRemote(id = 2),
            createCategoryRemote(id = 9),
            createCategoryRemote(id = 16),
            createCategoryRemote(id = 999),
            createCategoryRemote(id = 1000)
        )

        every {
            repository.getCategories()
        } returns flowOf(NetworkResult.Success(categories))

        val viewModel = createViewModel()

        advanceUntilIdle()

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
            viewModel.categories.value
        )
    }

    @Test
    fun `should emit error when repository returns error`() = runTest {
        val expectedError = mockk<NetworkError>()

        every {
            repository.getCategories()
        } returns flowOf(NetworkResult.Error(expectedError))

        val viewModel = createViewModel()

        advanceUntilIdle()

        assertEquals(
            UiState.Error(expectedError),
            viewModel.categories.value
        )
    }

    @Test
    fun `should request categories from repository`() = runTest {
        every {
            repository.getCategories()
        } returns flowOf(NetworkResult.Success(emptyList()))

        createViewModel()

        advanceUntilIdle()

        verify(exactly = 1) {
            repository.getCategories()
        }
    }

    @Test
    fun `should update state when flow emits multiple results`() = runTest {
        val categories = listOf(
            createCategoryRemote(id = 1)
        )
        val expectedError = mockk<NetworkError>()

        every {
            repository.getCategories()
        } returns flow {
            emit(NetworkResult.Success(categories))
            emit(NetworkResult.Error(expectedError))
        }

        val viewModel = createViewModel()

        advanceUntilIdle()

        assertEquals(
            UiState.Error(expectedError),
            viewModel.categories.value
        )
    }

    @Test
    fun `should cancel previous request and emit data from latest request`() = runTest {
        var firstFlowCancelled = false

        val firstCategory = createCategoryRemote(id = 1)
        val secondCategory = createCategoryRemote(id = 2)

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

        val viewModel = createViewModel()

        // Start the first request and receive its Success result.
        runCurrent()

        assertEquals(
            UiState.Success(
                listOf(
                    CategoryGroupUiModel(
                        group = CategoryGroup.ARTS,
                        categories = listOf(CategoryId(1))
                    )
                )
            ),
            viewModel.categories.value
        )

        // Start the second request. The first request should be cancelled.
        viewModel.loadCategories()
        advanceUntilIdle()

        assertTrue(firstFlowCancelled)

        // Verify that StateFlow contains the data from the second request.
        assertEquals(
            UiState.Success(
                listOf(
                    CategoryGroupUiModel(
                        group = CategoryGroup.ARTS,
                        categories = listOf(CategoryId(2))
                    )
                )
            ),
            viewModel.categories.value
        )

        verify(exactly = 2) {
            repository.getCategories()
        }
    }

    private fun createCategoryRemote(id: Int): CategoryRemote {
        val category = mockk<CategoryRemote>()

        every {
            category.id
        } returns id

        return category
    }
}