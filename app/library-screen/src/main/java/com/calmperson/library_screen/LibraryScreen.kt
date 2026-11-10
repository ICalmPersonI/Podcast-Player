package com.calmperson.library_screen

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.calmperson.local_persistence.api.model.Episode
import com.calmperson.local_persistence.api.model.Feed
import com.calmperson.typography.R
import com.calmperson.typography.theme.Dimens

@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    isEpisodesFolderOpen: Boolean,
    onEpisodesFolderClick: () -> Unit,
    onFeedClick: (data: Feed) -> Unit,
    onEpisodeClick: (data: Episode) -> Unit,
    viewModel: LibraryScreenViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    val feeds by viewModel.feeds.collectAsState()
    val episodes by viewModel.episodes.collectAsState()

    LazyColumn(
        modifier = modifier
    ) {
        if (isEpisodesFolderOpen) {
            episodeList(
                episodes = episodes,
                context = context,
                onEpisodeClick = onEpisodeClick
            )

            return@LazyColumn
        }

        stickyHeader {
            EpisodesFolder(onClick = onEpisodesFolderClick)
            HorizontalDivider(thickness = 1.dp)
        }

        feedList(
            feeds = feeds,
            context = context,
            onFeedClick = onFeedClick
        )
    }

}

@Composable
private fun EpisodesFolder(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ListItem(
        modifier = modifier.clickable { onClick.invoke() },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(Dimens.RadiusM)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.size(24.dp),
                    painter = painterResource(R.drawable.bookmark),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        headlineContent = {
            Text(
                text = stringResource(R.string.episodes),
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }
    )
}