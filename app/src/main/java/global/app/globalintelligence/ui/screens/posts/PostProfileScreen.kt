package global.app.globalintelligence.ui.screens.posts

import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.Profile
import global.app.globalintelligence.R
import global.app.globalintelligence.ui.screens.profile.ProfileMetaItem
import global.app.globalintelligence.ui.screens.profile.formatTimestamp
import global.app.globalintelligence.ui.theme.AppDimens


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostProfile(
    viewModel: PostViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onBackClicked: () -> Unit
) {
    val userPosts by viewModel.userPosts.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val dateJoined = formatTimestamp(uiState.userBasicInfo.dateJoined)

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
            ) {
                CenterAlignedTopAppBar(
                    modifier = Modifier.fillMaxWidth(),
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Text(
                            text = stringResource(R.string.profile),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClicked,
                            modifier = Modifier
                                .size(30.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.back),
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
                HorizontalDivider(
                    color = Color.Black.copy(0.1f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) {innerPadding ->
        LazyVerticalStaggeredGrid (
            columns = StaggeredGridCells.Adaptive(AppDimens.dp_250),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
            verticalItemSpacing = AppDimens.paddingSmall,
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            item(span = StaggeredGridItemSpan.FullLine) {
                if (!uiState.fetchingUserProfile) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(AppDimens.paddingMedium)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AsyncImage(
                                model = uiState.userBasicInfo.profileImageUri,
                                contentDescription = null,
                                placeholder = painterResource(R.drawable.loading),
                                error = painterResource(R.drawable.networkerror),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color.LightGray, CircleShape)
                            )
                            Spacer(Modifier.width(AppDimens.paddingMedium))
                            Column(
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = uiState.userBasicInfo.fullName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black
                                )
                                Text(
                                    text = "@${uiState.userBasicInfo.username}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.Gray
                                )
                                Spacer(Modifier.height(4.dp))
                                ProfileMetaItem(R.drawable.calendar,
                                    dateJoined,
                                    color = Color.Gray
                                )
                            }
                        }
                        Spacer(Modifier.height(AppDimens.paddingMedium))
                        Text(
                            text = uiState.userBasicInfo.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = TextAlign.Start
                        )
                        Spacer(Modifier.height(AppDimens.paddingMedium))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ProfileStatItem(userPosts.size, stringResource(R.string.posts))
                            ProfileStatItem(uiState.userStats.followersCount, stringResource(R.string.followers))
                            ProfileStatItem(uiState.userStats.followingCount, stringResource(R.string.followering))
                        }
                        Spacer(Modifier.width(AppDimens.paddingMedium))
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
                            modifier = Modifier.fillMaxWidth().padding(AppDimens.paddingMedium),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                text = stringResource(R.string.follow),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize().padding(AppDimens.paddingLarge), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier,
                            color = Color.Blue
                        )
                    }
                }

            }

            if (!uiState.fetchingUserProfile) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    Text(
                        text = "${stringResource(R.string.posts)}  (${userPosts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = AppDimens.paddingMedium, vertical = AppDimens.paddingSmall)
                    )
                }
            }


            if (userPosts.isEmpty() && !uiState.isFetchingUserPosts && !uiState.fetchingUserProfile) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    EmptyPostsState(category = "")
                }
            } else {
                items(userPosts, key = {it.postId} ) { post ->
                    PostCard(
                        posts = post,
                        onPostClicked = {},
                        currentId = viewModel.currentUserId,
                        onLikesClicked = {
                            viewModel.toggleLike(post.postId)
                        },
                        onCommentsClicked = {},
                        onRepostsClicked = {}
                    )
                }
            }

            if (uiState.isFetchingUserPosts && !uiState.fetchingUserProfile) {
                item(
                    span = StaggeredGridItemSpan.FullLine
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(AppDimens.paddingLarge), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier,
                            color = Color.Blue
                        )
                    }
                }
            }
        }
    }



}

@Composable
fun ProfileStatItem(count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Black
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}