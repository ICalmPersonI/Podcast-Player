package com.calmperson.podcast_details_screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.podcast_details_screen.env.TestActivity
import com.calmperson.podcast_details_screen.episode_list.EpisodeListViewModel
import com.calmperson.podcast_details_screen.episode_list.EpisodeList
import com.calmperson.podcast_details_screen.episode_list.EpisodeListTestTag.EMPTY_LIST_PLACEHOLDER
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterState
import com.calmperson.podcast_details_screen.episode_list.EpisodeListTestTag.FILTER_BUTTON_SHEET
import com.calmperson.podcast_details_screen.episode_list.EpisodeListTestTag.FILTER_PANE
import com.calmperson.podcast_details_screen.episode_list.EpisodeListTestTag.LIKE_BUTTON
import com.calmperson.podcast_details_screen.episode_list.EpisodeListTestTag.MAIN_CONTENT
import com.calmperson.podcast_details_screen.episode_list.EpisodeListTestTag.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.podcast_details_screen.episode_list.EpisodeListTestTag.PROGRESS_BAR
import com.calmperson.podcast_details_screen.model.EpisodeUiModel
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
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Duration.Companion.seconds

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class EpisodeListTest {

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
            uiState = UiState.Success(listOf())
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )
    }

    @Test
    fun notEmptyList_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                listOf(
                    testEpisodeUiModel(0, "First Episode"),
                    testEpisodeUiModel(1, "Second Episode")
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
            .onNodeWithText("First Episode")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Second Episode")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun emptyList_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(emptyList())
        )

        setFeedGridScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        composeRule
            .onNodeWithTag(EMPTY_LIST_PLACEHOLDER)
            .assertIsDisplayed()
    }

    @Test
    fun episodeClicking_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                listOf(
                    testEpisodeUiModel(0, "First Episode"),
                    testEpisodeUiModel(1, "Second Episode")
                )
            )
        )

        var capturedEpisodeId: Long? = null
        setFeedGridScreen(
            viewModel = viewModel,
            onEpisodeClick = { episodeId -> capturedEpisodeId = episodeId }
        )

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        composeRule
            .onNodeWithText("First Episode")
            .performScrollTo()
            .performClick()

        assertEquals(0L, capturedEpisodeId)
    }

    @Test
    fun likeEpisode_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                listOf(
                    testEpisodeUiModel(0, "First Episode", false),
                    testEpisodeUiModel(1, "Second Episode")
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
            .onAllNodes(hasTestTag(LIKE_BUTTON))
            .onFirst()
            .performScrollTo()
            .performClick()

        verify { viewModel.likeEpisode(any(), any()) }
    }

    @Test
    fun unlikeEpisode_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                listOf(
                    testEpisodeUiModel(0, "First Episode", true),
                    testEpisodeUiModel(1, "Second Episode")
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
            .onAllNodes(hasTestTag(LIKE_BUTTON))
            .onFirst()
            .performScrollTo()
            .performClick()

        verify { viewModel.unlikeEpisode(any()) }
    }

    @Test
    fun openFilterBottomSheet_whenUiStateIsSuccess() {
        val viewModel = createViewScreenViewModel(
            uiState = UiState.Success(
                listOf(
                    testEpisodeUiModel(0, "First Episode"),
                    testEpisodeUiModel(1, "Second Episode")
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
            .onNodeWithTag(FILTER_PANE)
            .performClick()

        composeRule.onNodeWithTag(FILTER_BUTTON_SHEET)
            .assertIsDisplayed()
    }

    private fun createViewScreenViewModel(
        uiState: UiState<List<EpisodeUiModel>, NetworkError>
    ): EpisodeListViewModel = mockk<EpisodeListViewModel> {
        every { this@mockk.state } returns MutableStateFlow(uiState)
        every { this@mockk.loadEpisodes(any()) } just Runs
        every { this@mockk.likeEpisode(any(), any()) } just Runs
        every { this@mockk.unlikeEpisode(any()) } just Runs
        every { this@mockk.filterState } returns MutableStateFlow(EpisodeListFilterState())
        every { this@mockk.updateEpisodeListFilterState(any()) } just Runs
    }

    private fun setFeedGridScreen(
        onEpisodeClick: (episodeId: Long) -> Unit = { },
        viewModel: EpisodeListViewModel,
    ) {
        composeRule.setContent {
            EpisodeList(
                modifier = Modifier.fillMaxSize(),
                author = "Author",
                onEpisodeClick = onEpisodeClick,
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

    private fun testEpisodeUiModel(
        id: Long,
        title: String = "Test episode",
        isLiked: Boolean = false
    ) = EpisodeUiModel(
        id = id,
        title = title,
        description = "Test description",
        artworkUrl = null,
        sourceUrl = null,
        publishedAt = 100L.seconds,
        isLiked = isLiked
    )
}