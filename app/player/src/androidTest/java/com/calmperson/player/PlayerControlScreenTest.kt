package com.calmperson.player

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.media3.common.Player
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.player.env.TestActivity
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.PLAYING_PROGRESS_BAR
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.PLAY_PAUSE_BUTTON
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.PREPARING_PROGRESS_BAR
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.STEP_BACKWARD_BUTTON
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.STEP_FORWARD_BUTTON
import com.calmperson.player.player_control_screen.PlayerControlScreen
import com.calmperson.player.player_control_screen.PlayerControlScreenState
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.HEADER
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.LIKE_BUTTON
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.MAIN_CONTENT
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.POP_BACKSTACK_BUTTON
import com.calmperson.player.player_control_screen.PlayerControlScreenTestTag.PROGRESS_BAR
import com.calmperson.player.player_control_screen.PlayerControlScreenViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Duration.Companion.seconds

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class PlayerControlScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun progressBarIsVisible_whenUiStateIsIdle() {
        val viewModel = createViewModel(
            uiState = UiState.Idle
        )

        setPlayerControlScreen(viewModel = viewModel)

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

        setPlayerControlScreen(viewModel = viewModel)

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

        setPlayerControlScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = true,
            mainContentDisplayed = false
        )
    }

    @Test
    fun mainContentIsVisible_whenUiStateIsSuccess() {
        val viewModel = createViewModel(
            uiState = UiState.Success(testScreenState())
        )

        setPlayerControlScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )
    }

    @Test
    fun titleAndAuthorAreVisible_whenUiStateIsSuccess() {
        val viewModel = createViewModel(
            uiState = UiState.Success(
                testScreenState(
                    title = "Android for Beginners",
                    author = "Google"
                )
            )
        )

        setPlayerControlScreen(viewModel = viewModel)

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
    fun like_whenUiStateIsSuccess() {
        val viewModel = createViewModel(
            uiState = UiState.Success(
                testScreenState()
            ),
            isLiked = false
        )

        setPlayerControlScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        composeRule
            .onNodeWithTag(LIKE_BUTTON)
            .performClick()

        verify { viewModel.like(any()) }
    }

    @Test
    fun unsubscribe_whenUiStateIsSuccess() {
        val viewModel = createViewModel(
            uiState = UiState.Success(
                testScreenState()
            ),
            isLiked = true
        )

        setPlayerControlScreen(viewModel = viewModel)

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        composeRule
            .onNodeWithTag(LIKE_BUTTON)
            .performClick()

        verify { viewModel.unlike(any()) }
    }

    @Test
    fun clickingPopBack_invokesPopBackStack() {
        val viewModel = createViewModel(
            uiState = UiState.Success(testScreenState())
        )

        var hasPopBackStackInvoked = false

        setPlayerControlScreen(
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

    @Test
    fun preparingProgressBarIsVisible_whenPlayerStateIsIdle() {
        val viewModel = createViewModel()

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Idle
        )

        composeRule
            .onNodeWithTag(PREPARING_PROGRESS_BAR)
            .assertIsDisplayed()
    }

    @Test
    fun preparingProgressBarIsVisible_whenPlayerStateIsLoading() {
        val viewModel = createViewModel()

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Preparing
        )

        composeRule
            .onNodeWithTag(PREPARING_PROGRESS_BAR)
            .assertIsDisplayed()
    }

    @Test
    fun playingProgressBarIsVisible_whenPlayerStateIsPaused() {
        val viewModel = createViewModel()

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Paused
        )

        composeRule
            .onNodeWithTag(PLAYING_PROGRESS_BAR)
            .assertIsDisplayed()
    }

    @Test
    fun playingProgressBarIsVisible_whenPlayerStateIsPlaying() {
        val viewModel = createViewModel()

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Playing
        )

        composeRule
            .onNodeWithTag(PLAYING_PROGRESS_BAR)
            .assertIsDisplayed()
    }

    @Test
    fun controlButtonsAreDisabled_whenPlayerStateIsIdle() {
        val viewModel = createViewModel()

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Idle
        )

        composeRule
            .onNodeWithTag(STEP_BACKWARD_BUTTON)
            .assertIsNotEnabled()
        composeRule
            .onNodeWithTag(STEP_FORWARD_BUTTON)
            .assertIsNotEnabled()
        composeRule
            .onNodeWithTag(PLAY_PAUSE_BUTTON)
            .assertIsNotEnabled()
    }

    @Test
    fun controlButtonsAreDisabled_whenPlayerStateIsPreparing() {
        val viewModel = createViewModel()

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Preparing
        )

        composeRule
            .onNodeWithTag(STEP_BACKWARD_BUTTON)
            .assertIsNotEnabled()
        composeRule
            .onNodeWithTag(STEP_FORWARD_BUTTON)
            .assertIsNotEnabled()
        composeRule
            .onNodeWithTag(PLAY_PAUSE_BUTTON)
            .assertIsNotEnabled()
    }

    @Test
    fun controlButtonsAreEnabled_whenPlayerStateIsPlaying() {
        val viewModel = createViewModel()

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Playing
        )

        composeRule
            .onNodeWithTag(STEP_BACKWARD_BUTTON)
            .assertIsEnabled()
        composeRule
            .onNodeWithTag(STEP_FORWARD_BUTTON)
            .assertIsEnabled()
        composeRule
            .onNodeWithTag(PLAY_PAUSE_BUTTON)
            .assertIsEnabled()
    }

    @Test
    fun controlButtonsAreEnabled_whenPlayerStateIsPaused() {
        val viewModel = createViewModel()

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Paused
        )

        composeRule
            .onNodeWithTag(STEP_BACKWARD_BUTTON)
            .assertIsEnabled()
        composeRule
            .onNodeWithTag(STEP_FORWARD_BUTTON)
            .assertIsEnabled()
        composeRule
            .onNodeWithTag(PLAY_PAUSE_BUTTON)
            .assertIsEnabled()
    }

    @Test
    fun mediaMetadataIsVisible_whenPlayerStateIsPlaying() {
        val viewModel = createViewModel(
            uiState = UiState.Success(
                testScreenState(
                    title = "Test title",
                    author = "Test artist",
                    description = "Description about the test"
                )
            )
        )

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Playing
        )

        composeRule
            .onNodeWithText("Test title")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Test artist")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Description about the test")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun clickingHeader_invokesNavigateToFeedView() {
        val viewModel = createViewModel(
            uiState = UiState.Success(testScreenState(feedId = 1))
        )

        var capturedFeedId: Long? = null

        setPlayerControlScreen(
            viewModel = viewModel,
            playerState = PlayerState.Playing,
            navigateToFeedView = { feedId -> capturedFeedId = feedId }
        )

        composeRule
            .onNodeWithTag(HEADER)
            .performClick()

        assertEquals(1L, capturedFeedId)
    }


    private fun setPlayerControlScreen(
        viewModel: PlayerControlScreenViewModel,
        playerState: PlayerState = PlayerState.Idle,
        navigateToFeedView: (feedId: Long) -> Unit = { },
        popBackStack: () -> Unit = { }
    ) {
        composeRule.setContent {
            PlayerControlScreen(
                modifier = Modifier.fillMaxSize(),
                episodeId = 1,
                player = mockk<Player>(relaxed = true),
                playerState = playerState,
                navigateToFeedView = navigateToFeedView,
                popBackStack = popBackStack,
                viewModel = viewModel
            )
        }
    }

    private fun createViewModel(
        uiState: UiState<PlayerControlScreenState, NetworkError> = UiState.Success(testScreenState()),
        isLiked: Boolean = false
    ) = mockk<PlayerControlScreenViewModel> {
        every { this@mockk.state } returns MutableStateFlow(uiState)
        every { this@mockk.isLiked } returns MutableStateFlow(isLiked)
        every { updateState() } just Runs
        every { like(any()) } just Runs
        every { unlike(any()) } just Runs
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
        title: String = "Title",
        author: String = "Author",
        description: String = "Description",
        feedId: Long = 0
    ) = PlayerControlScreenState(
        title = title,
        author = author,
        description = description,
        artworkUrl = null,
        feedId = feedId,
        episodeId = 0,
        publishedAt = 100.seconds
    )

}