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
            playerState = PlayerState.Playing,
            player = mockk<Player>(relaxed = true) {
                every { this@mockk.mediaMetadata } returns MediaMetadata.Builder()
                    .setTitle("Test title")
                    .setArtist("Test artist")
                    .setArtworkUri(null)
                    .build()
            }
        )

        composeRule
            .onNodeWithText("Test title")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Test artist")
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
        player: Player = mockk<Player>(relaxed = true),
        playerState: PlayerState,
        navigateToPlayerControlScreen: () -> Unit = { }
    ) {
        composeRule.setContent {
            PlayerMiniControlPane(
                modifier = Modifier.fillMaxSize(),
                player = player,
                playerState = playerState,
                navigateToPlayerControlScreen = navigateToPlayerControlScreen
            )
        }
    }

}