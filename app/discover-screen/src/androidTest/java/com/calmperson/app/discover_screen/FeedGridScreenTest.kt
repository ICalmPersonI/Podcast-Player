package com.calmperson.app.discover_screen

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
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.app.discover_screen.env.TestActivity
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreen
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.EMPTY_GRID_PLACEHOLDER
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.FEED_GRID
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.MAIN_CONTENT
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.POP_BACKSTACK_BUTTON
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenTestTag.PROGRESS_BAR
import com.calmperson.app.discover_screen.feed_grid.FeedGridScreenViewModel
import com.calmperson.app.discover_screen.model.FeedUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.UiState
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class FeedGridScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun progressBarIsVisible_whenUiStateIsIdle() {
        val viewModel = createViewModel(
            uiState = UiState.Idle
        )

        setFeedGridScreen(0, "Title", viewModel)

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

        setFeedGridScreen(0, "Title", viewModel)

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

        setFeedGridScreen(0, "Title", viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = true,
            mainContentDisplayed = false
        )
    }

    @Test
    fun mainContentIsVisible_whenUiStateIsSuccessWithEmptyList() {
        val viewModel = createViewModel(
            uiState = UiState.Success(emptyList())
        )

        setFeedGridScreen(0, "Title", viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule
                    .onNodeWithTag(EMPTY_GRID_PLACEHOLDER)
                    .assertIsDisplayed()
            }.isSuccess
        }
    }

    @Test
    fun mainContentIsVisible_whenUiStateIsSuccessWithNonEmptyList() {
        val viewModel = createViewModel(
            uiState = UiState.Success(
                listOf(
                    testFeedUiModel(0, "Android"),
                    testFeedUiModel(1, "Kotlin")
                )
            )
        )

        setFeedGridScreen(0, "Title", viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule
                    .onNodeWithTag(FEED_GRID)
                    .assertIsDisplayed()
            }.isSuccess
        }
    }

    @Test
    fun clickingFeed_invokesNavigateToFeedView() {
        val viewModel = createViewModel(
            uiState = UiState.Success(
                listOf(
                    testFeedUiModel(0, "Android"),
                    testFeedUiModel(1, "Kotlin")
                )
            )
        )

        var capturedFeedId: Long? = null

        setFeedGridScreen(
            categoryId = 0,
            title = "Title",
            viewModel = viewModel,
            navigateToFeedView = { feedId -> capturedFeedId = feedId }
        )

        composeRule
            .onNodeWithTag(FEED_GRID)
            .performScrollToNode(hasText("Android"))

        composeRule
            .onNodeWithText("Android")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(0L, capturedFeedId)
        }
    }

    @Test
    fun clickingPopBack_invokesPopBackStack() {
        val viewModel = createViewModel(
            uiState = UiState.Success(
                listOf(
                    testFeedUiModel(0, "Android"),
                    testFeedUiModel(1, "Kotlin")
                )
            )
        )

        var hasPopBackStackInvoked = false

        setFeedGridScreen(
            categoryId = 0,
            title = "Title",
            viewModel = viewModel,
            popBackStack = { hasPopBackStackInvoked = true }
        )

        composeRule
            .onNodeWithTag(POP_BACKSTACK_BUTTON)
            .performClick()

        composeRule.runOnIdle {
            assertTrue(hasPopBackStackInvoked)
        }
    }

    private fun createViewModel(
        uiState: UiState<List<FeedUiModel>, NetworkError>
    ): FeedGridScreenViewModel {
        val uiStateFlow = MutableStateFlow(uiState)

        return mockk<FeedGridScreenViewModel> {
            every { state } returns uiStateFlow
            every { loadFeeds() } just Runs
        }
    }

    private fun setFeedGridScreen(
        categoryId: Int,
        title: String,
        viewModel: FeedGridScreenViewModel,
        navigateToFeedView: (feedId: Long) -> Unit = { _ -> },
        popBackStack: () -> Unit = { },
    ) {
        composeRule.setContent {
            FeedGridScreen(
                modifier = Modifier.fillMaxSize(),
                categoryId = categoryId,
                title = title,
                navigateToFeedView = navigateToFeedView,
                popBackStack = popBackStack,
                bottomBar = { },
                playerMiniControlPane = { },
                viewModel = viewModel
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

    private fun testFeedUiModel(
        id: Long,
        title: String
    ) = FeedUiModel(
        id = id,
        title = title,
        author = "Test author",
        description = "Test description",
        imageUrl = null
    )
}