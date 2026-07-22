package global.app.globalintelligence.ui.screens.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import global.app.globalintelligence.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.model.Reel
import global.app.globalintelligence.model.UserProfile
import global.app.globalintelligence.pagination.PaginationState
import global.app.globalintelligence.ui.screens.common.GlobalAnimate
import global.app.globalintelligence.ui.screens.common.GlobalAnimateContent
import global.app.globalintelligence.ui.screens.common.GlobalCrossfade
import global.app.globalintelligence.ui.screens.posts.EmptyPostsState
import global.app.globalintelligence.ui.screens.posts.PostCard
import global.app.globalintelligence.ui.screens.posts.PostCommentSheet
import global.app.globalintelligence.ui.screens.posts.ProfileStatItem
import global.app.globalintelligence.ui.theme.AppDimens
import global.app.globalintelligence.ui.theme.gradient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale


enum class ProfileTabs(val title: String) {
    MY_POSTS("My Posts"),
    LIKES("Liked"),
    REELS("Reels")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    isSettings: Boolean,
    onSettingClicked: () -> Unit,
    onLogoutClicked: () -> Unit,
    onPostClicked: (String, String) -> Unit,
    onProfileClicked: (String) -> Unit,
    navigateToFollow: (Boolean) -> Unit,
    navigateToReel: (String) -> Unit = {},
    viewModel: ProfileLoginRegistrationViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    var selectedPostImage by rememberSaveable { mutableStateOf("") }
    var selectedPostId by rememberSaveable { mutableStateOf("") }

  //  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val userUiState by viewModel.userUiState.collectAsStateWithLifecycle()
    val basicInfo = userUiState.info
    val contact = userUiState.contact
    val preference = userUiState.preference

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    var deleteAccount by rememberSaveable { mutableStateOf(false) }

    val selectedImageUri by viewModel.selectedImageUri.collectAsStateWithLifecycle()

