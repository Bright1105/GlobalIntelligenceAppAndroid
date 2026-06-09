package global.app.globalintelligence.ui.screens.posts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
    viewModel: PostViewModel,
    onBackClicked: () -> Unit,
    onPostClicked: (String, String) -> Unit,
    onProfileClicked: (String) -> Unit,
    onEditProfileClicked: () -> Unit
) {
    val userPostState = viewModel.userPostState.value
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedPostId by rememberSaveable { mutableStateOf("") }
    var selectedPostImage by rememberSaveable { mutableStateOf("") }
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val commentState = viewModel.commentState.value
    val lazyListState = rememberLazyListState()

    val lazyStaggeredGridState = rememberLazyStaggeredGridState()
    val shouldLoadMoreUserPost = remember {
        derivedStateOf {
            val totalItems = lazyStaggeredGridState.layoutInfo.totalItemsCount
            val lastVisibleItem = lazyStaggeredGridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItem >= totalItems - 2 && totalItems > 0
        }
    }

    LaunchedEffect(shouldLoadMoreUserPost.value) {
        if (shouldLoadMoreUserPost.value && !userPostState.isLoading && !userPostState.endReached) {
            viewModel.loadNextUserPosts()
        }
    }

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
            state = lazyStaggeredGridState,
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
                            ProfileStatItem(userPostState.items.size, stringResource(R.string.posts), onClick = {})
                            ProfileStatItem(uiState.userStats.followersCount, stringResource(R.string.followers), onClick = {})
                            ProfileStatItem(uiState.userStats.followingCount, stringResource(R.string.followering), onClick = {})
                        }
                        Spacer(Modifier.width(AppDimens.paddingMedium))
                        if (uiState.isOwnProfile) {
                            Button(
                                onClick = onEditProfileClicked,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                            ) {
                                Text(
                                    text = stringResource(R.string.editPro),
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { viewModel.toggleFollow() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (uiState.isFollowing) Color.LightGray else Color.Blue
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (uiState.isFollowing) stringResource(R.string.following) else stringResource(R.string.follow),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (uiState.isFollowing) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }

                                AnimatedVisibility(
                                    uiState.isMutualFollow,
                                    modifier = Modifier.weight(if (uiState.isMutualFollow) 1f else 0.0001f),
                                    enter = slideInHorizontally(initialOffsetX = {it}) + fadeIn(),
                                    exit = slideOutHorizontally(targetOffsetX = {it}) + fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.Start)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Blue)
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.chat),
                                                null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.message),
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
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
                        text = "${stringResource(R.string.posts)}  (${userPostState.items.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = AppDimens.paddingMedium, vertical = AppDimens.paddingSmall)
                    )
                }
            }


            if (userPostState.items.isEmpty() && !userPostState.isInitialLoading && !uiState.fetchingUserProfile) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    EmptyPostsState(category = "")
                }
            } else {
                items(userPostState.items, key = {it.postId} ) { post ->
                    PostCard(
                        posts = post,
                        onPostClicked = {
                            viewModel.setPostIdAndImage(post.postId, post.userId)
                            onPostClicked(post.postId, post.userId)
                        },
                        currentId = viewModel.currentUserId,
                        onLikesClicked = {
                            viewModel.toggleLike(post.postId)
                        },
                        onCommentsClicked = {
                            selectedPostId = post.postId
                            selectedPostImage = post.userId
                            viewModel.fetchUserPost(post.postId, post.userId)
                            showBottomSheet = true
                        },
                        onRepostsClicked = {}
                    )
                }

                if (userPostState.isLoading) {
                    item {
                        CircularProgressIndicator(color = Color.Blue, modifier = Modifier.size(30.dp).padding(16.dp))
                    }
                }
            }

            if (userPostState.isInitialLoading && !uiState.fetchingUserProfile) {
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
            }
        }

        if (showBottomSheet) {
            PostCommentSheet(
                state = sheetState,
                onDismiss = { showBottomSheet = false },
                postId = selectedPostId,
                comments = commentState.items,
                currentUserPic = uiState.currentUserProfilePic ?: "",
                userComment = uiState.commentText,
                userCommentChanged = { viewModel.onCommentTextChanged(it) },
                onSendClicked = { viewModel.sendComment(selectedPostId) },
                isLoading = uiState.isCommenting,
                onImageClick = { onProfileClicked(selectedPostImage) },
                onLikeClicked = { viewModel.toggleCommentLike(it)},
                currentUserId = viewModel.currentUserId,
                onSendReplyClick = { commentId, username ->
                    viewModel.sendReply(
                        postId = selectedPostId,
                        parentCommentId = commentId,
                        username = username
                    )
                },
                onReplyClicked = { commentId, username ->
                    viewModel.onReplyClicked(commentId = commentId, userName = username)
                },
                replyingToCommentId = uiState.replyingToCommentId ?: "",
                userReply = uiState.userReply,
                userReplyChanged = { viewModel.onUserReplyChanged(it) },
                onCancelReply = { viewModel.onCancelReply() },
                lazyListState = lazyListState,
                paginatorLoading = commentState.isLoading,
                fetching = commentState.isInitialLoading
            )
        }
    }

}

@Composable
fun ProfileStatItem(count: Int, label: String, onClick: () -> Unit = {}) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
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