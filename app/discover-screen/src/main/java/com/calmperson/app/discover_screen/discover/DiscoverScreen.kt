package com.calmperson.app.discover_screen.discover

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calmperson.app.discover_screen.discover.DiscoverScreenTestTag.CATEGORY_GRID
import com.calmperson.app.discover_screen.discover.DiscoverScreenTestTag.MAIN_CONTENT
import com.calmperson.app.discover_screen.discover.DiscoverScreenTestTag.NETWORK_ERROR_PLACEHOLDER
import com.calmperson.app.discover_screen.discover.DiscoverScreenTestTag.PROGRESS_BAR
import com.calmperson.app.discover_screen.discover.search_bar.DiscoverScreenSearchBarViewModel
import com.calmperson.app.discover_screen.discover.search_bar.DiscoverScreenSearchBar
import com.calmperson.app.discover_screen.model.CategoryGroupUiModel
import com.calmperson.podcast_index.api.NetworkError
import com.calmperson.typography.NetworkErrorPlaceholder
import com.calmperson.typography.UiState
import com.calmperson.typography.theme.Dimens
import com.calmperson.typography.R

internal object DiscoverScreenTestTag {
    private const val PREFIX = "discover_screen"

    const val PROGRESS_BAR = "${PREFIX}_progress_bar"
    const val NETWORK_ERROR_PLACEHOLDER = "${PREFIX}_network_error_place_holder"
    const val MAIN_CONTENT = "${PREFIX}_main_content"
    const val CATEGORY_GRID = "${PREFIX}_category_grid"
}

@Composable
private fun TopAppBar(
    navigateToFeedView: (feedId: Long) -> Unit,
    viewModel: DiscoverScreenSearchBarViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(Dimens.SpacingSurface),
        contentAlignment = Alignment.Center
    ) {
        DiscoverScreenSearchBar(
            navigateToFeedView = navigateToFeedView,
            viewModel = viewModel
        )
    }
}

@Composable
fun DiscoverScreen(
    modifier: Modifier = Modifier,
    navigateToFeedView: (feedId: Long) -> Unit,
    navigateToFeedGrid: (categoryId: Int, title: String) -> Unit,
    bottomBar: @Composable (() -> Unit) = { },
    playerMiniControlPane: @Composable () -> Unit,
    screenViewModel: DiscoverScreenViewModel = hiltViewModel(),
    searchBarViewModel: DiscoverScreenSearchBarViewModel = hiltViewModel()
) {
    val state by screenViewModel.categories.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigateToFeedView = navigateToFeedView,
                viewModel = searchBarViewModel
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
                                .testTag(PROGRESS_BAR)
                        )
                    }
                    is UiState.Error -> {
                        NetworkErrorPlaceholder(
                            modifier = Modifier.testTag(NETWORK_ERROR_PLACEHOLDER),
                            error = (state as UiState.Error<NetworkError>).error,
                            onRetry = { screenViewModel.loadCategories() }
                        )
                    }

                    is UiState.Success<List<CategoryGroupUiModel>> -> {
                        val list = (state as UiState.Success<List<CategoryGroupUiModel>>).data
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = Dimens.SpacingSurface,
                                    end = Dimens.SpacingSurface
                                ).testTag(MAIN_CONTENT)
                        ) {
                            Categories(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag(CATEGORY_GRID),
                                categories = list,
                                navigateToFeedGrid = navigateToFeedGrid
                            )
                        }
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().wrapContentHeight()) {
                playerMiniControlPane()
            }
        }
    }
}