    val selectedImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.onImageSelected(uri)
    }
    val pagerState = rememberPagerState(pageCount = { ProfileTabs.entries.size })
    val scrollState = rememberScrollState()

    LaunchedEffect(pagerState.currentPage) {
        when (pagerState.currentPage) {
            0 -> { viewModel.loadNextUserPosts() }
            1 -> { viewModel.loadNextUserLikedPost() }
            2 -> { viewModel.loadNextUserReels() }
        }
    }


    val userPostState = viewModel.userPostState.value
    val reelState = viewModel.userReelState.value


    val commentState = viewModel.commentState.value
    val lazyListState = rememberLazyListState()


    val shouldLoadMoreComment = remember {
        derivedStateOf {
            val totalItems = lazyListState.layoutInfo.totalItemsCount
            val lastVisibleItem = lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItem >= totalItems - 2 && totalItems > 0
        }
    }

    LaunchedEffect(shouldLoadMoreComment.value) {
        if (shouldLoadMoreComment.value && !commentState.isLoading && !commentState.endReached) {
            viewModel.loadNextComment()
        }
    }


    val dateJoined = formatTimestamp(basicInfo.dateJoined)


    LaunchedEffect(uiState.updatePasswordErrorMessage) {
        uiState.updatePasswordErrorMessage?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
        }
    }

    var isRefreshing by remember { mutableStateOf(false) }

    val currentUser = viewModel.currentUserId

    val headerOffsetAnim = remember { Animatable(0f) }


    val headerInfoHeight = 350.dp
    val tabRowHeight = 50.dp
    val totalHeaderHeight = headerInfoHeight + tabRowHeight

    val coroutineScope = rememberCoroutineScope()

    val density = LocalDensity.current
    val collapsibleHeightPx = with(density) { headerInfoHeight.toPx() }

    val headerOffsetHeightPx = remember { derivedStateOf { headerOffsetAnim.value }}

    // 2. COORDINATED SCROLL CONNECTION
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                val newOffset = headerOffsetHeightPx.value + delta
                val previousOffset = headerOffsetHeightPx.value
                // Collapses up to the TabRow, then stops.
                coroutineScope.launch {
                    headerOffsetAnim.snapTo(newOffset.coerceIn(-collapsibleHeightPx, 0f))
                }

                val consumed = headerOffsetHeightPx.value - previousOffset
                return Offset(0f, consumed) // Let the child (grid) consume the rest of the scroll
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (available.y > 1000f) {
                    headerOffsetAnim.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
                } else if (available.y < -1000f) {
                    headerOffsetAnim.animateTo(-collapsibleHeightPx, spring(stiffness = Spring.StiffnessLow))
                } else {
                    val target = if (headerOffsetHeightPx.value < -collapsibleHeightPx / 2f) -collapsibleHeightPx else 0f
                    headerOffsetAnim.animateTo(target, spring(stiffness = Spring.StiffnessLow))
                }

                return Velocity.Zero
            }

        }
    }


    val isProfileBlank = viewModel.isProfileComplete(userProfile = UserProfile(
        info = userUiState.info
    ))



    GlobalAnimate(deleteAccount) {
        GlobalAlert(
            content = {
                Text(
                    text = stringResource(R.string.wantToDeleteAcc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray
                )
            },
            title = stringResource(R.string.deleteAccount),
            onDismissClicked = { deleteAccount = !deleteAccount },
            onConfirmClicked = {
                viewModel.deleteAccount(onDeleteSuccess = onLogoutClicked)
            },
            confirmButtonText = stringResource(R.string.confirm),
            isLoading = false
        )
    }


    GlobalCrossfade(userUiState.isLoading && !isRefreshing) { loading ->
        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.Blue)
            }
        } else {
            GlobalAnimateContent(isSettings) { isSetting ->
                if (isSetting) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
                        ProfileImageAndSetting(
                            image = selectedImageUri?.toString() ?: basicInfo.profileImageUri,
                            onImageClicked = { selectedImageLauncher.launch("image/*") },
                            onLogoutClicked = {
                                viewModel.logOut(onLogoutComplete = { onLogoutClicked() })
                            },
                            onSettingClicked = onSettingClicked,
                            isSettings = true,
                            viewModel = viewModel
                        )
                        Spacer(Modifier.height(40.dp))
                        ProfileBasicInfo(
                            fullName = basicInfo.fullName,
                            onFullNameChanged = { viewModel.onBasicFullNameChanged(it) },
                            userName = basicInfo.username,
                            onUsernameChanged = { viewModel.onUsernameChanged(it) },
                            bio = basicInfo.bio,
                            onBioChanged = { viewModel.onBioChanged(it) },
                            isProfileBlank = isProfileBlank
                        )
                        Spacer(Modifier.height(20.dp))
                        ProfileContactInfo(
                            email = contact.email,
                            onEmailChanged = {},
                            location = contact.location,
                            onLocationChanged = { viewModel.onLocationChanged(it) },
                            website = contact.website,
                            onWebsiteChanged = { viewModel.onWebsiteChanged(it) }
                        )
                        Spacer(Modifier.height(20.dp))
                        ProfileSecurity(
                            currentPassword = uiState.currentPassword,
                            onCurrentPassword = { viewModel.onCurrentPasswordChanged(it) },
                            newPassword = uiState.newPassword,
                            onNewPassword = { viewModel.onNewPasswordChanged(it) },
                            confirmPassword = uiState.confirmNewPassword,
                            onConfirmPassword = { viewModel.onConfirmNewPasswordChanged(it) },
                            onUpdatePassword = {
                                viewModel.updatePassword(onPasswordChanged = {
                                    onSettingClicked()
                                })
                            },
                            isError = uiState.updatePasswordErrorMessage != null,
                            isLoading = uiState.isPasswordChanging
                        )
                        Spacer(Modifier.height(20.dp))
                        ProfilePrivacy(
                            privateAccount = preference.isPrivateAccount,
                            onPrivateAccountChanged = {
                                viewModel.onPrivateAccountChanged(it) },
                            showActivity = preference.showActivityStatus,
                            onShowActivityChanged = { viewModel.onShowActivityChanged(it) },
                            pushNotication = preference.allowNotification,
                            onPushNotificationChanged = { viewModel.onPushNotificationChanged(it) }
                        )
                        Spacer(Modifier.height(20.dp))
                        ProfileDangerZone(onDeleteAccount = { deleteAccount = !deleteAccount })
                        Spacer(Modifier.height(20.dp))
                    }
                } else {

                    PullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = {
                            isRefreshing = true
                            viewModel.getUserProfile(forceRefresh = true)
                            isRefreshing = false
                        },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize()
                                .background(Color.White)
                                .nestedScroll(nestedScrollConnection)
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize(),
                                beyondViewportPageCount = 1
                            ) { pageIndex ->

                                val topPadding = PaddingValues(top = totalHeaderHeight + 180.dp)
                                when (pageIndex) {

                                    0 -> {
                                        PostsTabContent(
                                            postState = userPostState,
                                            onLoadNextPost = { viewModel.loadNextUserPosts() },
                                            onPostClicked = { postId, userId ->
                                                onPostClicked(postId, userId)
                                            },
                                            onProfileClicked = {},
                                            currentId = currentUser,
                                            onLikesClicked = {
                                                viewModel.toggleLike(it)
                                            },
                                            onCommentsClicked = { postId, userId ->
                                                selectedPostId = postId
                                                viewModel.setPostId(postId)
                                                selectedPostImage = userId
                                                showBottomSheet = true
                                            },
                                            onRepostsClick = {},
                                            padding = topPadding
                                        )

                                    }

                                    1 -> {

                                        LikedTabContent(
                                            onPostClicked = { postId, userId ->
                                                onPostClicked(postId, userId)
                                            },
                                            onProfileClicked = { onProfileClicked(it) },
                                            currentId = currentUser,
                                            onLikesClicked = {
                                                viewModel.toggleLike(it)
                                            },
                                            onCommentsClicked = { postId, userId ->
                                                selectedPostId = postId
                                                viewModel.setPostId(postId)
                                                selectedPostImage = userId
                                                showBottomSheet = true
                                            },
                                            onRepostsClick = {},
                                            viewModel = viewModel,
                                            padding = topPadding
                                        )
                                    }

                                    2 -> ReelsTabContent(
                                        reelState = reelState,
                                        onLoadNextReel = { viewModel.loadNextUserReels() },
                                        onReelClick = navigateToReel,
                                        padding = topPadding
                                    )
                                }
                            }

                            Column(modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .offset { IntOffset(0, headerOffsetHeightPx.value.toInt())}
                                .background(Color.White)
                            ) {
                                ProfileImageAndSetting(
                                    image = selectedImageUri?.toString() ?: basicInfo.profileImageUri,
                                    onImageClicked = { selectedImageLauncher.launch("image/*") },
                                    onLogoutClicked = {
                                        viewModel.logOut(onLogoutComplete = { onLogoutClicked() })
                                    },
                                    onSettingClicked = onSettingClicked,
                                    isSettings = isSettings,
                                    viewModel = viewModel
                                )
                                ProfileNameAndInfo(
                                    userName = basicInfo.fullName,
                                    username = basicInfo.username,
                                    userBio = basicInfo.bio,
                                    dateJoined = dateJoined,
                                    userLocation = contact.location,
                                    userWebsite = contact.website,
                                    numberPost = userPostState.items.size,
                                    numberOfFollowers = userUiState.stats.followersCount,
                                    numberOfFollowing = userUiState.stats.followingCount,
                                    numberOfReels = uiState.totalReelCount,
                                    navigateToFollow = navigateToFollow
                                )
                                Spacer(Modifier.height(AppDimens.paddingMedium))
                                HorizontalDivider(
                                    color = Color.Black.copy(0.1f),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(Modifier.height(AppDimens.paddingSmall))
                                SecondaryTabRow(
                                    selectedTabIndex = pagerState.currentPage,
                                    containerColor = Color.White,
                                    indicator = {
                                        TabRowDefaults.SecondaryIndicator(
                                            modifier = Modifier.tabIndicatorOffset(
                                                selectedTabIndex = pagerState.currentPage
                                            ),
                                            color = Color.Blue
                                        )
                                    },
                                    modifier = Modifier.height(tabRowHeight)
                                ) {
                                    ProfileTabs.entries.forEachIndexed { index, tabs ->
                                        Tab(
                                            selected = pagerState.currentPage == index,
                                            onClick = {
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(
                                                        index
                                                    )
                                                }
                                            },
                                            text = {
                                                Text(
                                                    text = tabs.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = if (pagerState.currentPage == index) FontWeight.ExtraBold else FontWeight.Medium,
                                                    color = if (pagerState.currentPage == index) Color.Blue else Color.Gray
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                    }


                }
            }

        }
    }


    GlobalAnimate(showBottomSheet) {
        PostCommentSheet(
            state = sheetState,
            onDismiss = { showBottomSheet = false },
            postId = selectedPostId,
            comments = commentState.items,
            currentUserPic = userUiState.info.profileImageUri ?: "",
            userComment = uiState.commentText,
            userCommentChanged = { viewModel.onCommentTextChanged(it) },
            onSendClicked = { viewModel.sendComment(selectedPostId) },
            isLoading = uiState.isCommenting,
            onImageClick = { onProfileClicked(selectedPostImage) },
            onLikeClicked = { viewModel.toggleCommentLike(it) },
            currentUserId = viewModel.currentUserId,
            onSendReplyClick = { commentId, username ->
                viewModel.sendReply(
                    postId = selectedPostId,
                    parentCommentId = commentId,
                    username = username
                )
            },
            replyingToCommentId = uiState.replyingToCommentId ?: "",
            onReplyClicked = { commentId, username ->
                viewModel.onReplyClicked(commentId = commentId, userName = username)
            },
            userReply = uiState.userReply,
            userReplyChanged = { viewModel.onUserReplyChanged(it) },
            onCancelReply = { viewModel.onCancelReply() },
            lazyListState = lazyListState,
            paginatorLoading = commentState.isLoading,
            fetching = commentState.isInitialLoading
        )
    }

}




