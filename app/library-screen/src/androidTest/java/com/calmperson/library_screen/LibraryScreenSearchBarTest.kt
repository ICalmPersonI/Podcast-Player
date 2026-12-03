package com.calmperson.library_screen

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
import com.calmperson.library_screen.env.TestActivity
import com.calmperson.library_screen.folder.Folder
import com.calmperson.library_screen.model.EpisodeUiModel
import com.calmperson.library_screen.model.FeedUiModel
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBar
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBarTestTag.EPISODE_LIST
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBarTestTag.FEED_LIST
import com.calmperson.library_screen.search_bar.LibraryScreenSearchBarViewModel
import com.calmperson.library_screen.search_bar.SearchResult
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
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class LibraryScreenSearchBarTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun feedFolderClickingFeed_invokesNavigateToFeedView() {
        val viewModel = createViewModel(
            searchResult = UiState.Success(
                SearchResult.Feeds(
                    listOf(
                        FeedUiModel(
                            id = 1,
                            title = "Android for Beginners",
                            author = "Test author",
                            description = "Test description",
                            imageUrl = null,
                            savedAt = 100.milliseconds
                        )
                    )
                )
            ),
            searchText = "Android"
        )

        var capturedFeedId: Long? = null

        setLibraryScreenSearchBar(
            viewModel = viewModel,
            folder = Folder.Feeds,
            navigateToFeedView = { feedId -> capturedFeedId = feedId }
        )

        composeRule
            .onNodeWithTag("search_bar")
            .performClick()

        composeRule
            .onNodeWithTag(FEED_LIST)
            .performScrollToNode(hasText("Android for Beginners"))

        composeRule
            .onNodeWithText("Android for Beginners")
            .performClick()

        assertEquals(1L, capturedFeedId)
    }

    @Test
    fun episodeFolderClickingEpisode_invokesOnEpisodeClick() {
        val viewModel = createViewModel(
            searchResult = UiState.Success(
                SearchResult.Episodes(
                    listOf(
                        EpisodeUiModel(
                            id = 1,
                            title = "Android for Beginners Episode 1",
                            author = "Test author",
                            description = "Test description",
                            artworkUrl = null,
                            sourceUrl = null,
                            publishedAt = 100.seconds,
                            savedAt = 100.milliseconds
                        )
                    )
                )
            ),
            searchText = "Android"
        )

        var capturedEpisodeId: Long? = null

        setLibraryScreenSearchBar(
            viewModel = viewModel,
            folder = Folder.Episodes,
            onEpisodeClick = { episodeId -> capturedEpisodeId = episodeId }
        )

        composeRule
            .onNodeWithTag("search_bar")
            .performClick()

        composeRule
            .onNodeWithTag(EPISODE_LIST)
            .performScrollToNode(hasText("Android for Beginners Episode 1"))

        composeRule
            .onNodeWithText("Android for Beginners Episode 1")
            .performClick()

        assertEquals(1L, capturedEpisodeId)
    }


    private fun createViewModel(
        searchResult: UiState<SearchResult, Nothing>,
        searchText: String
    ) = mockk<LibraryScreenSearchBarViewModel> {
        every { this@mockk.searchResult } returns MutableStateFlow(searchResult)
        every { this@mockk.searchBarTextField } returns MutableStateFlow(searchText)
        every { updateSearchBarTextField(any()) } just Runs
        every { setFolder(any()) } just Runs
    }

    private fun setLibraryScreenSearchBar(
        viewModel: LibraryScreenSearchBarViewModel,
        folder: Folder,
        navigateToFeedView: (feedId: Long) -> Unit = { },
        onEpisodeClick: (episodeId: Long) -> Unit = { }
    ) {
        composeRule.setContent {
            LibraryScreenSearchBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("search_bar"),
                folder = folder,
                navigateToFeedView = navigateToFeedView,
                onEpisodeClick = onEpisodeClick,
                viewModel = viewModel
            )
        }
    }

}