package com.calmperson.library_screen.feed_folder

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.PagingData
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.library_screen.env.TestActivity
import com.calmperson.library_screen.folder.feed.FeedFolder
import com.calmperson.library_screen.folder.feed.FeedFolderTestTag.EMPTY_LIST_PLACEHOLDER
import com.calmperson.library_screen.folder.feed.FeedFolderTestTag.FILTER_BOTTOM_SHEET
import com.calmperson.library_screen.folder.feed.FeedFolderTestTag.FILTER_PANE
import com.calmperson.library_screen.folder.feed.FeedFolderViewModel
import com.calmperson.library_screen.folder.feed.FeedListFilterState
import com.calmperson.library_screen.model.FeedUiModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Duration.Companion.milliseconds

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class FeedFolderTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun emptyList_EmptyListPlaceholderIsVisible() {
        val viewModel = createViewModel(emptyList())

        setFeedFolder(viewModel = viewModel)

        composeRule
            .onNodeWithTag(EMPTY_LIST_PLACEHOLDER)
            .assertIsDisplayed()
    }

    @Test
    fun nonEmptyList_ListIsVisible() {
        val viewModel = createViewModel(
            listOf(
                testFeedUiModel(0, "First Feed"),
                testFeedUiModel(1, "Second Feed")
            )
        )

        setFeedFolder(viewModel = viewModel)

        composeRule
            .onNodeWithText("First Feed")
            .assertIsDisplayed()
    }

    @Test
    fun clickingEpisode_InvokesOnEpisodeClick() {
        val viewModel = createViewModel(
            listOf(
                testFeedUiModel(0, "First Feed"),
                testFeedUiModel(1, "Second Feed")
            )
        )

        var capturedFeedId: Long? = null

        setFeedFolder(
            viewModel = viewModel,
            navigateToFeedView = { feedId -> capturedFeedId = feedId }
        )

        composeRule
            .onNodeWithText("First Feed")
            .performClick()

        assertEquals(0L, capturedFeedId)
    }

    @Test
    fun filterPaneClicking_OpensFilterBottomSheet() {
        val viewModel = createViewModel(emptyList())

        setFeedFolder(viewModel = viewModel)

        composeRule
            .onNodeWithTag(FILTER_PANE)
            .performClick()

        composeRule
            .onNodeWithTag( FILTER_BOTTOM_SHEET)
            .assertIsDisplayed()
    }

    private fun setFeedFolder(
        viewModel: FeedFolderViewModel,
        navigateToFeedView: (feedId: Long) -> Unit = { },
    ) {
        composeRule.setContent {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val height = this.maxHeight
                FeedFolder(
                    modifier = Modifier.fillMaxSize(),
                    availableHeight = height,
                    navigateToFeedView = navigateToFeedView,
                    viewModel = viewModel
                )
            }
        }
    }

    private fun createViewModel(
        list: List<FeedUiModel>
    ) = mockk<FeedFolderViewModel> {
        every { this@mockk.feedList } returns MutableStateFlow(PagingData.from(list))
        every { this@mockk.feedListFilterState } returns MutableStateFlow(FeedListFilterState())
    }

    private fun testFeedUiModel(
        id: Long,
        title: String = "Test Feed",
    ) = FeedUiModel(
        id = id,
        title = title,
        author = "Author",
        description = "Test description",
        imageUrl = null,
        savedAt = 100L.milliseconds
    )

}