@Composable
fun ReelsTabContent(
    reelState: PaginationState<Reel>,
    onLoadNextReel: () -> Unit,
    onReelClick: (String) -> Unit,
    padding: PaddingValues
) {
    val gridState = rememberLazyGridState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= gridState.layoutInfo.totalItemsCount - 2
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !reelState.isLoading && !reelState.endReached) {
            onLoadNextReel()
        }
    }

    if (reelState.items.isEmpty() && !reelState.isInitialLoading) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            EmptyPostsState(category = "Reels")
        }

    } else {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
            contentPadding = padding
        ) {
            items(reelState.items, key = { it.reelId }) { reel ->
                ReelGridItem(
                    reel = reel,
                    onClick = { onReelClick(reel.reelId) }
                )
            }

            if (reelState.isLoading) {
                item(span = { GridItemSpan(3) }) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .wrapContentWidth(Alignment.CenterHorizontally),
                        color = Color.Blue
                    )
                }
            }
        }
    }
}

@Composable
private fun LikedTabContent(
    viewModel: ProfileLoginRegistrationViewModel,
    onProfileClicked: (String) -> Unit,
    onPostClicked: (String, String) -> Unit,
    currentId: String,
    onLikesClicked: (String) -> Unit,
    onCommentsClicked: (String, String) -> Unit,
    onRepostsClick: () -> Unit,
    padding: PaddingValues
) {

    val postState = viewModel.userLikedPostState.value
    val gridState = rememberLazyGridState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= gridState.layoutInfo.totalItemsCount - 2
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !postState.isLoading && !postState.endReached) {
            viewModel.loadNextUserLikedPost()
        }
    }

    if (postState.items.isEmpty() && !postState.isInitialLoading) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            EmptyPostsState(category = "Liked Post")
        }
    } else {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Adaptive(250.dp),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
            contentPadding = padding
        ) {
            items(postState.items, key = { it.postId }) { post ->
                PostCard(
                    posts = post,
                    onProfileClicked = { onProfileClicked(post.userId) },
                    onPostClicked = { onPostClicked(post.postId, post.userId) },
                    currentId = currentId,
                    onLikesClicked = { onLikesClicked(post.postId) },
                    onCommentsClicked = { onCommentsClicked(post.postId, post.userId) },
                    onRepostsClicked = onRepostsClick,

                )
            }

            if (postState.isLoading) {
                item(span = { GridItemSpan(3) }) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .wrapContentWidth(Alignment.CenterHorizontally),
                        color = Color.Blue
                    )
                }
            }
        }
    }
}

