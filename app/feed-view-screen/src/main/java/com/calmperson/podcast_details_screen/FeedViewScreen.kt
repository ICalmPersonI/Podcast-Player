package com.calmperson.podcast_details_screen

import android.text.Html
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.podcast_details_screen.FeedViewScreenTestTags.MAIN_CONTENT
import com.calmperson.podcast_details_screen.FeedViewScreenTestTags.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.podcast_details_screen.FeedViewScreenTestTags.POP_BACKSTACK_BUTTON
import com.calmperson.podcast_details_screen.FeedViewScreenTestTags.PROGRESS_BAR
import com.calmperson.podcast_details_screen.episode_list.EpisodeList
import com.calmperson.podcast_details_screen.episode_list.EpisodeListViewModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.AsyncImage
import com.calmperson.typography.CollapsingHeaderLayout
import com.calmperson.typography.NetworkErrorPlaceholder
import com.calmperson.typography.R.string
import com.calmperson.typography.UiState
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.toAndroidUri
import java.net.URI

internal object FeedViewScreenTestTags {
    private const val PREFIX = "feed_view_screen"

    const val PROGRESS_BAR = "${PREFIX}_progress_bar"
    const val NETWORK_ERROR_PLACEHOLDER = "${PREFIX}_network_error_placeholder"
    const val MAIN_CONTENT = "${PREFIX}_main_content"
    const val POP_BACKSTACK_BUTTON = "${PREFIX}_pop_backstack_button"
}

@Composable
private fun TopAppBar(
    modifier: Modifier = Modifier,
    popBackStack: () -> Unit
) {
    Box(
        modifier = modifier,
    ) {
        IconButton(
            modifier = Modifier
                .size(Dimens.MinClickableItemSize)
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHighest,
                    shape = CircleShape
                ).align(Alignment.CenterStart)
                .testTag(POP_BACKSTACK_BUTTON),
            onClick = popBackStack
        ) {
            Icon(
                modifier = Modifier
                    .size(Dimens.MinClickableItemSize / 2),
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(string.return_back)
            )
        }
    }
}

@Composable
fun FeedViewScreen(
    modifier: Modifier,
    feedId: Long,
    onEpisodeClick: (episodeId: Long) -> Unit,
    popBackStack: () -> Unit,
    playerMiniControlPane: @Composable () -> Unit,
    viewModel: FeedViewScreenViewModel = hiltViewModel<FeedViewScreenViewModel, FeedViewScreenViewModel.Factory>(
        creationCallback = { factory -> factory.create(feedId) }
    ),
    episodeListViewModel: EpisodeListViewModel = hiltViewModel<EpisodeListViewModel, EpisodeListViewModel.Factory>(
        creationCallback = { factory -> factory.create(feedId) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isSubscribed by viewModel.isSubscribed.collectAsStateWithLifecycle()

    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (state) {
                UiState.Idle,
                UiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(Dimens.IconSizeL)
                            .align(Alignment.Center)
                            .testTag(PROGRESS_BAR)
                    )
                }

                is UiState.Error -> {
                    NetworkErrorPlaceholder(
                        modifier = Modifier.testTag(NETWORK_ERROR_PLACEHOLDER),
                        error = (state as UiState.Error<NetworkError>).error,
                        onRetry = { viewModel.loadFeed() }
                    )
                }

                is UiState.Success<FeedViewScreenState> -> {
                    val state = (state as UiState.Success<FeedViewScreenState>).data

                    val selectedTabIndex= remember { mutableIntStateOf(0) }

                    val headerPaddingLeft = Dimens.SpacingSurface + Dimens.MinClickableItemSize + Dimens.SpacingContent
                    val headerPaddingRight = Dimens.SpacingSurface + Dimens.MinClickableItemSize + Dimens.SpacingContent
                    CollapsingHeaderLayout(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag(MAIN_CONTENT),
                        header = {
                            Header(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        top = Dimens.SpacingContent,
                                        start = headerPaddingLeft,
                                        end = headerPaddingRight
                                    ),
                                artworkUrl = state.artworkUrl
                            )
                        },
                        body = {
                            Body(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight()
                                    .background(color = MaterialTheme.colorScheme.surface),
                                headerPaddingLeft = headerPaddingLeft,
                                headerPaddingRight = headerPaddingRight,
                                state = state,
                                isSubscribed = isSubscribed,
                                onSubscribe = {
                                    viewModel.subscribe(state)
                                    Toast.makeText(context, string.subscribed, Toast.LENGTH_SHORT).show()
                                },
                                onUnsubscribe = {
                                    viewModel.unsubscribe(state)
                                    Toast.makeText(context, string.unsubscribed, Toast.LENGTH_SHORT).show()
                                },
                                selectedTabIndex = selectedTabIndex,
                            )
                        },
                        footer = {
                            Footer(
                                modifier = Modifier.fillMaxSize(),
                                selectedTabIndex = selectedTabIndex.intValue,
                                feedAuthor = state.author,
                                feedDescription = buildAnnotatedString {
                                    append(
                                        Html.fromHtml(state.description, Html.FROM_HTML_MODE_COMPACT).toString()
                                    )
                                },
                                onEpisodeClick = onEpisodeClick,
                                episodeListViewModel = episodeListViewModel
                            )
                        }
                    )
                }
            }
            TopAppBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(Dimens.SpacingSurface)
                    .align(Alignment.TopCenter),
                popBackStack = popBackStack
            )
        }
        Box(modifier = Modifier.fillMaxWidth().wrapContentHeight()) {
            playerMiniControlPane()
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    artworkUrl: URI?
) {
    AsyncImage(
        modifier = modifier,
        imageUrl = artworkUrl?.toAndroidUri()
    )
}

