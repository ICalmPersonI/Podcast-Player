package com.calmperson.typography

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.SearchBarTestTag.EMPTY_LIST_PLACEHOLDER
import com.calmperson.typography.SearchBarTestTag.IDLE_PLACEHOLDER
import com.calmperson.typography.SearchBarTestTag.INPUT_FIELD
import com.calmperson.typography.SearchBarTestTag.MAIN_CONTENT
import com.calmperson.typography.SearchBarTestTag.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.typography.SearchBarTestTag.PROGRESS_BAR
import com.calmperson.typography.SearchBarTestTag.SEARCH_RESULT
import com.calmperson.typography.theme.Dimens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal object SearchBarTestTag {
    private const val PREFIX = "search_bar"

    const val IDLE_PLACEHOLDER = "${PREFIX}_idle_placeholder"
    const val PROGRESS_BAR = "${PREFIX}_progress_bar"
    const val NETWORK_ERROR_PLACEHOLDER = "${PREFIX}_network_error_place_holder"
    const val MAIN_CONTENT = "${PREFIX}_main_content"

    const val EMPTY_LIST_PLACEHOLDER = "${PREFIX}_empty_list_placeholder"
    const val SEARCH_RESULT = "${PREFIX}_search_result"
    const val INPUT_FIELD = "${PREFIX}_input_field"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T, E : NetworkError> SearchBar(
    modifier: Modifier = Modifier,
    inputFieldState: TextFieldState,
    searchBarState: SearchBarState = rememberSearchBarState(),
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    placeholderText: String,
    idlePlaceholderTitle: String,
    idleSupportingText: String,
    onRetry: () -> Unit = { },
    searchResultData: UiState<List<T>, E>,
    searchResultContent: @Composable (List<T>) -> Unit,
) {
    val leadingIcon = @Composable {
        AnimatedContent(
            targetState = searchBarState.currentValue == SearchBarValue.Expanded,
            transitionSpec = {
                val enter = fadeIn(animationSpec = tween(220, delayMillis = 90)) + scaleIn(initialScale = 0.8f, animationSpec = tween(220, delayMillis = 90))
                val exit = fadeOut(animationSpec = tween(90)) + scaleOut(targetScale = 0.8f, animationSpec = tween(90))
                enter togetherWith exit
            }
        ) { isExpanded ->
            if (isExpanded) {
                IconButton(
                    modifier = Modifier.size(Dimens.MinClickableItemSize),
                    onClick = {
                        coroutineScope.launch {
                            searchBarState.animateToCollapsed()
                        }
                    }
                ) {
                    Icon(
                        modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.collapse_search_bar)
                    )
                }
            } else {
                Box(
                    modifier = Modifier.size(Dimens.MinClickableItemSize),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                }
            }
        }
    }

    val trailingIcon = @Composable {
        AnimatedVisibility(
            visible = searchBarState.currentValue == SearchBarValue.Expanded,
            enter = fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.8f, animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(90)) + scaleOut(targetScale = 0.8f, animationSpec = tween(90))
        ) {
            IconButton(
                modifier = Modifier.size(Dimens.MinClickableItemSize),
                onClick = {
                    inputFieldState.edit {
                        delete(0, inputFieldState.text.length)
                    }
                }
            ) {
                Icon(
                    modifier = Modifier.size(Dimens.MinClickableItemSize / 2),
                    imageVector = Icons.Default.Clear,
                    contentDescription = stringResource(R.string.clear_search_bar_input_field)
                )
            }
        }
    }

    val inputField = @Composable {
        SearchBarDefaults.InputField(
            modifier = Modifier.testTag(INPUT_FIELD),
            textStyle = MaterialTheme.typography.bodyLarge,
            textFieldState = inputFieldState,
            searchBarState = searchBarState,
            onSearch = {
                coroutineScope.launch {
                    searchBarState.animateToCollapsed()
                }
            },
            placeholder = {
                Text(
                    text = placeholderText,
                    style = MaterialTheme.typography.titleMedium,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon
        )
    }

    SearchBar(
        modifier = modifier,
        state = searchBarState,
        inputField = inputField
    )

    ExpandedFullScreenSearchBar(
        inputField = inputField,
        state = searchBarState
    ) {
        when (searchResultData) {
            UiState.Idle -> {
                IdlePlaceholder(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Dimens.SpacingL)
                        .testTag(IDLE_PLACEHOLDER),
                    title = idlePlaceholderTitle,
                    supportingText = idleSupportingText
                )
            }
            UiState.Loading -> {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .testTag(PROGRESS_BAR)
                )
            }
            is UiState.Error<E> -> {
                NetworkErrorPlaceholder(
                    modifier = Modifier.testTag(NETWORK_ERROR_PLACEHOLDER),
                    error = searchResultData.error,
                    backgroundColor = Color.Transparent,
                    onRetry = onRetry
                )
            }
            is UiState.Success<List<T>> -> {
                val items = searchResultData.data
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(MAIN_CONTENT)
                ) {
                    if (items.isEmpty()) {
                        EmptyListPlaceholder(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag(EMPTY_LIST_PLACEHOLDER),
                            title = stringResource(R.string.empty_search_result_title),
                            description = stringResource(R.string.empty_search_result_description)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag(SEARCH_RESULT)
                        ) {
                            searchResultContent.invoke(items)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IdlePlaceholder(
    modifier: Modifier,
    title: String,
    supportingText: String
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(Dimens.SpacingSection))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingInternal))

        Text(
            text = supportingText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}