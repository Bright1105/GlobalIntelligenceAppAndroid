package global.app.globalintelligence.ui.screens.followerAndFollowing

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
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
import global.app.globalintelligence.R
import global.app.globalintelligence.model.FollowerItem
import global.app.globalintelligence.ui.screens.posts.EmptyPostsState
import global.app.globalintelligence.ui.screens.profile.GlobalTextField
import global.app.globalintelligence.ui.theme.AppDimens
import io.ktor.client.plugins.api.Send


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowItemScreen(
    viewModel: FollowViewModel,
    onBackClicked: () -> Unit,
    isFriend: Boolean,
    onUserClicked: (String) -> Unit
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val followState = viewModel.followState.value
    val friendsState = viewModel.friendState.value

    val displayList = viewModel.filteredItems.value

    val displayFriends = viewModel.filterFriends.value

    val lazyStaggeredGridState = rememberLazyStaggeredGridState()

    val shouldLoadMoreFollow = remember {
        derivedStateOf {
            val totalItems = lazyStaggeredGridState.layoutInfo.totalItemsCount
            val lastVisibleItem = lazyStaggeredGridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItem >= totalItems - 2 && totalItems > 0
        }
    }

    LaunchedEffect(shouldLoadMoreFollow.value) {
        if (isFriend) {
            if (shouldLoadMoreFollow.value && !friendsState.isLoading && !friendsState.endReached) {
                viewModel.loadNextFriend()
            }
        } else {
            if (shouldLoadMoreFollow.value && !followState.isLoading && !followState.endReached) {
                viewModel.loadNextFollow()
            }
        }

    }

    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(followState.error) {
        followState.error?.let {
            snackBarHostState.showSnackbar(it)
        }
    }

    LaunchedEffect(Unit) {
        if (isFriend) {
            viewModel.loadNextFriend()
        } else {
            viewModel.loadNextFollow()
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = if (isFriend) {
                                stringResource(R.string.friends)
                            } else {
                                if (uiState.isFollower) stringResource(R.string.followers) else stringResource(R.string.following)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClicked) {
                            Icon(
                                painter = painterResource(R.drawable.back), contentDescription = stringResource(R.string.back), tint = Color.Black
                            )
                        }
                    },
                    windowInsets = WindowInsets(0,0,0,0),
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { padding ->

        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            PullToRefreshBox(
                isRefreshing = if (isFriend) {
                    friendsState.isLoading && friendsState.items.isNotEmpty()
                } else {
                    followState.isLoading && followState.items.isNotEmpty()
                },
                onRefresh = {
                    if (isFriend) {
                        viewModel.loadFriends(friendsState.isLoading && friendsState.items.isNotEmpty())
                    } else {
                        viewModel.getFollow()
                    }

                },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyVerticalStaggeredGrid(
                    state = lazyStaggeredGridState,
                    columns = StaggeredGridCells.Adaptive(AppDimens.dp_250),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
                    verticalItemSpacing = AppDimens.paddingSmall,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(AppDimens.paddingSmall)
                ) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        Column {
                            GlobalTextField(
                                value = uiState.search,
                                onValueChange = { viewModel.onSearchChanged(it) },
                                label = stringResource(R.string.searchUsers),
                                leadIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.search),
                                        contentDescription = stringResource(R.string.search),
                                        tint = Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                keyboardActions = KeyboardActions(
                                    onSearch = {

                                    }
                                ),
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth().padding(AppDimens.paddingMedium),
                            )
                            GlobalHorizontalDivider()
                        }
                    }

                    if (displayList.isEmpty() && !followState.isInitialLoading) {
                        item(span = StaggeredGridItemSpan.FullLine) {
                            EmptyPostsState(message = if (uiState.isFollower) "No followers" else "You aren't followed",category = "")
                        }
                    } else if (followState.isInitialLoading) {
                        item(
                            span = StaggeredGridItemSpan.FullLine
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(AppDimens.paddingLarge), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(30.dp),
                                    color = Color.Blue
                                )
                            }
                        }
                    } else {
                        items(displayList, key = {it.userId} ) { follow ->
                            FollowImageAndText(
                                item = follow,
                                onFollowClick = { viewModel.toggleFollow(follow.userId) },
                                onUserClicked = { onUserClicked(follow.userId) }
                            )
                        }

                        if (followState.isLoading && !followState.endReached) {
                            item(span = StaggeredGridItemSpan.FullLine) {
                                Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                                    CircularProgressIndicator(Modifier.size(24.dp), color = Color.Blue)
                                }
                            }
                        }
                    }

                }
            }
        }

    }

}

@Composable
fun GlobalHorizontalDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        color = Color(0xFFF0F2F5),
        modifier = modifier.fillMaxWidth().padding(vertical = AppDimens.paddingSmall)
    )
}

@Composable
private fun FollowImageAndText(
    item: FollowerItem,
    onFollowClick: () -> Unit,
    onUserClicked: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable { onUserClicked() }
            .padding(horizontal = AppDimens.paddingMedium, vertical = AppDimens.paddingSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {

        AsyncImage(
            model = item.profileImageUri,
            contentDescription = null,
            placeholder = painterResource(R.drawable.loading),
            error = painterResource(R.drawable.user),
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(50.dp)
                .clip(CircleShape)
                .border(1.dp, Color.LightGray.copy(0.5f), CircleShape)
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.fullName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "@${item.username}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            if (item.bio.isNotBlank()) {
                Text(
                    text = item.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray.copy(0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .width(200.dp)
                )
            }
        }
        Spacer(Modifier.width(8.dp))

        Button(
            onClick = onFollowClick,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (item.following) Color(0xFFF0F2F5) else Color.Blue,
                contentColor = if (item.following) Color.Black else Color.White
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            modifier = Modifier.height(36.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {

                Icon(
                    painter = painterResource(
                        if (item.following) R.drawable.unfollow else R.drawable.follow
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (item.following) stringResource(R.string.followering) else stringResource(R.string.follow),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}