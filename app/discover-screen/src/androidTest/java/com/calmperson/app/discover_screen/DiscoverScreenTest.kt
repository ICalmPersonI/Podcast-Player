package com.calmperson.app.discover_screen

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.app.discover_screen.discover.DiscoverScreenViewModel
import com.calmperson.app.discover_screen.discover.DiscoverScreen
import com.calmperson.app.discover_screen.discover.DiscoverScreenTestTag
import com.calmperson.app.discover_screen.discover.DiscoverScreenTestTag.CATEGORY_GRID
import com.calmperson.app.discover_screen.discover.DiscoverScreenTestTag.MAIN_CONTENT
import com.calmperson.app.discover_screen.discover.DiscoverScreenTestTag.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.app.discover_screen.discover.DiscoverScreenTestTag.PROGRESS_BAR
import com.calmperson.app.discover_screen.env.TestActivity
import com.calmperson.app.discover_screen.model.CategoryGroup
import com.calmperson.app.discover_screen.model.CategoryGroupUiModel
import com.calmperson.app.discover_screen.model.CategoryId
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.R
import com.calmperson.typography.UiState
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class DiscoverScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()


    @Test
    fun progressBarIsVisible_whenUiStateIsIdle() {
        val viewModel = createViewModel(
            uiState = UiState.Idle
        )

        setDiscoverScreen(viewModel)

        assertUiState(
            progressBarDisplayed = true,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = false
        )
    }

    @Test
    fun progressBarIsVisible_whenUiStateIsLoading() {
        val viewModel = createViewModel(
            uiState = UiState.Loading
        )

        setDiscoverScreen(viewModel)

        assertUiState(
            progressBarDisplayed = true,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = false
        )
    }

    @Test
    fun errorPlaceholderIsVisible_whenUiStateIsError() {
        val viewModel = createViewModel(
            uiState = UiState.Error(NetworkError.Timeout)
        )

        setDiscoverScreen(viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = true,
            mainContentDisplayed = false
        )
    }

    @Test
    fun mainContentIsVisible_whenUiStateIsSuccess() {
        val viewModel = createViewModel(
            uiState = UiState.Success(emptyList())
        )

        setDiscoverScreen(viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )
    }

    @Test
    fun clickingCategory_invokesNavigateToFeedGrid() {
        val viewModel = createViewModel(
            uiState = UiState.Success(
                listOf(
                    CategoryGroupUiModel(
                        group = CategoryGroup.ARTS,
                        categories = listOf(
                            CategoryId(1),
                            CategoryId(2)
                        )
                    )
                )
            )
        )

        var capturedCategoryId: Int? = null
        var capturedTitle: String? = null

        setDiscoverScreen(
            viewModel = viewModel,
            navigateToFeedGrid = { categoryId, title ->
                capturedCategoryId = categoryId
                capturedTitle = title
            }
        )

        val context = ApplicationProvider.getApplicationContext<Context>()
        val expectedTitle = context.getString(R.string.category_arts)

        composeRule
            .onNodeWithTag(CATEGORY_GRID)
            .performScrollToNode(hasText(expectedTitle))

        composeRule
            .onNodeWithText(expectedTitle)
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1, capturedCategoryId)
            assertEquals(expectedTitle, capturedTitle)
        }
    }

    private fun createViewModel(
        uiState: UiState<List<CategoryGroupUiModel>, NetworkError>
    ): DiscoverScreenViewModel {

        val uiStateFLow = MutableStateFlow(uiState)

        return mockk<DiscoverScreenViewModel> {
            every { categories } returns uiStateFLow
            every { loadCategories() } just Runs
        }
    }

    private fun setDiscoverScreen(
        viewModel: DiscoverScreenViewModel,
        navigateToFeedGrid: (Int, String) -> Unit = { _, _ -> }
    ) {
        composeRule.setContent {
            DiscoverScreen(
                modifier = Modifier.fillMaxSize(),
                navigateToFeedView = {},
                navigateToFeedGrid = navigateToFeedGrid,
                bottomBar = {},
                playerMiniControlPane = {},
                screenViewModel = viewModel
            )
        }
    }

    private fun assertUiState(
        progressBarDisplayed: Boolean,
        errorPlaceholderDisplayed: Boolean,
        mainContentDisplayed: Boolean
    ) {
        val expectedVisibleTag = when {
            progressBarDisplayed -> PROGRESS_BAR
            errorPlaceholderDisplayed -> NETWORK_ERROR_PLACEHOLDER
            mainContentDisplayed -> MAIN_CONTENT
            else -> error("At least one UI element must be expected to be displayed")
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule
                    .onNodeWithTag(expectedVisibleTag)
                    .assertIsDisplayed()
            }.isSuccess
        }

        assertNodeDisplayed(
            testTag = PROGRESS_BAR,
            expected = progressBarDisplayed
        )

        assertNodeDisplayed(
            testTag = NETWORK_ERROR_PLACEHOLDER,
            expected = errorPlaceholderDisplayed
        )

        assertNodeDisplayed(
            testTag = MAIN_CONTENT,
            expected = mainContentDisplayed
        )
    }

    private fun assertNodeDisplayed(
        testTag: String,
        expected: Boolean
    ) {
        val node = composeRule.onNodeWithTag(testTag)

        if (expected) {
            node.assertIsDisplayed()
        } else {
            node.assertIsNotDisplayed()
        }
    }
}
