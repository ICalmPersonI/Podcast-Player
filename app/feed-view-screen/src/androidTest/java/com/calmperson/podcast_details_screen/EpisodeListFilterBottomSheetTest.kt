package com.calmperson.podcast_details_screen

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.podcast_details_screen.env.TestActivity
import com.calmperson.podcast_details_screen.episode_list.EpisodeListViewModel.Companion.MAX_EPISODES_PER_PAGE_OPTIONS
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterBottomSheet
import com.calmperson.podcast_details_screen.episode_list.filter.EpisodeListFilterState
import com.calmperson.typography.R.string
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalMaterial3Api::class)
@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class EpisodeListFilterBottomSheetTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun clickingFilterOptions_invokesCorrespondingCallbacks() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        var capturedDescendChange: Boolean? = null
        var capturedMaxItemChange: Int? = null

        composeRule.setContent {
            EpisodeListFilterBottomSheet(
                modifier = Modifier.fillMaxSize(),
                sheetState = rememberModalBottomSheetState(),
                filterState = EpisodeListFilterState(),
                onDescendChange = { isDescend -> capturedDescendChange = isDescend  },
                onMaxItemsChange = { maxItems -> capturedMaxItemChange = maxItems },
                onSinceChange = { },
                onDismissRequest = { }
            )
        }

        composeRule
            .onNodeWithText(context.getString(string.oldest_first))
            .performScrollTo()
            .performClick()

        composeRule
            .onNodeWithText(MAX_EPISODES_PER_PAGE_OPTIONS[1].toString())
            .performScrollTo()
            .performClick()

        assertEquals(false, capturedDescendChange)
        assertEquals(MAX_EPISODES_PER_PAGE_OPTIONS[1], capturedMaxItemChange)
    }
}