package com.calmperson.library_screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.paging.PagingData
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.library_screen.LibraryScreenTestTag.BACK_TO_MAIN_SCREEN_BUTTON
import com.calmperson.library_screen.LibraryScreenTestTag.EPISODE_FOLDER
import com.calmperson.library_screen.LibraryScreenTestTag.FEED_FOLDER
import com.calmperson.library_screen.LibraryScreenTestTag.OPEN_EPISODE_FOLDER_BUTTON
import com.calmperson.library_screen.env.TestActivity
import com.calmperson.library_screen.folder.Folder
import com.calmperson.library_screen.folder.episode.EpisodeFolderViewModel
import com.calmperson.library_screen.folder.episode.EpisodeListFilterState
import com.calmperson.library_screen.folder.feed.FeedFolderViewModel
import com.calmperson.library_screen.folder.feed.FeedListFilterState
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class LibraryScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun feedsFolder_FeedListAndOpenEpisodeFolderButtonAreVisible() {
        val viewModel = createViewModel(Folder.Feeds)

        setLibraryScreen(
            viewModel = viewModel
        )

        composeRule
            .onNodeWithTag(OPEN_EPISODE_FOLDER_BUTTON)
            .assertIsDisplayed()

        composeRule
            .onNodeWithTag(FEED_FOLDER)
            .assertIsDisplayed()

        composeRule
            .onNodeWithTag(EPISODE_FOLDER)
            .assertIsNotDisplayed()
    }

    @Test
    fun episodeFolder_EpisodeListIsVisibleOpenEpisodeFolderButtonIsInvisible() {
        val viewModel = createViewModel(Folder.Episodes)

        setLibraryScreen(
            viewModel = viewModel
        )

        composeRule
            .onNodeWithTag(OPEN_EPISODE_FOLDER_BUTTON)
            .assertIsNotDisplayed()

        composeRule
            .onNodeWithTag(FEED_FOLDER)
            .assertIsNotDisplayed()

        composeRule
            .onNodeWithTag(EPISODE_FOLDER)
            .assertIsDisplayed()
    }

    @Test
    fun episodeFolderClickingBackPress_ReturnsToFeedFolder() {
        val viewModel = createViewModel(Folder.Episodes)

        setLibraryScreen(
            viewModel = viewModel
        )

        composeRule
            .onNodeWithTag(EPISODE_FOLDER)
            .assertIsDisplayed()

        Espresso.pressBack()

        verify {
            viewModel.setFolder(Folder.Feeds)
        }
    }

    @Test
    fun episodeFolderClickingBackButton_ReturnsToFeedFolder() {
        val viewModel = createViewModel(Folder.Episodes)

        setLibraryScreen(
            viewModel = viewModel
        )

        composeRule
            .onNodeWithTag(EPISODE_FOLDER)
            .assertIsDisplayed()

        composeRule
            .onNodeWithTag(BACK_TO_MAIN_SCREEN_BUTTON)
            .performClick()

        verify {
            viewModel.setFolder(Folder.Feeds)
        }
    }

    private fun setLibraryScreen(
        viewModel: LibraryScreenViewModel,
    ) {
        composeRule.setContent {
            LibraryScreen(
                modifier = Modifier.fillMaxSize(),
                navigateToFeedView = { },
                onEpisodeClick = { },
                bottomBar = { },
                playerMiniControlPane = {},
                viewModel = viewModel,
                feedFolderViewModel = createFeedFolderViewModel(),
                episodeFolderViewModel = createEpisodeFolderViewModel()
            )
        }
    }

    private fun createViewModel(
        folder: Folder
    ) = mockk<LibraryScreenViewModel> {
        every { this@mockk.folder } returns MutableStateFlow(folder)
        every { this@mockk.setFolder(any()) } just Runs
    }

    private fun createFeedFolderViewModel() = mockk<FeedFolderViewModel> {
        every { this@mockk.feedList } returns MutableStateFlow(PagingData.empty())
        every { this@mockk.feedListFilterState } returns MutableStateFlow(FeedListFilterState())
    }

    private fun createEpisodeFolderViewModel() = mockk<EpisodeFolderViewModel> {
        every { this@mockk.episodeList } returns MutableStateFlow(PagingData.empty())
        every { this@mockk.episodeListFilterState } returns MutableStateFlow(EpisodeListFilterState())
    }

}