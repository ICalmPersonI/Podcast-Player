package com.calmperson.library_screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    viewModel: LibraryScreenViewModel = hiltViewModel()
) {
    val feeds by viewModel.feeds.collectAsState()
    val episodes by viewModel.episodes.collectAsState()

    LazyColumn(
        modifier = modifier
    ) {
        stickyHeader {
            Row {
                Text(
                    modifier = Modifier.wrapContentSize().align(Alignment.CenterVertically),
                    text = stringResource(com.calmperson.typography.R.string.episodes),
                    style = MaterialTheme.typography.titleMedium,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }
        }

        items(feeds) { item ->

        }

    }
}