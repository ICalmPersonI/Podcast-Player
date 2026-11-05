package com.calmperson.library_screen.search_bar

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.typography.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreenSearchBar(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    viewModel: LibraryScreenSearchBarViewModel = hiltViewModel(),
) {

    val textFieldValue by viewModel.searchBarTextField.collectAsStateWithLifecycle()
    //val searchResult by viewModel.searchResult.collectAsStateWithLifecycle()

    Box(
        modifier = modifier.semantics { isTraversalGroup = true },
        contentAlignment = Alignment.TopCenter
    ) {
        SearchBar(
            modifier = Modifier.semantics { traversalIndex = 0f },
            inputField = {
                SearchBarDefaults.InputField(
                    query = textFieldValue,
                    onQueryChange = { value ->
                        if (textFieldValue != value) {
                            viewModel.updateSearchBarTextField(value)
                        }
                    },
                    onSearch = { onExpandedChange(false) },
                    expanded = expanded,
                    onExpandedChange = onExpandedChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.library_screen_search_bar_title),
                            style = MaterialTheme.typography.titleMedium,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                )
            },
            expanded = expanded,
            onExpandedChange = onExpandedChange,
        ) {
            /*
            val items = searchResult?.feeds ?: return@SearchBar
            val context = LocalContext.current
            LazyColumn {
                items(items) { item ->
                    Feed(
                        modifier = Modifier.clickable { onFeedClick.invoke(item) },
                        context = context,
                        data = item
                    )
                }
            }

             */
        }
    }
}