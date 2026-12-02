package com.calmperson.podcast_details_screen

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.podcast_details_screen.FeedViewScreenTestTags.MAIN_CONTENT
import com.calmperson.podcast_details_screen.FeedViewScreenTestTags.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.podcast_details_screen.FeedViewScreenTestTags.POP_BACKSTACK_BUTTON
import com.calmperson.podcast_details_screen.FeedViewScreenTestTags.PROGRESS_BAR
import com.calmperson.podcast_details_screen.env.TestActivity
import com.calmperson.podcast_details_screen.episode_list.EpisodeListViewModel
import com.calmperson.podcast_details_screen.episode_list.EpisodeListTestTag
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterState
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.UiState
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class FeedViewScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun progressBarIsVisible_whenUiStateIsIdle() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Idle
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = true,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = false
        )
    }

    @Test
    fun progressBarIsVisible_whenUiStateIsLoading() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Loading
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = true,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = false
        )
    }

    @Test
    fun errorPlaceholderIsVisible_whenUiStateIsError() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Error(NetworkError.Timeout)
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = true,
            mainContentDisplayed = false
        )
    }

    @Test
    fun mainContentIsVisible_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(testScreenState())
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )
    }

    @Test
    fun titleAndAuthorAreVisible_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                testScreenState(
                    title = "Android for Beginners",
                    author = "Google"
                )
            )
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        composeRule
            .onNodeWithText("Android for Beginners")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Google")
            .assertIsDisplayed()
    }

    @Test
    fun episodeListIsVisible_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                testScreenState()
            )
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        val context = ApplicationProvider.getApplicationContext<Context>()

        composeRule
            .onNodeWithText(context.getString(com.calmperson.typography.R.string.episodes))
            .performClick()

        composeRule
            .onNodeWithTag(EpisodeListTestTag.EMPTY_LIST_PLACEHOLDER)
            .assertIsDisplayed()
    }

    @Test
    fun descriptionIsVisible_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                testScreenState(
                    description = "Description"
                )
            )
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        val context = ApplicationProvider.getApplicationContext<Context>()

        composeRule
            .onNodeWithText(context.getString(com.calmperson.typography.R.string.about))
            .performClick()

        composeRule
            .onNodeWithText("Description")
            .assertIsDisplayed()
    }

    @Test
    fun subscribe_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                testScreenState()
            ),
            isSubscribed = false
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        val context = ApplicationProvider.getApplicationContext<Context>()

        composeRule
            .onNodeWithText(context.getString(com.calmperson.typography.R.string.follow))
            .performClick()

        verify { viewModel.subscribe(any()) }
    }

    @Test
    fun unsubscribe_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                testScreenState()
            ),
            isSubscribed = true
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        val context = ApplicationProvider.getApplicationContext<Context>()

        composeRule
            .onNodeWithText(context.getString(com.calmperson.typography.R.string.unfollow))
            .performClick()

        verify { viewModel.unsubscribe(any()) }
    }

    @Test
    fun clickingPopBack_invokesPopBackStack() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(testScreenState())
        )

        var hasPopBackStackInvoked = false

        setFeedGridScreen(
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

    private fun createViewScreenViewModel(
        uiState: UiState<FeedViewScreenState, NetworkError>,
        isSubscribed: Boolean = false
    ): FeedViewScreenViewModel = mockk<FeedViewScreenViewModel> {
        every { this@mockk.state } returns MutableStateFlow(uiState)
        every { this@mockk.loadFeed() } just Runs
        every { this@mockk.isSubscribed } returns MutableStateFlow(isSubscribed)
        every { this@mockk.subscribe(any()) } just Runs
        every { this@mockk.unsubscribe(any()) } just Runs
    }

    private fun createEpisodeListViewModel(): EpisodeListViewModel = mockk<EpisodeListViewModel> {
        every { this@mockk.filterState } returns MutableStateFlow(EpisodeListFilterState())
        every { this@mockk.updateEpisodeListFilterState(any()) } just Runs
        every { this@mockk.state } returns MutableStateFlow(UiState.Success(emptyList()))
        every { this@mockk.loadEpisodes(any()) } just Runs
        every { this@mockk.likeEpisode(any(), any()) } just Runs
        every { this@mockk.unlikeEpisode(any()) } just Runs
    }

    private fun setFeedGridScreen(
        viewModel: FeedViewScreenViewModel,
        onEpisodeClick: (episodeId: Long) -> Unit = { },
        popBackStack: () -> Unit = { },
    ) {
        composeRule.setContent {
            FeedViewScreen(
                modifier = Modifier.fillMaxSize(),
                feedId = 0,
                onEpisodeClick = onEpisodeClick,
                popBackStack = popBackStack,
                playerMiniControlPane = { },
                viewModel = viewModel,
                episodeListViewModel = createEpisodeListViewModel()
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
                    .onNodeWithTag(expectedVisibleTag, useUnmergedTree = true)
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

    private fun testScreenState(
        feedId: Long = 0,
        title: String = "Title",
        author: String = "Author",
        description: String = "Description"
    ) = FeedViewScreenState(
        feedId = feedId,
        title = title,
        author = author,
        description = description,
        artworkUrl = null
    )
}