package com.calmperson.typography

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.style.TextOverflow
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.SearchBarTestTag.EMPTY_LIST_PLACEHOLDER
import com.calmperson.typography.SearchBarTestTag.MAIN_CONTENT
import com.calmperson.typography.SearchBarTestTag.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.typography.SearchBarTestTag.PROGRESS_BAR
import com.calmperson.typography.SearchBarTestTag.SEARCH_RESULT
import com.calmperson.typography.env.TestActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalMaterial3Api::class)
@RunWith(AndroidJUnit4::class)
class SearchBarTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun idlePlaceholderIsVisible_whenUiStateIsIdle() {
        setSearchBar(
            idlePlaceholderTitle = "Idle Title",
            idleSupportingText = "Idle supporting text",
            searchResultData = UiState.Idle
        )

        composeRule
            .onNodeWithText("Idle Title")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Idle supporting text")
            .assertIsDisplayed()
    }

    @Test
    fun progressBarIsVisible_whenUiStateIsLoading() {
        setSearchBar(
            searchResultData = UiState.Loading
        )

        assertUiState(
            progressBarDisplayed = true,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = false
        )
    }

    @Test
    fun errorPlaceholderIsVisible_whenUiStateIsError() {
        setSearchBar(
            searchResultData = UiState.Error(NetworkError.Timeout)
        )

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = true,
            mainContentDisplayed = false
        )
    }

    @Test
    fun emptyListPlaceholderIsVisible_whenUiStateIsSuccessWithEmptyList() {
        setSearchBar(
            searchResultData = UiState.Success(emptyList())
        )

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        composeRule
            .onNodeWithTag(EMPTY_LIST_PLACEHOLDER)
            .assertIsDisplayed()
    }

    @Test
    fun itemsAreVisible_whenUiStateIsSuccessWithNonEmptyList() {
        setSearchBar(
            searchResultData = UiState.Success(
                listOf(
                    SearchResultTestObject("Result 1"),
                    SearchResultTestObject("Result 2"),
                    SearchResultTestObject("Result 3")
                )
            )
        )

        assertUiState(
            progressBarDisplayed = false,
            errorPlaceholderDisplayed = false,
            mainContentDisplayed = true
        )

        composeRule
            .onNodeWithTag(SEARCH_RESULT)
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Result 1")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Result 2")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Result 3")
            .performScrollTo()
            .assertIsDisplayed()
    }

    private data class SearchResultTestObject(
        val text: String
    )

    @OptIn(ExperimentalMaterial3Api::class)
    private fun setSearchBar(
        placeholderText: String = "Placeholder",
        idlePlaceholderTitle: String = "Idle placeholder",
        idleSupportingText: String = "Idle support text",
        searchResultData: UiState<List<SearchResultTestObject>, NetworkError>
    ) {
        composeRule.setContent {
            val inputFieldState = rememberTextFieldState("")
            val searchBarState = rememberSearchBarState(SearchBarValue.Expanded)
            val coroutineScope = rememberCoroutineScope()
            val scrollState = rememberScrollState()

            SearchBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                inputFieldState = inputFieldState,
                searchBarState = searchBarState,
                coroutineScope = coroutineScope,
                placeholderText = placeholderText,
                idlePlaceholderTitle = idlePlaceholderTitle,
                idleSupportingText = idleSupportingText,
                onRetry = { },
                searchResultData = searchResultData,
            ) { searchResult ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    searchResult.forEach { data ->
                        ListItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(),
                            headlineContent = {
                                Text(
                                    text = data.text,
                                    style = MaterialTheme.typography.titleMedium,
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    private fun assertUiState(
        progressBarDisplayed: Boolean,
        errorPlaceholderDisplayed: Boolean,
        mainContentDisplayed: Boolean
    ) {
        val expectedVisibleTag = when {
            progressBarDisplayed -> PROGRESS_BAR
            errorPlaceholderDisplayed -> NETWORK_ERROR_PLACEHOLDER
            mainContentDisplayed -> MAIN_CONTENT
            else -> error("At least one UI element must be expected to be displayed")
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule
                    .onNodeWithTag(expectedVisibleTag)
                    .assertIsDisplayed()
            }.isSuccess
        }

        assertNodeDisplayed(
            testTag = PROGRESS_BAR,
            expected = progressBarDisplayed
        )

        assertNodeDisplayed(
            testTag = NETWORK_ERROR_PLACEHOLDER,
            expected = errorPlaceholderDisplayed
        )

        assertNodeDisplayed(
            testTag = MAIN_CONTENT,
            expected = mainContentDisplayed
        )
    }

    private fun assertNodeDisplayed(
        testTag: String,
        expected: Boolean
    ) {
        val node = composeRule.onNodeWithTag(testTag)

        if (expected) {
            node.assertIsDisplayed()
        } else {
            node.assertIsNotDisplayed()
        }
    }

}