@Composable
fun PostsTabContent(
    postState: PaginationState<Post>,
    onLoadNextPost: () -> Unit,
    onProfileClicked: (String) -> Unit = {},
    onPostClicked: (String, String) -> Unit,
    currentId: String,
    onLikesClicked: (String) -> Unit,
    onCommentsClicked: (String, String) -> Unit,
    onRepostsClick: () -> Unit,
    padding: PaddingValues
) {
    val gridState = rememberLazyGridState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= gridState.layoutInfo.totalItemsCount - 2
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !postState.isLoading && !postState.endReached) {
            onLoadNextPost()
        }
    }

    if (postState.items.isEmpty() && !postState.isInitialLoading) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            EmptyPostsState(category = "Post")
        }
    } else {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Adaptive(250.dp),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
            contentPadding = padding
        ) {
            items(postState.items, key = { it.postId }) { post ->
                PostCard(
                    posts = post,
                    onProfileClicked = { onProfileClicked(post.userId) },
                    onPostClicked = { onPostClicked(post.postId, post.userId) },
                    currentId = currentId,
                    onLikesClicked = { onLikesClicked(post.postId) },
                    onCommentsClicked = { onCommentsClicked(post.postId, post.userId) },
                    onRepostsClicked = onRepostsClick
                )
            }

            if (postState.isLoading) {
                item(span = { GridItemSpan(3) }) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .wrapContentWidth(Alignment.CenterHorizontally),
                        color = Color.Blue
                    )
                }
            }
        }
    }
}