@Composable
private fun Body(
    modifier: Modifier,
    headerPaddingLeft: Dp,
    headerPaddingRight: Dp,
    state: FeedViewScreenState,
    isSubscribed: Boolean,
    onSubscribe: () -> Unit,
    onUnsubscribe: () -> Unit,
    selectedTabIndex: MutableIntState = remember { mutableIntStateOf(0) },
) {
    val tabs = listOf(stringResource(string.episodes), stringResource(string.about))

    Column(
        modifier = modifier
    ) {
        Spacer(modifier = Modifier.height(Dimens.SpacingContent))
        Column(
            modifier = Modifier.padding(
                start = headerPaddingLeft,
                end = headerPaddingRight
            )
        ) {
            Text(
                modifier = Modifier.wrapContentSize(),
                text = state.title,
                style = MaterialTheme.typography.titleLarge,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
            Text(
                modifier = Modifier.wrapContentSize(),
                text = state.author,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(Dimens.SpacingContent))
        Row(
            modifier = Modifier.padding(
                start = headerPaddingLeft,
                end = headerPaddingRight
            )
        ) {
            SubscribeFeedButton(
                isSubscribed = isSubscribed,
                onClick = {
                    if (isSubscribed) onUnsubscribe() else onSubscribe()
                }
            )
        }
        SecondaryTabRow(
            selectedTabIndex = selectedTabIndex.intValue
        ) {
            tabs.forEachIndexed { index, titleText ->
                Tab(
                    modifier = Modifier.wrapContentWidth(),
                    selected = selectedTabIndex.intValue == index,
                    onClick = { selectedTabIndex.intValue = index },
                    text = {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun Footer(
    modifier: Modifier = Modifier,
    selectedTabIndex: Int,
    feedAuthor: String,
    feedDescription: AnnotatedString,
    onEpisodeClick: (episodeId: Long) -> Unit,
    episodeListViewModel: EpisodeListViewModel
) {
    val textScrollState = rememberScrollState()
    when (selectedTabIndex) {
        0 -> {
            EpisodeList(
                modifier = modifier
                    .padding(horizontal = Dimens.SpacingSurface),
                author = feedAuthor,
                onEpisodeClick = onEpisodeClick,
                viewModel = episodeListViewModel
            )
        }
        1 -> {
            Text(
                modifier = modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(all = Dimens.SpacingSurface)
                    .verticalScroll(textScrollState),
                style = MaterialTheme.typography.bodyMedium,
                text = feedDescription
            )
        }
    }
}

@Composable
private fun SubscribeFeedButton(
    modifier: Modifier = Modifier,
    isSubscribed: Boolean,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSubscribed) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 200),
        label = "subscribe_container_color"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSubscribed) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(durationMillis = 200),
        label = "subscribe_content_color"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSubscribed) {
            Color.Transparent
        } else {
            MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(durationMillis = 200),
        label = "subscribe_border_color"
    )

    OutlinedButton(
        modifier = modifier,
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = BorderStroke(
            width = ButtonDefaults.outlinedButtonBorder().width,
            color = borderColor
        )
    ) {
        AnimatedContent(
            targetState = isSubscribed,
            transitionSpec = {
                val enter = fadeIn(animationSpec = tween(150))
                val exit = fadeOut(animationSpec = tween(150))
                enter togetherWith exit
            },
            label = "subscribe_text_transition"
        ) { subscribed ->
            Text(
                text = stringResource(
                    id = if (subscribed) string.unfollow else string.follow
                ),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}