@Composable
private fun Categories(
    modifier: Modifier,
    categories: List<CategoryGroupUiModel>,
    navigateToFeedGrid: (categoryId: Int, title: String) -> Unit,
) {
    LazyVerticalGrid(
        modifier = modifier,
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingContent),
        contentPadding = PaddingValues(bottom = Dimens.SpacingContent)
    ) {
        categories.forEach { group ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(group.group.titleResId),
                    style = MaterialTheme.typography.titleLarge,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                    modifier = Modifier.padding(top = Dimens.SpacingContent)
                )
            }

            itemsIndexed(group.categories) { index, item ->
                val title = mapCategoryIdToName(item.id)
                CategoryCard(
                    modifier = Modifier.wrapContentHeight(),
                    title = title,
                    index = index,
                    onClick = {
                        navigateToFeedGrid.invoke(item.id, title)
                    }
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

private val categoryResources = intArrayOf(
    R.string.category_arts,                 // 1
    R.string.category_books,                // 2
    R.string.category_design,               // 3
    R.string.category_fashion,              // 4
    R.string.category_beauty,               // 5
    R.string.category_food,                 // 6
    R.string.category_performing,           // 7
    R.string.category_visual,               // 8
    R.string.category_business,             // 9
    R.string.category_careers,              // 10
    R.string.category_entrepreneurship,     // 11
    R.string.category_investing,            // 12
    R.string.category_management,           // 13
    R.string.category_marketing,             // 14
    R.string.category_non_profit,           // 15
    R.string.category_comedy,               // 16
    R.string.category_interviews,           // 17
    R.string.category_improv,               // 18
    R.string.category_stand_up,             // 19
    R.string.category_education,            // 20
    R.string.category_courses,              // 21
    R.string.category_how_to,               // 22
    R.string.category_language,             // 23
    R.string.category_learning,             // 24
    R.string.category_self_improvement,     // 25
    R.string.category_fiction,              // 26
    R.string.category_drama,                // 27
    R.string.category_history,              // 28
    R.string.category_health,               // 29
    R.string.category_fitness,              // 30
    R.string.category_alternative,          // 31
    R.string.category_medicine,             // 32
    R.string.category_mental,               // 33
    R.string.category_nutrition,             // 34
    R.string.category_sexuality,            // 35
    R.string.category_kids,                 // 36
    R.string.category_family,               // 37
    R.string.category_parenting,            // 38
    R.string.category_pets,                 // 39
    R.string.category_animals,              // 40
    R.string.category_stories,              // 41
    R.string.category_leisure,              // 42
    R.string.category_animation,            // 43
    R.string.category_manga,                // 44
    R.string.category_automotive,           // 45
    R.string.category_aviation,             // 46
    R.string.category_crafts,               // 47
    R.string.category_games,                // 48
    R.string.category_hobbies,              // 49
    R.string.category_home,                 // 50
    R.string.category_garden,               // 51
    R.string.category_video_games,          // 52
    R.string.category_music,                // 53
    R.string.category_commentary,            // 54
    R.string.category_news,                 // 55
    R.string.category_daily,                // 56
    R.string.category_entertainment,         // 57
    R.string.category_government,           // 58
    R.string.category_politics,              // 59
    R.string.category_buddhism,             // 60
    R.string.category_christianity,         // 61
    R.string.category_hinduism,             // 62
    R.string.category_islam,                // 63
    R.string.category_judaism,              // 64
    R.string.category_religion,             // 65
    R.string.category_spirituality,         // 66
    R.string.category_science,              // 67
    R.string.category_astronomy,            // 68
    R.string.category_chemistry,            // 69
    R.string.category_earth,                // 70
    R.string.category_life,                 // 71
    R.string.category_mathematics,          // 72
    R.string.category_natural,              // 73
    R.string.category_nature,               // 74
    R.string.category_physics,              // 75
    R.string.category_social,               // 76
    R.string.category_society,              // 77
    R.string.category_culture,              // 78
    R.string.category_documentary,          // 79
    R.string.category_personal,             // 80
    R.string.category_journals,             // 81
    R.string.category_philosophy,           // 82
    R.string.category_places,               // 83
    R.string.category_travel,               // 84
    R.string.category_relationships,        // 85
    R.string.category_sports,               // 86
    R.string.category_baseball,             // 87
    R.string.category_basketball,            // 88
    R.string.category_cricket,              // 89
    R.string.category_fantasy,              // 90
    R.string.category_football,             // 91
    R.string.category_golf,                 // 92
    R.string.category_hockey,               // 93
    R.string.category_rugby,                // 94
    R.string.category_running,              // 95
    R.string.category_soccer,               // 96
    R.string.category_swimming,             // 97
    R.string.category_tennis,               // 98
    R.string.category_volleyball,           // 99
    R.string.category_wilderness,           // 100
    R.string.category_wrestling,            // 101
    R.string.category_technology,           // 102
    R.string.category_true_crime,           // 103
    R.string.category_tv,                   // 104
    R.string.category_film,                 // 105
    R.string.category_after_shows,          // 106
    R.string.category_reviews,              // 107
    R.string.category_climate,              // 108
    R.string.category_weather,              // 109
    R.string.category_tabletop,             // 110
    R.string.category_role_playing,         // 111
    R.string.category_cryptocurrency        // 112
)

@Composable
fun mapCategoryIdToName(categoryId: Int): String {
    return stringResource(
        categoryResources.getOrNull(categoryId - 1) ?: R.string.category_other
    )
}