@Composable
private fun ReelGridItem(
    reel: Reel,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.65f)
            .clip(RoundedCornerShape(4.dp))
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = reel.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier.size(300.dp),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(0.6f))
                    )
                )
                .padding(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)) {
                Icon(
                    painter = painterResource(R.drawable.playfilled),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = formatNumber(reel.likesCount),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalAlert(
    modifier: Modifier = Modifier,
    content: @Composable (() -> Unit),
    title: String,
    onDismissClicked: () -> Unit,
    onConfirmClicked: () -> Unit,
    confirmButtonText: String,
    dismissButtonText: String? = null,
    isLoading: Boolean = false,
    timerDuration: Int = 10
) {
    var secondsLeft by remember { mutableIntStateOf(timerDuration) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    BasicAlertDialog(
        onDismissRequest = onDismissClicked,
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimens.paddingLarge),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppDimens.paddingMedium),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    IconButton(
                        onClick = onDismissClicked
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.back),
                            contentDescription = stringResource(R.string.back),
                            tint = Color.Black,
                            modifier = Modifier
                                .size(AppDimens.iconMedium)
                                .padding(end = 8.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.padding(AppDimens.paddingLarge))
                Box(modifier = Modifier.padding(horizontal = AppDimens.paddingSmall)) {
                    content()
                }
                Spacer(Modifier.padding(AppDimens.paddingLarge))

                Button(
                    onClick = onConfirmClicked,
                    enabled = !isLoading && secondsLeft == 0,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = if (secondsLeft == 0)  Color.Blue else Color.Gray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = AppDimens.paddingMedium)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    }
                    val buttonLabel = if (secondsLeft > 0) {
                        "$confirmButtonText ($secondsLeft)"
                    } else {
                        confirmButtonText
                    }
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }

                dismissButtonText?.let {
                    TextButton(onClick = onDismissClicked) {
                        Text(text = it, color = Color.Gray)
                    }
                }
                Spacer(Modifier.padding(AppDimens.paddingMedium))
            }
        }
    }
}

/**
 * Converts "john doe" to "John Joe"
 */
//fun String.capitalizeWords(): String {
//    return split(" ").joinToString(" ") { word ->
//        word.lowercase().replaceFirstChar {
//            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
//        }
//    }
//}

fun formatTimestamp(timestamp: Long): String {
    if (timestamp == 0L) return "joined recently"

    val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.getDefault())
        .withZone(ZoneId.systemDefault())

    return formatter.format(Instant.ofEpochMilli(timestamp))
}

