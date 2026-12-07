package com.calmperson.player

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.player.env.TestActivity
import com.calmperson.player.mini_control_pane.PlayerMiniControlPane
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.PLAYING_PROGRESS_BAR
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.PLAY_PAUSE_BUTTON
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.PREPARING_PROGRESS_BAR
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.ROOT
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.STEP_BACKWARD_BUTTON
import com.calmperson.player.mini_control_pane.PlayerMiniControlPaneTestTag.STEP_FORWARD_BUTTON
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.net.URI

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class PlayerMiniControlPaneTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun preparingProgressBarIsVisible_whenPlayerStateIsIdle() {
        setMiniControlPane(
            playerState = PlayerState.Idle
        )

        composeRule
            .onNodeWithTag(PREPARING_PROGRESS_BAR)
            .assertIsDisplayed()
    }

    @Test
    fun preparingProgressBarIsVisible_whenPlayerStateIsLoading() {
        setMiniControlPane(
            playerState = PlayerState.Preparing
        )

        composeRule
            .onNodeWithTag(PREPARING_PROGRESS_BAR)
            .assertIsDisplayed()
    }

    @Test
    fun playingProgressBarIsVisible_whenPlayerStateIsPaused() {
        setMiniControlPane(
            playerState = PlayerState.Paused
        )

        composeRule
            .onNodeWithTag(PLAYING_PROGRESS_BAR)
            .assertIsDisplayed()
    }

    @Test
    fun playingProgressBarIsVisible_whenPlayerStateIsPlaying() {
        setMiniControlPane(
            playerState = PlayerState.Playing
        )

        composeRule
            .onNodeWithTag(PLAYING_PROGRESS_BAR)
            .assertIsDisplayed()
    }

    @Test
    fun controlButtonsAreDisabled_whenPlayerStateIsIdle() {
        setMiniControlPane(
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
        setMiniControlPane(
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
        setMiniControlPane(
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
        setMiniControlPane(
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
        setMiniControlPane(
            playerMediaMetadata = testMediaMetadata(
                title = "Test title",
                author = "Test author"
            ),
            playerState = PlayerState.Playing,
        )

        composeRule
            .onNodeWithText("Test title")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Test author")
            .assertIsDisplayed()
    }

    @Test
    fun clickingOnRoot_invokesNavigateToPlayerControlScreen() {
        var hasCallbackInvoked = false

        setMiniControlPane(
            playerState = PlayerState.Playing,
            navigateToPlayerControlScreen = {  hasCallbackInvoked = true }
        )

        composeRule
            .onNodeWithTag(ROOT)
            .performClick()

        assertTrue(hasCallbackInvoked)
    }

    private fun setMiniControlPane(
        playerMediaMetadata: PlayerMediaMetadata = testMediaMetadata(),
        playerState: PlayerState,
        navigateToPlayerControlScreen: () -> Unit = { }
    ) {
        composeRule.setContent {
            PlayerMiniControlPane(
                modifier = Modifier.fillMaxSize(),
                playerMediaMetadata = playerMediaMetadata,
                playerState = playerState,
                player = mockk<Player>(relaxed = true),
                navigateToPlayerControlScreen = navigateToPlayerControlScreen
            )
        }
    }

    private fun testMediaMetadata(
        mediaId: Long = 0L,
        title: String = "Test Title",
        author: String = "Test Author"
    ) = PlayerMediaMetadata(
        mediaId = mediaId,
        title = title,
        author = author,
        description = "",
        artworkUrl = null,
        sourceUrl = URI("https://example.com")
    )

}