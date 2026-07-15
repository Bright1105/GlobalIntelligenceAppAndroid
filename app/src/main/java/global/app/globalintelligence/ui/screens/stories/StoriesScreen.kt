package global.app.globalintelligence.ui.screens.stories

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import global.app.globalintelligence.R

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.model.NewsArticle
import global.app.globalintelligence.ui.theme.AppDimens

enum class NewsTabs(val title: String) {
    TOP_NEWS("Latest"),
    Crypto("Crypto"),
    ENTERTAINMENT("Entertainment"),
    SPORTS("Sports"),
    BUSINESS("Business"),
    TECHNOLOGY("Technology"),
    SCIENCE("Science"),
    HEALTH("Health")
}



@Composable
fun StoriesScreen(
    viewModel: StoriesViewModel,
    onNavigate: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var isInitialLoadDone by rememberSaveable { mutableStateOf(false) }

    val state = viewModel.paginationState.value
    val gridState = rememberLazyStaggeredGridState()

    val shouldLoadMoore = remember {
        derivedStateOf {
            val lastItem = gridState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastItem != null && lastItem.index >= gridState.layoutInfo.totalItemsCount - 2
        }
    }

    LaunchedEffect(shouldLoadMoore.value) {
        if (shouldLoadMoore.value && !state.isLoading && !state.endReached) {
            viewModel.loadNews(index = selectedTab)
        }
    }
    LaunchedEffect(Unit) {
        // Initial load for the first tab
        if (!isInitialLoadDone) {
            viewModel.loadNews(index = selectedTab)
            isInitialLoadDone = true
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = AppDimens.paddingMedium,
            containerColor = Color.White,
            divider = {
                HorizontalDivider(
                    color = Color.Black.copy(0.1f),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            indicator = {}
        ) {
            NewsTabs.entries.forEachIndexed { index, tabs ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                       // selectedTab = index
                       // viewModel.loadNews(index = index)
                    },
                    text = {
                        StoriesTab(
                            text = tabs.title,
                            selected = selectedTab == index,
                            onClick = {
                                selectedTab = index
                                viewModel.loadNews(index = index)
                            }
                        )
                    },
                    modifier = Modifier.padding(vertical = AppDimens.paddingSmall)
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {



            if (uiState.isLoading && uiState.articles.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }


            LazyVerticalStaggeredGrid (
                state = gridState,
                columns = StaggeredGridCells.Adaptive(AppDimens.dp_250),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
                verticalItemSpacing = AppDimens.paddingSmall,
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.items, key = { it.id }) { article ->
                    StoriesCard(
                        articles = article,
                        onArticleClicked = {
                            viewModel.selectArticle(article)
                            onNavigate()
                        }
                    )
                }

                if (state.isLoading && !state.isInitialLoading) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(16.dp).size(30.dp).align(Alignment.BottomCenter),
                            color = Color.Blue,
                        )
                    }
                }
            }

            if (state.isInitialLoading) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp), color = Color.Blue)
                }
            }
        }

    }

}

@Composable
private fun StoriesCard(
    articles: NewsArticle,
    onArticleClicked: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.paddingMedium, vertical = AppDimens.paddingSmall),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        onClick = { onArticleClicked() }
    ) {
        Column(modifier = Modifier.padding(bottom = AppDimens.paddingMedium)) {
            StoriesImage(
                url = articles.imageUrl,
                contentDescription = articles.title,
                sector = articles.category,
            )
            Column(modifier = Modifier.padding(AppDimens.paddingMedium)) {
                Spacer(Modifier.height(AppDimens.paddingMedium))
                Text(
                    text = "${articles.sourceName} . ${articles.publishedAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(AppDimens.dp_5))
                Text(
                    text = articles.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(AppDimens.dp_10))
                Text(
                    text = articles.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Start,
                    fontWeight = FontWeight.Normal,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(AppDimens.paddingMedium))
                HorizontalDivider(
                    color = Color.Black.copy(0.1f),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(AppDimens.paddingSmall))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StoriesIcon(
                        icon = R.drawable.heart,
                        description = R.string.favourite,
                        numOf = "1123"
                    )
                    StoriesIcon(
                        icon = R.drawable.comment,
                        description = R.string.comment,
                        numOf = "112",
                    )
                    StoriesIcon(
                        icon = R.drawable.arrows,
                        description = R.string.repost,
                        numOf = "23",
                    )
                }
            }
        }

    }
}

@Composable
fun StoriesTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        selected = selected,
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) Color.Blue else Color.DarkGray.copy(0.1f),
        contentColor = if (selected) Color.White else Color.Black
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = AppDimens.paddingMedium,
                vertical = 8.dp
            )
        )
    }
}
@Composable
fun StoriesIcon(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int,
    @StringRes description: Int,
    numOf: String,
    onClick: () -> Unit = {},
    color: Color = Color.Black
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = stringResource(description),
            tint = color,
            modifier = Modifier
                .size(AppDimens.iconSmall)
                .padding(end = 4.dp)
        )
        Text(
            text = numOf,
            style = MaterialTheme.typography.labelMedium,
            color = Color.Black,
            fontWeight = FontWeight.SemiBold,
        )
    }
}


@Composable
private fun StoriesImage(
    url: String?,
    contentDescription: String?,
    sector: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxWidth()
            .height(AppDimens.dp_250)
            .clip(MaterialTheme.shapes.medium)
    ) {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.loading_img),
            error = painterResource(R.drawable.ic_connection_error),
            modifier = modifier.fillMaxSize()
        )
        Text(
            text = sector.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(AppDimens.paddingSmall)
                .background(color = Color.Blue.copy(0.8f), shape = MaterialTheme.shapes.small)
                .padding(horizontal = AppDimens.paddingSmall, vertical = 6.dp)
        )
    }
}