@Composable
private fun ProfileNameAndInfo(
    userName: String,
    username: String,
    userBio: String,
    dateJoined: String,
    userLocation: String,
    userWebsite: String,
    numberPost: Int,
    numberOfFollowers: Int,
    numberOfFollowing: Int,
    numberOfReels: Int,
    navigateToFollow: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AppDimens.paddingMedium)
    ) {
        Text(
            text = userName,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.Black,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "@$username",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Blue,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = AppDimens.paddingSmall)
        )
        Text(
            text = userBio,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.DarkGray,
            lineHeight = 20.sp,
            modifier = Modifier.padding(vertical = AppDimens.paddingSmall)
        )
        Spacer(Modifier.height(AppDimens.paddingMedium))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingMedium)
        ) {
            ProfileMetaItem(R.drawable.calendar, dateJoined, color = Color.Gray)
            ProfileMetaItem(R.drawable.location, userLocation, color = Color.Gray)
        }
        Spacer(Modifier.height(AppDimens.paddingMedium))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingMedium)
        ) {
            ProfileMetaItem(R.drawable.link, userWebsite, color = Color.Blue)
        }
        Spacer(Modifier.height(AppDimens.paddingMedium))
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingLarge),
            modifier = Modifier.fillMaxWidth()
        ) {
            ProfileStatItem(numberPost, stringResource(R.string.posts), onClick = {})
            ProfileStatItem(numberOfReels, stringResource(R.string.reels), onClick = {})
            ProfileStatItem(numberOfFollowers, stringResource(R.string.followers), onClick = { navigateToFollow(true)} )
            ProfileStatItem(numberOfFollowing, stringResource(R.string.followering), onClick = { navigateToFollow(false) })
        }
        Spacer(Modifier.height(20.dp))
    }
}

/**
 * Helper for keep the Metadata (Icon + Text) clean
 */
@Composable
fun ProfileMetaItem(icon: Int, label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = Color.Gray,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}


/**
 * Helper for the vertical stat items
 */
@Composable
private  fun ProfileStatColumn(count: String, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.Center, modifier = Modifier.clickable { onClick() }) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleMedium,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )
    }
}

/**
 * Simple formatter
 */
private fun formatNumber(number: Int): String {
    return if (number >= 1000) "${String.format(Locale.getDefault(),"%.1f", number / 1000.0)}k" else number.toString()
}

@Composable
private fun ProfileImageAndSetting(
    image: String?,
    onSettingClicked: () -> Unit,
    onImageClicked: () -> Unit,
    onLogoutClicked: () -> Unit,
    isSettings: Boolean,
    viewModel: ProfileLoginRegistrationViewModel
) {
    val userUiState by viewModel.userUiState.collectAsStateWithLifecycle()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)

    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .background(brush = gradient)
        ) {
            if (isSettings) {
                Row(
                    modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onSettingClicked,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.back),
                            contentDescription = stringResource(R.string.back),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.onProfileDetailsSaved(
                                onSuccess = onSettingClicked
                            )
                        },
                        enabled = userUiState.isProfileChanged && !userUiState.isProfileSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Blue,
                            disabledContainerColor = Color.White.copy(0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(4.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        if (userUiState.isProfileSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.save),
                                contentDescription = stringResource(R.string.save),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.save),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = AppDimens.paddingLarge)
                .size(130.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                border = BorderStroke(4.dp, Color.White),
                shadowElevation = 8.dp,
                onClick = if (isSettings) onImageClicked else ({})
            ) {
                AsyncImage(
                    model = image,
                    contentDescription = "Profile photo",
                    placeholder = painterResource(R.drawable.loading),
                    error = painterResource(R.drawable.user),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (isSettings) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(38.dp)
                        .offset(x = (-2).dp, y = (-2).dp),
                    shape = CircleShape,
                    color = Color.Blue,
                    border = BorderStroke(2.dp, Color.White),
                    onClick = onImageClicked
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.camera),
                            contentDescription = stringResource(R.string.changePic),
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }



        if (!isSettings) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileActionButton(
                   icon = R.drawable.setting,
                   tint = Color.Black,
                   backgroundColor = Color.LightGray.copy(0.3f),
                   onClick = onSettingClicked
                )
                ProfileActionButton(
                    icon = R.drawable.logout,
                    tint = Color.Red,
                    backgroundColor = Color(0xFFFFEBEE),
                    onClick = onLogoutClicked
                )
            }
        }

    }
}

