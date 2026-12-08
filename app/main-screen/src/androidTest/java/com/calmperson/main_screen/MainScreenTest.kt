package com.calmperson.main_screen

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.main_screen.MainScreenTestTag.PLAYER_MINI_CONTROL_PANE
import com.calmperson.main_screen.env.TestActivity
import com.calmperson.player.PlayerMediaMetadata
import com.calmperson.player.PlayerState
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.net.URI

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class MainScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun playerMiniControlPaneContainer_visibilityDependsOnMetadata() {
        val metadataState = mutableStateOf<PlayerMediaMetadata?>(null)

        composeRule.setContent {
            val visibilityState = remember {
                MutableTransitionState(false)
            }

            PlayerMiniControlPaneContainer(
                visibilityState = visibilityState,
                playerMediaMetadata = metadataState.value,
                playerState = PlayerState.Idle,
                player = null,
                navigateToPlayerControlScreen = {}
            )
        }

        composeRule
            .onNodeWithTag(PLAYER_MINI_CONTROL_PANE)
            .assertDoesNotExist()

        composeRule.runOnIdle {
            metadataState.value = PlayerMediaMetadata(
                mediaId = 0L,
                title = "Test title",
                author = "Author",
                description = "Description",
                artworkUrl = null,
                sourceUrl = URI("https:://example.com")
            )
        }

        composeRule.waitForIdle()

        composeRule
            .onNodeWithTag(PLAYER_MINI_CONTROL_PANE)
            .assertIsDisplayed()

        composeRule.runOnIdle {
            metadataState.value = null
        }

        composeRule.waitForIdle()

        composeRule
            .onNodeWithTag(PLAYER_MINI_CONTROL_PANE)
            .assertDoesNotExist()
    }

}