package com.calmperson.library_screen.episode_folder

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
import com.calmperson.library_screen.folder.episode.EpisodeFolder
import com.calmperson.library_screen.folder.episode.EpisodeFolderTestTag.EMPTY_LIST_PLACEHOLDER
import com.calmperson.library_screen.folder.episode.EpisodeFolderTestTag.FILTER_BOTTOM_SHEET
import com.calmperson.library_screen.folder.episode.EpisodeFolderTestTag.FILTER_PANE
import com.calmperson.library_screen.folder.episode.EpisodeFolderViewModel
import com.calmperson.library_screen.folder.episode.EpisodeListFilterState
import com.calmperson.library_screen.model.EpisodeUiModel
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
import kotlin.time.Duration.Companion.seconds

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class EpisodeFolderTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun emptyList_EmptyListPlaceholderIsVisible() {
        val viewModel = createViewModel(emptyList())

        setEpisodeFolder(viewModel = viewModel)

        composeRule
            .onNodeWithTag(EMPTY_LIST_PLACEHOLDER)
            .assertIsDisplayed()
    }

    @Test
    fun nonEmptyList_ListIsVisible() {
        val viewModel = createViewModel(
            listOf(
                testEpisodeUiModel(0, "First Episode"),
                testEpisodeUiModel(1, "Second Episode")
            )
        )

        setEpisodeFolder(viewModel = viewModel)

        composeRule
            .onNodeWithText("First Episode")
            .assertIsDisplayed()
    }

    @Test
    fun clickingEpisode_InvokesOnEpisodeClick() {
        val viewModel = createViewModel(
            listOf(
                testEpisodeUiModel(0, "First Episode"),
                testEpisodeUiModel(1, "Second Episode")
            )
        )

        var capturedEpisodeId: Long? = null

        setEpisodeFolder(
            viewModel = viewModel,
            onEpisodeClick = { episodeId -> capturedEpisodeId = episodeId }
        )

        composeRule
            .onNodeWithText("First Episode")
            .performClick()

        assertEquals(0L, capturedEpisodeId)
    }

    @Test
    fun filterPaneClicking_OpensFilterBottomSheet() {
        val viewModel = createViewModel(emptyList())

        setEpisodeFolder(viewModel = viewModel)

        composeRule
            .onNodeWithTag(FILTER_PANE)
            .performClick()

        composeRule
            .onNodeWithTag( FILTER_BOTTOM_SHEET)
            .assertIsDisplayed()
    }

    private fun setEpisodeFolder(
        viewModel: EpisodeFolderViewModel,
        onEpisodeClick: (episodeId: Long) -> Unit = { }
    ) {
        composeRule.setContent {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val height = this.maxHeight
                EpisodeFolder(
                    modifier = Modifier.fillMaxSize(),
                    availableHeight = height,
                    onEpisodeClick = onEpisodeClick,
                    viewModel = viewModel
                )
            }
        }
    }

    private fun createViewModel(
        list: List<EpisodeUiModel>
    ) = mockk<EpisodeFolderViewModel> {
        every { this@mockk.episodeList } returns MutableStateFlow(PagingData.from(list))
        every { this@mockk.episodeListFilterState } returns MutableStateFlow(EpisodeListFilterState())
    }

    private fun testEpisodeUiModel(
        id: Long,
        title: String = "Test episode",
    ) = EpisodeUiModel(
        id = id,
        title = title,
        author = "Author",
        description = "Test description",
        artworkUrl = null,
        sourceUrl = null,
        publishedAt = 100L.seconds,
        savedAt = 100L.milliseconds
    )

}