@Composable
private fun ProfileActionButton(
    icon: Int,
    tint: Color,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

// settings

@Composable
private fun ProfileSecurity(
    currentPassword: String,
    onCurrentPassword: (String) -> Unit,
    newPassword: String,
    onNewPassword: (String) -> Unit,
    confirmPassword: String,
    onConfirmPassword: (String) -> Unit,
    onUpdatePassword: () -> Unit,
    isError: Boolean,
    isLoading: Boolean
) {
    var isSecurity by remember { mutableStateOf(false) }
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = AppDimens.paddingLarge,
                vertical = AppDimens.paddingLarge
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.security),
                    contentDescription = stringResource(R.string.security),
                    tint = Color.Blue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                Text(
                    text = stringResource(R.string.security),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
            }
            Spacer(Modifier.height(AppDimens.paddingLarge))
            Button(
                onClick = { isSecurity = !isSecurity },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                border = BorderStroke(2.dp, Color.Black),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppDimens.paddingMedium)
                ) {
                    Text(
                        text = stringResource(R.string.changePass),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        painter = painterResource(R.drawable.downarrow),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            AnimatedVisibility(isSecurity) {
                Column(
                    modifier = Modifier.padding(top = AppDimens.paddingLarge)
                ) {
                    GlobalTextField(
                        value = currentPassword,
                        onValueChange = onCurrentPassword,
                        label = stringResource(R.string.currentPass),
                        isError = isError
                    )
                    Spacer(Modifier.height(AppDimens.dp_10))
                    GlobalTextField(
                        value = newPassword,
                        onValueChange = onNewPassword,
                        label = stringResource(R.string.newPass),
                        isError = isError
                    )
                    Spacer(Modifier.height(AppDimens.dp_10))
                    GlobalTextField(
                        value = confirmPassword,
                        onValueChange = onConfirmPassword,
                        label = stringResource(R.string.confirmPassword),
                        isError = isError
                    )
                    Spacer(Modifier.height(AppDimens.dp_10))
                    Button(
                        onClick = onUpdatePassword,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = currentPassword.isNotBlank() && newPassword.isNotBlank() && confirmPassword.isNotBlank() && !isLoading
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(end = 5.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.updatePass),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePrivacy(
    privateAccount: Boolean,
    onPrivateAccountChanged: (Boolean) -> Unit,
    showActivity: Boolean,
    onShowActivityChanged: (Boolean) -> Unit,
    pushNotication: Boolean,
    onPushNotificationChanged: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = AppDimens.paddingLarge,
                vertical = AppDimens.paddingLarge
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.preferences),
                    contentDescription = stringResource(R.string.privacyAndP),
                    tint = Color.Blue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                Text(
                    text = stringResource(R.string.privacyAndP),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
            }
            Spacer(Modifier.height(AppDimens.paddingLarge))

            ProfilePrivacyAndSwitch(
                text = stringResource(R.string.privateAccount),
                text1 = stringResource(R.string.onlyFollowers),
                checked = privateAccount,
                onCheckedChange = onPrivateAccountChanged
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            ProfilePrivacyAndSwitch(
                text = stringResource(R.string.showAct),
                text1 = stringResource(R.string.letOthers),
                checked = showActivity,
                onCheckedChange = onShowActivityChanged
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            ProfilePrivacyAndSwitch(
                text = stringResource(R.string.pushNot),
                text1 = stringResource(R.string.receiveNot),
                checked = pushNotication,
                onCheckedChange = onPushNotificationChanged
            )
        }

    }
}

@Composable
private fun ProfileDangerZone(
    onDeleteAccount: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = AppDimens.paddingLarge,
                vertical = AppDimens.paddingLarge
            )
        ) {
            Text(
                text = stringResource(R.string.dangerZone),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Red,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(AppDimens.paddingLarge))
            Button(
                onClick = onDeleteAccount,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = stringResource(R.string.deleteAccount),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ProfilePrivacyAndSwitch(
    text: String,
    text1: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .padding(end = AppDimens.paddingSmall)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = text1,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Justify,
                maxLines = 2
            )
        }
        GlobalSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun GlobalSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.semantics { contentDescription = "Switch" }
    )
}

@Composable
private fun ProfileBasicInfo(
    fullName: String,
    onFullNameChanged: (String) -> Unit,
    userName: String,
    onUsernameChanged: (String) -> Unit,
    bio: String,
    onBioChanged: (String) -> Unit,
    isProfileBlank: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
       Column(
           modifier = Modifier.padding(horizontal = AppDimens.paddingLarge, vertical = AppDimens.paddingLarge)
       ) {
           if (isProfileBlank) {
               Text(
                   text = stringResource(R.string.completeProfile),
                   style = MaterialTheme.typography.titleSmall,
                   fontWeight = FontWeight.ExtraBold,
                   color = Color.Blue
               )
               Spacer(Modifier.height(AppDimens.paddingMedium))
           }

           Row(
               verticalAlignment = Alignment.CenterVertically,
               modifier = Modifier.fillMaxWidth()
           ) {
               Icon(
                   painter = painterResource(R.drawable.user),
                   contentDescription = stringResource(R.string.basicInfo),
                   tint = Color.Blue,
                   modifier = Modifier.size(20.dp)
               )
               Spacer(Modifier.width(AppDimens.paddingSmall))
               Text(
                   text = stringResource(R.string.basicInfo),
                   style = MaterialTheme.typography.titleMedium,
                   fontWeight = FontWeight.ExtraBold,
                   color = Color.Black
               )
           }
           Spacer(Modifier.height(AppDimens.paddingLarge))

           ProfileTextLabel(text = stringResource(R.string.fullName))
           GlobalTextField(
               value = fullName,
               onValueChange = onFullNameChanged,
               label = fullName
           )
           Spacer(Modifier.height(AppDimens.paddingMedium))
           ProfileTextLabel(stringResource(R.string.userName))
           GlobalTextField(
               value = userName,
               onValueChange = onUsernameChanged,
               label = userName
           )
           Spacer(Modifier.height(AppDimens.paddingMedium))
           ProfileTextLabel(stringResource(R.string.bio))
           GlobalTextField(
               modifier = Modifier.height(120.dp),
               value = bio,
               onValueChange = { if (it.length <= 160) onBioChanged(it) },
               label = bio,
               singleLine = false,
               maxLines = 5
           )
           Text(
               text = "${bio.count()}/160",
               style = MaterialTheme.typography.labelSmall,
               color = if (bio.length >= 150) Color.Red else Color.Gray,
               textAlign = TextAlign.End,
               modifier = Modifier
                   .fillMaxWidth()
                   .padding(top = 4.dp)
           )
       }
    }
}

@Composable
private fun ProfileContactInfo(
    email: String,
    onEmailChanged: (String) -> Unit,
    location: String,
    onLocationChanged: (String) -> Unit,
    website: String,
    onWebsiteChanged: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier.padding(horizontal = AppDimens.paddingLarge)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = AppDimens.paddingLarge, vertical = AppDimens.paddingLarge)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.email),
                    contentDescription = stringResource(R.string.email),
                    tint = Color.Blue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                Text(
                    text = stringResource(R.string.contactInfo),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
            }
            Spacer(Modifier.height(AppDimens.paddingLarge))

            ProfileTextLabel(text = stringResource(R.string.email))
            GlobalTextField(
                value = email,
                onValueChange = onEmailChanged,
                label = email,
                readOnly = true
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.location),
                    contentDescription = stringResource(R.string.location),
                    tint = Color.Black,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                ProfileTextLabel(stringResource(R.string.location))
            }
            GlobalTextField(
                value = location,
                onValueChange = onLocationChanged,
                label = location
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.link),
                    contentDescription = stringResource(R.string.link),
                    tint = Color.Black,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(AppDimens.paddingSmall))
                ProfileTextLabel(stringResource(R.string.website))
            }
            GlobalTextField(
                value = website,
                onValueChange = onWebsiteChanged,
                label = website,
            )
        }
    }
}

@Composable
private fun ProfileTextLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = Color.Black,
        textAlign = TextAlign.Start,
        modifier = modifier
            .fillMaxWidth()
    )
}
