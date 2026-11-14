package com.calmperson.app.discover_screen.discover

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.app.discover_screen.discover.search_bar.DiscoveryScreenSearchBar
import com.calmperson.app.discover_screen.model.CategoryGroupUiModel
import com.calmperson.typography.NetworkError
import com.calmperson.typography.UiState
import com.calmperson.typography.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
    modifier: Modifier = Modifier,
    navigateToFeedView: (feedId: Long) -> Unit,
) {
    var isSearchBarExpanded by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth().padding(bottom = Dimens.SpacingSurface)) {
        TopAppBar(
            modifier = Modifier.wrapContentHeight().fillMaxWidth(),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            title = {}
        )

        DiscoveryScreenSearchBar(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center),
            onExpandedChange = { value -> isSearchBarExpanded = value },
            expanded = isSearchBarExpanded,
            navigateToFeedView = navigateToFeedView
        )
    }
}
@Composable
fun DiscoveryScreen(
    modifier: Modifier,
    viewModel: DiscoverScreenViewModel = hiltViewModel(),
    navigateToFeedView: (feedId: Long) -> Unit,
    navigateToFeedGrid: (categoryId: Long) -> Unit,
    bottomBar: @Composable (() -> Unit) = { },
    playerMiniControlPane: @Composable (modifier: Modifier) -> Unit,
    playerControlScreenBackHandler: @Composable () -> Unit
) {
    val state by viewModel.categories.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigateToFeedView = navigateToFeedView
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (state) {
                    UiState.Idle,
                    UiState.Loading -> {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .align(Alignment.TopCenter)
                        )
                    }
                    is UiState.Error -> {
                        NetworkError(
                            modifier = Modifier
                                .wrapContentSize()
                                .padding(Dimens.SpacingSurface)
                                .align(Alignment.Center)
                        )
                    }

                    is UiState.Success<List<CategoryGroupUiModel>> -> {
                        Categories(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = Dimens.SpacingSurface,
                                    end = Dimens.SpacingSurface,
                                ),
                            categories = (state as UiState.Success<List<CategoryGroupUiModel>>).data,
                            navigateToFeedGrid = navigateToFeedGrid
                        )
                    }
                }
            }
            playerMiniControlPane(
                Modifier.fillMaxWidth().wrapContentHeight()
            )
        }
        playerControlScreenBackHandler()
    }
}

@Composable
private fun Categories(
    modifier: Modifier,
    categories: List<CategoryGroupUiModel>,
    navigateToFeedGrid: (categoryId: Long) -> Unit
) {
    LazyVerticalGrid(
        modifier = modifier,
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingContent)
    ) {
        categories.forEach { group ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = group.group.title,
                    style = MaterialTheme.typography.titleLarge,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                    modifier = Modifier.padding(top = Dimens.SpacingContent)
                )
            }

            itemsIndexed(group.categories) { index, item ->
                CategoryCard(
                    modifier = Modifier.wrapContentHeight(),
                    title = item.name,
                    index = index,
                    onClick = { navigateToFeedGrid.invoke(item.id) }
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    modifier: Modifier = Modifier,
    title: String,
    index: Int,
    onClick: () -> Unit
) {
    val cardBgColor = getCategoryCardColor(index = index)
    val textColor = MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(Dimens.RadiusM))
            .clickable(onClick = onClick),
        color = cardBgColor,
        shape = RoundedCornerShape(Dimens.RadiusM)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens.RadiusXL, vertical = Dimens.RadiusL)
        ) {
            Text(
                text = title.take(1).uppercase(),
                style = MaterialTheme.typography.displayLarge,
                color = textColor.copy(alpha = 0.08f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = Dimens.RadiusM, y = Dimens.RadiusL)
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }
    }
}

@Composable
private fun getCategoryCardColor(index: Int): Color {
    val isDark = isSystemInDarkTheme()

    val hue = (index * 137.5f) % 360f
    val saturation = if (isDark) 0.35f else 0.40f
    val lightness = if (isDark) 0.22f else 0.92f

    val colorInt = ColorUtils.HSLToColor(floatArrayOf(hue, saturation, lightness))
    return Color(colorInt)
}