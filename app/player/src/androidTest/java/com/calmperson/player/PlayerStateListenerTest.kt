package com.calmperson.player

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.player.env.TestActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class PlayerStateListenerTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun initialStateIsReported() {
        val player = mockk<Player>(relaxed = true)
        val listenerSlot = slot<Player.Listener>()

        val mediaItem = MediaItem.Builder()
            .setMediaId("42")
            .build()

        every { player.currentMediaItem } returns mediaItem
        every { player.playbackState } returns Player.STATE_READY
        every { player.isPlaying } returns true
        every { player.addListener(capture(listenerSlot)) } just Runs

        val states = mutableListOf<PlayerState>()
        val mediaItemIds = mutableListOf<Long?>()

        composeRule.setContent {
            PlayerStateListener(
                player = player,
                onStateChange = { states.add(it) },
                onMediaItemIdChange = { mediaItemIds.add(it) }
            )
        }

        composeRule.waitForIdle()

        assertEquals(
            listOf(PlayerState.Playing),
            states
        )

        assertEquals(
            listOf(42L),
            mediaItemIds
        )

        verify(exactly = 1) {
            player.addListener(any())
        }
    }

    @Test
    fun playerEventsUpdateState() {
        val player = mockk<Player>(relaxed = true)
        val listenerSlot = slot<Player.Listener>()

        val mediaItem = MediaItem.Builder()
            .setMediaId("42")
            .build()

        var currentItem: MediaItem? = mediaItem
        var playbackState = Player.STATE_BUFFERING
        var isPlaying = false

        every { player.currentMediaItem } answers {
            currentItem
        }

        every { player.playbackState } answers {
            playbackState
        }

        every { player.isPlaying } answers {
            isPlaying
        }

        every { player.addListener(capture(listenerSlot)) } just Runs

        val states = mutableListOf<PlayerState>()
        val mediaItemIds = mutableListOf<Long?>()

        val events = mockk<Player.Events>(relaxed = true)

        composeRule.setContent {
            PlayerStateListener(
                player = player,
                onStateChange = { states.add(it) },
                onMediaItemIdChange = { mediaItemIds.add(it) }
            )
        }

        composeRule.waitForIdle()

        composeRule.runOnIdle {
            val listener = listenerSlot.captured

            // READY + isPlaying = true
            playbackState = Player.STATE_READY
            isPlaying = true
            listener.onEvents(player, events)

            // READY + isPlaying = false
            isPlaying = false
            listener.onEvents(player, events)

            // ENDED
            playbackState = Player.STATE_ENDED
            listener.onEvents(player, events)

            // IDLE
            playbackState = Player.STATE_IDLE
            listener.onEvents(player, events)

            // No media item
            currentItem = null
            listener.onEvents(player, events)
        }

        composeRule.waitForIdle()

        assertEquals(
            listOf(
                PlayerState.Preparing,
                PlayerState.Playing,
                PlayerState.Paused,
                PlayerState.Paused,
                PlayerState.Idle,
                PlayerState.Idle
            ),
            states
        )

        assertEquals(
            listOf(42L, 42L, 42L, 42L, 42L, null),
            mediaItemIds
        )
    }

    @Test
    fun listenerIsRemovedWhenComposableIsDisposed() {
        val player = mockk<Player>(relaxed = true)
        val listenerSlot = slot<Player.Listener>()

        every { player.currentMediaItem } returns null
        every { player.addListener(capture(listenerSlot)) } just Runs

        val isVisible = mutableStateOf(true)

        composeRule.setContent {
            if (isVisible.value) {
                PlayerStateListener(
                    player = player,
                    onStateChange = {},
                    onMediaItemIdChange = {}
                )
            }
        }

        composeRule.waitForIdle()

        val registeredListener = listenerSlot.captured

        composeRule.runOnIdle {
            isVisible.value = false
        }

        composeRule.waitForIdle()

        verify(exactly = 1) {
            player.removeListener(registeredListener)
        }
    }
}