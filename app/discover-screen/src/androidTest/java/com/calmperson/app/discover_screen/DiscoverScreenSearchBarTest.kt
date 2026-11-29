package com.calmperson.app.discover_screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.app.discover_screen.discover.search_bar.TestTag
import com.calmperson.app.discover_screen.discover.search_bar.DiscoverScreenSearchBarViewModel
import com.calmperson.app.discover_screen.discover.search_bar.DiscoverScreenSearchBar
import com.calmperson.app.discover_screen.env.TestActivity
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class DiscoverScreenSearchBarTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun clickingFeed_invokesNavigateToFeedView() {
        val searchText = MutableStateFlow("Android")

        val searchResultFlow = MutableStateFlow<UiState<List<FeedUiModel>, NetworkError>>(
            UiState.Success(
                listOf(
                    testFeedUiModel(
                        id = 1,
                        title = "Android for Beginners"
                    )
                )
            )
        )

        val viewModel = mockk<DiscoverScreenSearchBarViewModel> {
            every { searchBarTextField } returns searchText
            every { searchResult } returns searchResultFlow
            every { updateSearchBarTextField(any()) } just Runs
            every { search(any()) } just Runs
        }

        var capturedFeedId: Long? = null

        composeRule.setContent {
            DiscoverScreenSearchBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("search_bar"),
                navigateToFeedView = { capturedFeedId = it },
                viewModel = viewModel
            )
        }

        composeRule
            .onNodeWithTag("search_bar")
            .performClick()

        composeRule
            .onNodeWithTag(TestTag.FEED_LIST)
            .performScrollToNode(hasText("Android for Beginners"))

        composeRule
            .onNodeWithText("Android for Beginners")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1L, capturedFeedId)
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