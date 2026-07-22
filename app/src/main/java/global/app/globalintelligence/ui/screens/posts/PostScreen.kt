package global.app.globalintelligence.ui.screens.posts

import android.annotation.SuppressLint
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.R
import global.app.globalintelligence.model.AiSuggestState
import global.app.globalintelligence.model.Comment
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.ui.screens.common.GlobalAnimate
import global.app.globalintelligence.ui.screens.profile.GlobalTextField
import global.app.globalintelligence.ui.screens.stories.StoriesIcon
import global.app.globalintelligence.ui.screens.stories.StoriesTab
import global.app.globalintelligence.ui.theme.AppDimens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.internal.format

enum class PostTab(val title: String, @param:DrawableRes val image: Int) {
    ALL("All", R.drawable.heart),
    JOKE("Joke", R.drawable.lol),
    News("News", R.drawable.news),
    RIDDLES("Riddles", R.drawable.puzzle),
    ENTERTAINMENT("Entertainment", R.drawable.cinema),
    OTHERS("Others", R.drawable.idea)
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostScreen(
    createNewPost: Boolean,
    onCreateNewPostBack: () -> Unit,
    onProfileClicked: (String) -> Unit,
    onPostClicked: (String, String) -> Unit,
    viewModel: PostViewModel
) {

    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    var selectedPostId by rememberSaveable { mutableStateOf("") }
    var selectedPostImage by rememberSaveable { mutableStateOf("") }


    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

   // val posts by viewModel.posts.collectAsStateWithLifecycle()



    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackBarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    var isRefreshing by remember { mutableStateOf(false) }

    val postState = viewModel.postState.value
    val lazyStaggeredGridState = rememberLazyStaggeredGridState()

    val commentState = viewModel.commentState.value
    val lazyListState = rememberLazyListState()

    val shouldLoadMorePost = remember {
        derivedStateOf {
            val totalItems = lazyStaggeredGridState.layoutInfo.totalItemsCount
            val lastVisibleItem = lazyStaggeredGridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItem >= totalItems - 2 && totalItems > 0
        }
    }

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

    LaunchedEffect(shouldLoadMorePost.value) {
        if (shouldLoadMorePost.value && !postState.isLoading && !postState.endReached) {
            viewModel.loadNextPost()
        }
    }

    val filteredPosts = remember(postState.items, selectedTab) {
        when (val tab = PostTab.entries[selectedTab]) {
            PostTab.ALL -> postState.items
            PostTab.OTHERS -> {
                val standardTitles = PostTab.entries
                    .filter { it != PostTab.ALL && it != PostTab.OTHERS }
                    .map { it.title }
                postState.items.filter { it.category !in standardTitles }
            }
            else -> postState.items.filter { it.category == tab.title }
        }
    }


    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            if (createNewPost) {
                CreatePostAppbar(
                    onBackClick = onCreateNewPostBack,
                    onPostClicked = { viewModel.createPost { onCreateNewPostBack() }},
                    viewModel = viewModel
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(AppDimens.paddingMedium)
                ) {
                    CreatePostCard(viewModel)
                }
            } else {

                Column {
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
                        PostTab.entries.forEachIndexed { index, tabs ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = {},
                                text = {
                                    StoriesTab(
                                        text = tabs.title,
                                        selected = selectedTab == index,
                                        onClick = {
                                            selectedTab = index
                                        }
                                    )
                                },
                                modifier = Modifier.padding(AppDimens.paddingSmall)
                            )
                        }
                    }

                    Button(
                        onClick = onCreateNewPostBack,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
                        elevation = ButtonDefaults.buttonElevation(AppDimens.cardElevation),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = AppDimens.paddingMedium, vertical = AppDimens.paddingSmall)
                    ) {
                        Text(
                            text = stringResource(R.string.createNewPost),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    PullToRefreshBox(
                        isRefreshing = postState.isLoading,
                        onRefresh = {
                            viewModel.loadNextPost()
                        },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (filteredPosts.isEmpty()) {
                            EmptyPostsState(category = PostTab.entries[selectedTab].title)
                        } else {
                            LazyVerticalStaggeredGrid (
                                state = lazyStaggeredGridState,
                                columns = StaggeredGridCells.Adaptive(AppDimens.dp_250),
                                horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
                                verticalItemSpacing = AppDimens.paddingSmall,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredPosts, key = { it.postId }) { post ->
                                    PostCard(
                                        posts = post,
                                        onPostClicked = {
                                            viewModel.setPostIdAndImage(post.postId, post.userId)
                                            onPostClicked(post.postId, post.userId)
                                        },
                                        onProfileClicked = { onProfileClicked(post.userId) },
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

                                if (postState.isLoading) {
                                    item(span = StaggeredGridItemSpan.FullLine) {
                                        CircularProgressIndicator(color = Color.Blue, modifier = Modifier.padding(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    if (postState.isInitialLoading && postState.items.isEmpty()) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCommentSheet(
    state: SheetState,
    onDismiss: () -> Unit,
    postId: String,
    comments: List<Comment>,
    currentUserPic: String,
    userComment: String,
    userCommentChanged: (String) -> Unit,
    onSendClicked: (String) -> Unit,
    onSendReplyClick: (String, String) -> Unit,
    isLoading: Boolean,
    onImageClick: () -> Unit,
    onLikeClicked: (String) -> Unit,
    currentUserId: String,
    replyingToCommentId: String,
    onReplyClicked: (String, String) -> Unit,
    userReply: String,
    userReplyChanged: (String) -> Unit,
    onCancelReply: () -> Unit,
    lazyListState: LazyListState,
    paginatorLoading: Boolean,
    fetching: Boolean,
    modifier: Modifier = Modifier
) {
    val milkWhite = Color(0xFFF0F2F5)

    val topLevelComments = remember(comments) { comments.filter { it.parentCommentId.isNullOrEmpty() }}

    val repliesMap = remember(comments) {
        comments.filter { !it.parentCommentId.isNullOrEmpty() }
            .groupBy { it.parentCommentId }
    }

    var isReplying by rememberSaveable { mutableStateOf(false) }
    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = Color.White,
        contentWindowInsets = { WindowInsets.ime }
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(0.9f).padding(horizontal = AppDimens.paddingMedium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = AppDimens.paddingSmall)
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.comments),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${comments.size} ${stringResource(R.string.comments)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                }
                IconButton(
                    onClick = onDismiss
                ) {
                    Icon(
                        painter = painterResource(R.drawable.cancelr),
                        contentDescription = stringResource(R.string.close),
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            HorizontalDivider(color = Color.LightGray.copy(0.3f))

            Box(modifier = Modifier.weight(1f)) {
                if (fetching) {
                    CircularProgressIndicator(
                        color = Color.Blue,
                        modifier = Modifier.align(Alignment.Center).size(30.dp)
                    )
                } else if (comments.isEmpty()) {
                    EmptyPostsState(message = stringResource(R.string.no_comments_yet), "")
                } else {
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        topLevelComments.forEach { parent ->
                            item(key = parent.commentId) {
                                CommentItem(
                                    comment = parent,
                                    onReplyClick = onReplyClicked,
                                    onLikeClick = onLikeClicked,
                                    currentUserId = currentUserId,
                                    showReplyButton = true,
                                    onImageClick = onImageClick,
                                    isReplying = replyingToCommentId == parent.commentId,
                                    userComment = userReply,
                                    userCommentChanged = userReplyChanged,
                                    onSendClicked = onSendReplyClick,
                                    isLoading = isLoading,
                                    onCancelReply = onCancelReply,
                                    replyToUsername = parent.userName
                                )
                            }

                            val replies = repliesMap[parent.commentId] ?: emptyList()
                            items(replies, key = { it.commentId}) { reply ->
                                Box(modifier = Modifier.padding(start = 48.dp)) {
                                    CommentItem(
                                        comment = reply,
                                        onReplyClick = onReplyClicked,
                                        onLikeClick = onLikeClicked,
                                        currentUserId = currentUserId,
                                        showReplyButton = false,
                                        onImageClick = onImageClick,
                                        isReplying = replyingToCommentId == reply.commentId,
                                        userComment = userComment,
                                        userCommentChanged = userCommentChanged,
                                        onSendClicked = onSendReplyClick,
                                        isLoading = isLoading,
                                        onCancelReply = onCancelReply,
                                        replyToUsername = reply.userName,
                                        imageSize = 35.dp,
                                        startDp = 30.dp
                                    )
                                }
                            }
                        }

                        if (paginatorLoading) {
                            item {
                                CircularProgressIndicator(
                                    color = Color.Blue,
                                    modifier = Modifier.fillMaxWidth()
                                        .padding(16.dp)
                                        .wrapContentWidth(Alignment.CenterHorizontally)
                                        .size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            PostComment(
                image = currentUserPic,
                value = userComment,
                onValueChanged = userCommentChanged,
                onSendClicked = { onSendClicked(postId) },
                isLoading = isLoading
            )
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))

        }
    }

}

@Composable
fun CommentItem(
    comment: Comment,
    onReplyClick: (String, String) -> Unit,
    onLikeClick: (String) -> Unit,
    currentUserId: String,
    showReplyButton: Boolean,
    onImageClick: () -> Unit,
    isReplying: Boolean,
    userComment: String,
    userCommentChanged: (String) -> Unit,
    onSendClicked: (String, String) -> Unit,
    isLoading: Boolean,
    onCancelReply: () -> Unit,
    replyToUsername: String,
    imageSize: Dp = 48.dp,
    startDp: Dp = 12.dp
) {
    val liked = comment.likedBy.contains(currentUserId)
    val milkWhite = Color(0xFFF0F2F5)
    Row(
        modifier = Modifier
            .padding(start = startDp, top = 8.dp, end = 12.dp)
            .fillMaxWidth()
    ) {
        AsyncImage(
            model = comment.userProfilePic,
            contentDescription = null,
            placeholder = painterResource(R.drawable.loading),
            error = painterResource(R.drawable.networkerror),
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(imageSize).clip(CircleShape).clickable { onImageClick() }
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Card(
                colors = CardDefaults.cardColors(containerColor = milkWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(Modifier.padding(8.dp)) {
                    Text(comment.userName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = Color.Black)
                    Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = Color.Black)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
                Text(formateTimeStamp(comment.timestamp), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Spacer(Modifier.width(8.dp))

                TextButton(onClick = { onLikeClick(comment.commentId) }) {
                    Text(
                        text = if (comment.likesCount > 0) "Liked (${comment.likesCount})" else "Like",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (liked) Color.Red else Color.Gray
                    )
                }
                Spacer(Modifier.width(8.dp))

                if (showReplyButton) {
                    TextButton(onClick = { onReplyClick(comment.commentId, comment.userName) }) {
                        Text(
                            text = stringResource(R.string.reply),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                    }
                }
            }

            if (isReplying) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).padding(start = 30.dp)
                ) {
                    GlobalTextField(
                        value = userComment,
                        onValueChange = userCommentChanged,
                        label = "Reply to $replyToUsername...",
                        modifier = Modifier.weight(1f).height(80.dp),
                        singleLine = true,
                        shape = MaterialTheme.shapes.extraLarge,
                        keyboardActions = KeyboardActions(
                            onSend = { onSendClicked(comment.commentId, comment.userName) }
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { onSendClicked(comment.commentId, comment.userName) },
                        enabled = userComment.isNotBlank() && !isLoading,
                        modifier = Modifier.background(Color.Blue, CircleShape).size(36.dp)
                    ) {
                        if (isLoading) CircularProgressIndicator(Modifier.size(16.dp), color= Color.White)
                        else Icon(painter = painterResource(R.drawable.sharepost), null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onCancelReply,
                        modifier = Modifier.background(Color.LightGray.copy(alpha = 0.4f), CircleShape).size(36.dp)
                    ) {
                        Icon(painterResource(R.drawable.cancelr), null, tint = Color.Black, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PostCommentAndImage(
    commentPic: String?,
    commentName: String,
    commentContent: String,
    commentTime: String,
    likeCount: Int = 0,
    liked: Boolean = false,
    onLikeClick: () -> Unit = {},
    onReplyClick: () -> Unit = {},
    onImageClick: () -> Unit
) {
    val milkWhite = Color(0xFFF0F2F5)
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)

    ) {
        AsyncImage(
            model = commentPic,
            contentDescription = null,
            placeholder = painterResource(R.drawable.loading),
            error = painterResource(R.drawable.networkerror),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .clickable { onImageClick() }
                .size(40.dp)
                .clip(CircleShape)
                .border(1.dp, Color.LightGray.copy(0.5f), CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = milkWhite),
                shape = RoundedCornerShape(
                    topStart = 4.dp, // Shorter corner near the profile pic
                    topEnd = 16.dp,
                    bottomEnd = 16.dp,
                    bottomStart = 16.dp
                ),
            ) {
                Column(
                    modifier = Modifier
                        .padding(
                            horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = commentName,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                    )
                    Text(
                        text = commentContent,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black.copy(0.8f),
                        lineHeight = 20.sp
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp, start = 4.dp)) {
                Text(commentTime, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Spacer(Modifier.width(16.dp))
                Text(
                    text = if (likeCount > 0) "Liked ($likeCount)" else "Like",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (liked) Color.Red else Color.Gray,
                    modifier = Modifier.clickable { onLikeClick() }
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.reply),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.clickable { onReplyClick() }
                )
            }
        }
    }
}



@Composable
fun EmptyPostsState(message: String? = null ,category: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(AppDimens.paddingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.idea),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = Color.LightGray.copy(alpha = 0.5f)
        )
        Spacer(Modifier.height(AppDimens.paddingMedium))
        Text(
            text = if (message.isNullOrEmpty()) "No posts in $category yet" else message,
            style = MaterialTheme.typography.titleMedium,
            color = Color.Gray
        )
        Text(
            text = "Be the first to share something interesting!",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.LightGray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PostCard(
    posts: Post,
    onProfileClicked: () -> Unit = {},
    onPostClicked: () -> Unit,
    currentId: String = "",
    onLikesClicked: () -> Unit,
    onCommentsClicked: () -> Unit,
    onRepostsClicked: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.paddingMedium, vertical = AppDimens.paddingSmall)
    ) {
        Column(
            modifier = Modifier.padding(AppDimens.paddingMedium)
        ) {
            PostPicAndUser(
                image = posts.userProfilePic ?: "",
                name = posts.userFullName,
                userName = posts.userName,
                onClicked = onProfileClicked
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            PostBodyAndStats(
                body = posts.content,
                image = posts.imageUrl,
                other = posts.category,
                onPostClicked = onPostClicked,
                numOfLikes = posts.likesCount,
                numOfComments = posts.commentsCount,
                numOfReposts = posts.reshareCount,
                onLikesClicked = onLikesClicked,
                onCommentsClicked = onCommentsClicked,
                onRepostsClicked = onRepostsClicked,
                time = formateTimeStamp(posts.timestamp),
                liked = posts.likedBy.contains(currentId)
            )
        }
    }
}

fun formateTimeStamp(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        days > 0 -> "$days days ago"
        hours > 0 -> "$hours hours ago"
        minutes > 0 -> "$minutes minutes ago"
        else -> "Just now"
    }
}

@Composable
private fun PostBodyAndStats(
    body: String,
    image: String?,
    other: String,
    onPostClicked: () -> Unit,
    numOfLikes: Int,
    numOfComments: Int,
    numOfReposts: Int,
    onLikesClicked: () -> Unit,
    onCommentsClicked: () -> Unit,
    onRepostsClicked: () -> Unit,
    time: String,
    liked: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onPostClicked)
        ) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Black,
                maxLines = 4,
                textAlign = TextAlign.Justify,
                overflow = TextOverflow.Ellipsis
            )
            if (image != null) {
                Spacer(Modifier.padding(AppDimens.paddingSmall))
                AsyncImage(
                    model = image,
                    contentDescription = stringResource(R.string.userPostImage),
                    placeholder = painterResource(R.drawable.loading_img),
                    error = painterResource(R.drawable.ic_connection_error),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
            }
            Spacer(Modifier.padding(AppDimens.paddingSmall))
            Surface(
                color = Color.Blue.copy(alpha = 0.2f),
                shape = MaterialTheme.shapes.extraSmall
            ) {
                Text(
                    text = other,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Blue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.padding(AppDimens.paddingSmall))
        HorizontalDivider(
            color = Color.Black.copy(0.1f),
            thickness = 0.5.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(vertical = AppDimens.paddingSmall)
        ) {
            StoriesIcon(
                icon = if (liked) R.drawable.heartr else R.drawable.heart,
                description = R.string.favourite,
                numOf = if (numOfLikes > 0) numOfLikes.toString() else "",
                onClick = onLikesClicked,
                color = if (liked) Color.Red else Color.Black
            )
            StoriesIcon(
                icon = R.drawable.comment,
                description = R.string.comment,
                numOf = if (numOfComments > 0) numOfComments.toString() else "",
                onClick = onCommentsClicked
            )
            StoriesIcon(
                icon = R.drawable.arrows,
                description = R.string.repost,
                numOf = if (numOfReposts > 0) numOfReposts.toString() else "",
                onClick = onRepostsClicked
            )
        }
        Text(
            text = time,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
        Spacer(Modifier.padding(AppDimens.paddingSmall))
    }
}

@Composable
private fun PostPicAndUser(
    image: String,
    name: String,
    userName: String,
    onClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClicked)
            .padding(AppDimens.paddingSmall)
    ) {
        AsyncImage(
            model = image,
            contentDescription = name,
            placeholder = painterResource(R.drawable.handshake),
            error = painterResource(R.drawable.handshake),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
        )
        Spacer(Modifier.width(AppDimens.paddingMedium))
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (userName.startsWith("@")) userName else "@$userName",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
        }
    }
}

/**
 * Create Post
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatePostAppbar(
    onBackClick: () -> Unit,
    onPostClicked: () -> Unit,
    viewModel: PostViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CenterAlignedTopAppBar(
        modifier = Modifier.fillMaxWidth(),
        windowInsets = WindowInsets(0, 0, 0, 0),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
        title = {
            Text(
                text = stringResource(R.string.createPost),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBackClick
            ) {
                Icon(
                    painter = painterResource(R.drawable.back),
                    contentDescription = stringResource(R.string.back),
                    tint = Color.Black,
                    modifier = Modifier.size(AppDimens.iconMedium)
                )
            }
        },
        actions = {
            Button(
                onClick = onPostClicked,
                enabled = !uiState.isLoading && uiState.post.content.isNotBlank(),
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = AppDimens.paddingMedium),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
                modifier = Modifier.padding(end = AppDimens.paddingSmall)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.sharepost),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(
                    text = stringResource(R.string.post),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatePostCard(
    viewModel: PostViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedImageUri by viewModel.selectedImageUri.collectAsStateWithLifecycle()

    val createPostTabs  = remember {
        PostTab.entries.filter { it != PostTab.ALL }
    }

    var selectedCategory by rememberSaveable { mutableStateOf(PostTab.JOKE) }
    val carouselState = rememberCarouselState { createPostTabs.size }


    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.onImageSelected(uri)
    }

    var expanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(selectedCategory == PostTab.OTHERS) {
        viewModel.getCategories()
    }


    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier
            .fillMaxWidth().padding(horizontal = AppDimens.paddingMedium)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = AppDimens.paddingMedium)
        ) {
            Text(
                text = stringResource(R.string.selectCategory),
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = AppDimens.paddingMedium)
            )
            Spacer(Modifier.height(AppDimens.paddingSmall))

            HorizontalMultiBrowseCarousel(
                state = carouselState,
                preferredItemWidth = 110.dp,
                itemSpacing = AppDimens.paddingSmall,
                contentPadding = PaddingValues(horizontal = AppDimens.paddingMedium),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) { index ->
                val tab = createPostTabs[index]
                val isSelected = selectedCategory == tab

                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) Color.Blue else Color.LightGray.copy(alpha = 0.2f),
                    label = "color"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else Color.Black,
                    label = "textColor"
                )

                Surface(
                    onClick = {
                        selectedCategory = tab
                        if (tab != PostTab.OTHERS) viewModel.onCategoryChanged(tab.title)
                        else viewModel.onCategoryChanged(uiState.newCategoryLabel)
                    },
                    shape = MaterialTheme.shapes.medium,
                    color = containerColor,
                    modifier = Modifier.fillMaxSize().maskClip(MaterialTheme.shapes.medium)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(AppDimens.paddingSmall)
                    ) {
                        Image(
                            painter = painterResource(tab.image),
                            contentDescription = tab.title,
                            modifier = Modifier.size(36.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            AnimatedVisibility(selectedCategory == PostTab.OTHERS) {
                Column {
                    Spacer(Modifier.height(AppDimens.paddingSmall))
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = AppDimens.paddingMedium)) {
                        GlobalTextField(
                            value = uiState.newCategoryLabel,
                            onValueChange = { viewModel.onNewCategoryLabel(it) },
                            label = stringResource(R.string.newCategory),
                            singleLine = true,
                            trailingIcon = {
                                if (uiState.availableNewCategories.isNotEmpty()) {
                                    IconButton(
                                        onClick = { expanded = true },
                                        modifier = Modifier.size(AppDimens.iconSmall)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.downarrow),
                                            contentDescription = stringResource(R.string.listOfCategory),
                                            tint = Color.Black,
                                            modifier = Modifier.size(AppDimens.iconSmall)
                                        )
                                    }
                                } else {
                                    CircularProgressIndicator(
                                        color = Color.Blue,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            },
                            maxLines = 1,
                            modifier = Modifier
                                .fillMaxWidth()

                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            scrollState = scrollState,
                            modifier = Modifier.fillMaxWidth(0.5f)
                        ) {
                            uiState.availableNewCategories.forEach { item ->
                                DropdownMenuItem(
                                    text = {
                                        if (uiState.newCategoriesLoading) {
                                            Column(
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                CircularProgressIndicator(
                                                    color = Color.Blue,
                                                    modifier = Modifier.fillMaxWidth().size(30.dp)
                                                )
                                            }
                                        } else {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = item.newCategory,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.Black
                                                )
                                                Spacer(Modifier.width(AppDimens.paddingSmall))
                                                Text(
                                                    text = "Created by: ${item.author}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.Blue
                                                )
                                            }

                                        }
                                    },
                                    onClick = {
                                        viewModel.onNewCategoryLabel(item.newCategory)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }


                    Button(
                        onClick = { viewModel.onSaveCategoryClicked() },
                        enabled = uiState.newCategoryLabel.isNotBlank() && !uiState.newCategoriesLoading && !uiState.availableNewCategories.any {
                            it.newCategory.equals(uiState.newCategoryLabel.trim(), ignoreCase = true)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
                        modifier = Modifier.fillMaxWidth().padding(AppDimens.paddingMedium)
                    ) {
                        if (uiState.savingNewCategory) {
                            CircularProgressIndicator(
                                color = Color.Blue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = if (!uiState.availableNewCategories.any {
                                    it.newCategory.equals(uiState.newCategoryLabel.trim(), ignoreCase = true)
                                }) stringResource(R.string.alreadyInList) else stringResource(R.string.save),
                            color = Color.White
                        )
                    }
                }
            }
            Spacer(Modifier.height(AppDimens.paddingLarge))
            AiSuggestion(viewModel = viewModel)
            CreateField(
                postText = uiState.post.content,
                onPostTextChanged = { viewModel.onContentChanged(it) },
                onImagePicker = {
                    imagePickerLauncher.launch("image/*")
                },
                onRemoveImage = { viewModel.onImageSelected(null) },
                selectedImageUri = selectedImageUri
            )
        }
    }
}


@Composable
private fun AiSuggestion(
    viewModel: PostViewModel,
) {
    val aiSuggestions by viewModel.aiState.collectAsStateWithLifecycle()

    val purpleTheme = Color(0xFF8E24AA)
    val lightPurple = Color(0xFFF3E5F5)

    val lengths = listOf(50, 100, 150, 200, 250, 300, 400, 500)

    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = AppDimens.paddingMedium, horizontal = AppDimens.paddingMedium)
            .clip(RoundedCornerShape(16.dp))
            .background(lightPurple)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .clickable { viewModel.onIsOpen(
                    !aiSuggestions.isOpen
                )}
                .padding(AppDimens.paddingMedium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.idea),
                    contentDescription = null,
                    tint = purpleTheme,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.aiSu),
                    style = MaterialTheme.typography.titleMedium,
                    color = purpleTheme,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                painter = painterResource(if (aiSuggestions.isOpen) R.drawable.back else R.drawable.downarrow),
                contentDescription = null,
                tint = purpleTheme,
                modifier = Modifier.size(16.dp)
            )
        }

        GlobalAnimate(visible = aiSuggestions.isOpen) {
            Column(
                modifier = Modifier.padding(AppDimens.paddingMedium )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.aiSus),
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = {
                            Toast.makeText(context, "coming soon", Toast.LENGTH_LONG).show()
                            //viewModel.generateSuggestions(aiSuggestions.query)
                        },
                        enabled = !aiSuggestions.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = purpleTheme),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(painterResource(R.drawable.arrows), null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.generate),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.targetL),
                    style = MaterialTheme.typography.labelMedium,
                    color = purpleTheme
                )
                LazyRow (
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(lengths) { length ->
                        val isSelected = aiSuggestions.targetLength == length
                        Surface(
                            onClick =  { viewModel.onLengthChanged(length)},
                            shape = CircleShape,
                            color = if (isSelected) purpleTheme else Color.White,
                            border = BorderStroke(1.dp, if (isSelected) purpleTheme else Color.LightGray),
                            modifier = Modifier.size(width = 50.dp, height = 30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = length.toString(),
                                    color = if (isSelected) Color.White else Color.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                TextField(
                    value = aiSuggestions.query,
                    onValueChange = { viewModel.onQueryChanged(it) },
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = purpleTheme
                    ),
                    modifier = Modifier.fillMaxWidth().padding(10.dp)
                )

                if (aiSuggestions.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = purpleTheme
                    )
                } else {
                    aiSuggestions.suggestions.forEach { suggestion ->
                        SuggestionItem(
                            text = suggestion,
                            onUse = { viewModel.onContentChanged(it) },
                            purpleTheme = purpleTheme
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }

            }
        }
    }
}

@Composable
private fun SuggestionItem(
    text: String,
    onUse: (String) -> Unit,
    purpleTheme: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(AppDimens.paddingMedium)) {
            Text(text, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${text.length} chars ~approx",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
                Button(
                    onClick = { onUse(text) },
                    colors = ButtonDefaults.buttonColors(containerColor = purpleTheme),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text(
                        text = stringResource(R.string.useThis),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateField(
    postText: String,
    onPostTextChanged: (String) -> Unit,
    selectedImageUri: Uri?,
    onImagePicker: () -> Unit,
    onRemoveImage: () -> Unit
) {
    val maxChar = 500

    val shape = MaterialTheme.shapes.medium
    val dashedStroke = Stroke(
        width = 4f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.paddingMedium)
    ) {
        Text(
            text = stringResource(R.string.whatIsOnM),
            style = MaterialTheme.typography.labelLarge,
            color = Color.Gray
        )
        Spacer(Modifier.height(AppDimens.paddingSmall))
        GlobalTextField(
            value = postText,
            onValueChange = {
                if (it.length <= maxChar) onPostTextChanged(it)
            },
            label = stringResource(R.string.shareSomething),
            singleLine = false,
            maxLines = 500,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(AppDimens.dp_300)
        )
        Text(
            text = "${postText.length}/$maxChar",
            style = MaterialTheme.typography.labelSmall,
            color = if (postText.length >= maxChar) Color.Red else Color.LightGray,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )
        Spacer(Modifier.height(AppDimens.paddingMedium))
        Text(
            text = stringResource(R.string.addImage),
            style = MaterialTheme.typography.labelLarge,
            color = Color.Gray
        )
        Spacer(Modifier.height(AppDimens.paddingSmall))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (selectedImageUri == null) 200.dp else 400.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(Color.LightGray.copy(alpha = 0.1f))
                .drawWithContent {
                    drawContent()
                    if (selectedImageUri == null) {
                        val outline = shape.createOutline(size, layoutDirection, this)
                        drawOutline(
                            outline = outline,
                            color = Color.LightGray,
                            style = dashedStroke
                        )
                    }
                }
                .clickable {
                    onImagePicker()
                },
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUri == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(R.drawable.image),
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(AppDimens.iconLarge)
                    )
                    Spacer(Modifier.height(AppDimens.paddingSmall))
                    Text(
                        text = stringResource(R.string.tabToAddImage),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()

                    )

                    IconButton(
                        onClick = onRemoveImage,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(AppDimens.paddingSmall)
                            .background(Color.Red, CircleShape)
                            .size(30.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.cancelr),
                            contentDescription = stringResource(R.string.remove),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(AppDimens.paddingLarge))
    }
}

