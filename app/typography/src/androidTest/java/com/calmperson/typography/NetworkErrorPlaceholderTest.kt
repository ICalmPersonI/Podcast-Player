package com.calmperson.typography

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.NetworkErrorPlaceholderTestTag.RETRY_BUTTON
import com.calmperson.typography.NetworkErrorPlaceholderTestTag.TRY_AGAIN
import com.calmperson.typography.NetworkErrorPlaceholderTestTag.UNAVAILABLE_RESOURCE
import com.calmperson.typography.env.TestActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NetworkErrorPlaceholderTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Test
    fun connectionError_showsTryAgain() {
        composeRule.setContent {
            NetworkErrorPlaceholder(
                error = NetworkError.Connection
            )
        }

        composeRule
            .onNodeWithTag(TRY_AGAIN)
            .assertIsDisplayed()

        composeRule
            .onNodeWithTag(UNAVAILABLE_RESOURCE)
            .assertDoesNotExist()
    }

    @Test
    fun timeoutError_showsTryAgain() {
        composeRule.setContent {
            NetworkErrorPlaceholder(
                error = NetworkError.Timeout
            )
        }

        composeRule
            .onNodeWithTag(TRY_AGAIN)
            .assertIsDisplayed()

        composeRule
            .onNodeWithTag(UNAVAILABLE_RESOURCE)
            .assertDoesNotExist()
    }

    @Test
    fun http429Error_showsTryAgain() {
        composeRule.setContent {
            NetworkErrorPlaceholder(
                error = NetworkError.Http(429)
            )
        }

        composeRule
            .onNodeWithTag(TRY_AGAIN)
            .assertIsDisplayed()
    }

    @Test
    fun http5xxError_showsTryAgain() {
        val errorCode = mutableIntStateOf(500)


        composeRule.setContent {
            NetworkErrorPlaceholder(
                error = NetworkError.Http(errorCode.intValue)
            )
        }

        val errorCodes = listOf(500, 503, 599)

        errorCodes.forEach { code ->
            composeRule.runOnIdle {
                errorCode.intValue = code
            }

            composeRule
                .onNodeWithTag(TRY_AGAIN)
                .assertIsDisplayed()

            composeRule.onNodeWithTag(UNAVAILABLE_RESOURCE)
                .assertDoesNotExist()
        }
    }

    @Test
    fun http4xxError_showsUnavailableResource() {
        val errorCode = mutableIntStateOf(400)

        composeRule.setContent {
            NetworkErrorPlaceholder(
                error = NetworkError.Http(errorCode.intValue)
            )
        }

        val errorCodes = listOf(400, 401, 403, 404)

        errorCodes.forEach { code ->
            composeRule.runOnIdle {
                errorCode.intValue = code
            }

            composeRule.onNodeWithTag(UNAVAILABLE_RESOURCE)
                .assertIsDisplayed()

            composeRule.onNodeWithTag(TRY_AGAIN)
                .assertDoesNotExist()
        }
    }

    @Test
    fun serializationError_showsUnavailableResource() {
        composeRule.setContent {
            NetworkErrorPlaceholder(
                error = NetworkError.Serialization
            )
        }

        composeRule
            .onNodeWithTag(UNAVAILABLE_RESOURCE)
            .assertIsDisplayed()

        composeRule
            .onNodeWithTag(TRY_AGAIN)
            .assertDoesNotExist()
    }

    @Test
    fun retryButton_invokesOnRetry() {
        var retryCalled = false

        composeRule.setContent {
            NetworkErrorPlaceholder(
                error = NetworkError.Connection,
                onRetry = {
                    retryCalled = true
                }
            )
        }

        composeRule
            .onNodeWithTag(RETRY_BUTTON)
            .performClick()

        assertTrue(retryCalled)
    }
}