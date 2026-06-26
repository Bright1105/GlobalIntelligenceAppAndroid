package global.app.globalintelligence.ui.screens.reels

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Interpolatable.Companion.lerp
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import global.app.globalintelligence.R
import global.app.globalintelligence.model.Reel
import global.app.globalintelligence.ui.screens.posts.PostCommentSheet
import global.app.globalintelligence.ui.theme.AppDimens
import global.app.globalintelligence.ui.theme.gradient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.absoluteValue


@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsScreen(
    viewModel: ReelsViewModel,
    createReel: Boolean,
    onImageClicked: (String) -> Unit = {},
    onUploadSuccess: () -> Unit = {},
    onCreateReel: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val state = viewModel.reelState.value
    val pagerState = rememberPagerState(pageCount = { state.items.size })

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage >= state.items.size - 2) {
            viewModel.loadNextReels()
        }
    }

    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    val isRefreshing = remember { mutableStateOf(false) }

    val pullToRefreshState = rememberPullToRefreshState()

    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    var selectedReelId by rememberSaveable { mutableStateOf("") }
    var selectedReelImageUri by rememberSaveable { mutableStateOf("") }
    var selectedReelUserId by rememberSaveable { mutableStateOf("")}
    val sheetState = rememberModalBottomSheetState()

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
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.value.error) {
        uiState.value.error?.let {
            snackBarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    val context = LocalContext.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { padding ->
        AnimatedContent(targetState = createReel, label = "reels") { isCreating ->
            if (!isCreating) {
                Box(modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .pullToRefresh(
                        state = pullToRefreshState,
                        isRefreshing = state.isLoading && !state.isInitialLoading,
                        onRefresh = { viewModel.refreshReels() },
                        enabled = pagerState.currentPage == 0
                    )) {


                    if (state.isInitialLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        VerticalPager(
                            state = pagerState,
                            key = { state.items[it].reelId },
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black),
                            beyondViewportPageCount = 1, // Pre-loads next thumbnail but not next video
                            pageSize = PageSize.Fill,
                            pageSpacing = 0.dp,
                            userScrollEnabled = true
                        ) { page ->
                            val reel = state.items[page]

                            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            val scale = lerp(0.9f, 1f, 1f - pageOffset.absoluteValue.coerceIn(0f, 1f))
                            val alpha = lerp(0.5f, 1f, 1f - pageOffset.absoluteValue.coerceIn(0f, 1f))
                            Box(modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    this.scaleX = scale as Float
                                    this.scaleY = scale
                                    this.alpha = alpha as Float
                                }
                            ) {
                                ReelPlayer(
                                    viewModel = viewModel,
                                    reel = reel,
                                    isActive = pagerState.currentPage == page,
                                    onPlay = { viewModel.togglePlayPause() }
                                )

                                ReelOverlay(
                                    reel = reel,
                                    onLike = { viewModel.onLikeClick(it) },
                                    onComment = {
                                        selectedReelId = reel.reelId
                                        selectedReelUserId = reel.userId
                                        selectedReelImageUri = reel.userProfilePic ?: ""
                                        viewModel.setCommentId(reelId = reel.reelId)
                                        showBottomSheet = true
                                    },
                                    onReshare = {
                                        //set up the assetlinks.json file
                                        val shareLink = "https://globalintelligence.app/reels/${reel.reelId}"
                                        val shareText = "Check out this reel from ${reel.userName} on Global Intelligence: $shareLink"

                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share Reel"))
                                    },
                                    onImageClicked = { onImageClicked(reel.userId) },
                                    onFollow = { viewModel.onFollowClick(it) },
                                    currentUserId = viewModel.currentUserId
                                )
                            }
                        }
                    }

                    PullToRefreshDefaults.Indicator(
                        state = pullToRefreshState,
                        isRefreshing = state.isLoading && !state.isInitialLoading,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 40.dp),
                        color = Color.White,
                        containerColor = Color.Transparent
                    )

                    ReelHeader(
                        onCreateReel,
                        onMuteClick = { viewModel.toggleMute() },
                        muted = viewModel.isMuted.value
                    )

                    if (state.isLoading && !state.isInitialLoading) {
                        LinearProgressIndicator(
                            color = Color.White.copy(0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .height(2.dp)
                        )
                    }
                }

            } else {
                CreateReeView(
                    viewModel = viewModel,
                    onUploadSuccess = {
                        viewModel.refreshReels()
                        onUploadSuccess()
                    },
                    onBack = onBack
                )
            }
        }
    }

    if (showBottomSheet) {
        PostCommentSheet(
            state = sheetState,
            onDismiss = { showBottomSheet = false },
            postId = selectedReelId,
            comments = commentState.items,
            currentUserPic = selectedReelImageUri,
            userComment = uiState.value.commentText,
            userCommentChanged = { viewModel.onCommentChanged(it) },
            onSendClicked = { viewModel.sendComment(selectedReelId)},
            isLoading = uiState.value.isCommenting,
            onImageClick = { onImageClicked(selectedReelUserId) },
            onLikeClicked = { viewModel.toggleCommentLike(it)},
            currentUserId = viewModel.currentUserId,
            onSendReplyClick = { commentId, username ->
                viewModel.sendReply(
                    reelId = selectedReelId,
                    parentCommentId = commentId,
                    username = username
                )
            },
            onReplyClicked = { commentId, username ->
                viewModel.onReplyClicked(commentId = commentId, userName = username)
            },
            replyingToCommentId = uiState.value.replyingToCommentId ?: "",
            userReply = uiState.value.userReply,
            userReplyChanged = { viewModel.onUserReply(it) },
            onCancelReply = { viewModel.onCancelReply() },
            lazyListState = lazyListState,
            paginatorLoading = commentState.isLoading,
            fetching = commentState.isInitialLoading,
            modifier = Modifier
        )
    }

}

@Composable
private fun ReelHeader(
    onCreateReel: () -> Unit,
    onMuteClick: () -> Unit,
    muted: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(0.7f), Color.Transparent)))
            .padding(horizontal = 16.dp, 8.dp)
    ) {
        Text(
            text = stringResource(R.string.reels),
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onCreateReel,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(0.2f)),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.plus),
                contentDescription = stringResource(R.string.createReel),
                tint = Color.White,
                modifier = Modifier
                    .size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.create),
                color = Color.White,
                style = MaterialTheme.typography.labelLarge
            )
        }
        Spacer(Modifier.width(12.dp))

        IconButton (
            onClick = onMuteClick,
            modifier = Modifier.size(38.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(0.2f))
        ) {
            AnimatedContent(
                targetState = muted,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                },
                label = "MuteAnimation"
            ) { isMuted ->
                Icon(
                    painter = if (isMuted) painterResource(R.drawable.mute) else painterResource(R.drawable.unmute),
                    contentDescription = stringResource(if (isMuted) R.string.unmute else R.string.mute),
                    tint = Color.White,
                    modifier = Modifier
                        .size(20.dp)
                )
            }

        }
    }
}

@Composable
private fun CreateReeView(
    viewModel: ReelsViewModel,
    onUploadSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.processSelectedVideo(uri) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = 8.dp, vertical = 12.dp
            )
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
            ) {
                Icon(
                    painter = painterResource(R.drawable.cancelr),
                    contentDescription = stringResource(R.string.back),
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = stringResource(R.string.createReel),
                style = MaterialTheme.typography.titleMedium,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { viewModel.uploadVideo(onUploadSuccess)},
                enabled = !state.isProcessing && state.caption.isNotBlank() && !state.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = stringResource(R.string.post),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        AnimatedVisibility(visible = state.error != null) {
            Text(
                text = state.error ?: "",
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {

            if (state.videoUri == null) {
                Spacer(Modifier.height(20.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(brush = gradient),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.video),
                        contentDescription = stringResource(R.string.video),
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                            .align(Alignment.Center)
                    )
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.uploadAV),
                    color = Color.Black,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = stringResource(R.string.videoSec),
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                )
                Spacer(Modifier.height(32.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF0F2F5))
                        .clickable { videoPicker.launch("video/*") }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.upload),
                            contentDescription = stringResource(R.string.video),
                            tint = Color.Blue,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.chooseFromD),
                            color = Color.Blue,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

            } else {

                Box(
                    modifier = Modifier.fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = state.thumbUri,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            ,
                        contentScale = ContentScale.Crop
                    )

                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .clickable { videoPicker.launch("video/*") }
                    ) {
                        Text(
                            text = stringResource(R.string.changeV),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }


                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = state.caption,
                    onValueChange = { viewModel.onCaptionChanged(it) },
                    placeholder = { Text("Add Caption..") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Blue,
                        unfocusedBorderColor = Color.LightGray
                    )
                )
            }
        }

    }
}


@OptIn(UnstableApi::class)
@Composable
private fun ReelPlayer(
    viewModel: ReelsViewModel,
    reel: Reel,
    onPlay: () -> Unit,
    isActive: Boolean
) {

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) viewModel.videoPlayer.pause()
            else if (event == Lifecycle.Event.ON_RESUME && isActive) viewModel.videoPlayer.play()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Playback control: swaps video source when page changes
    LaunchedEffect(isActive) {
        if (isActive) {
            viewModel.playVideo(reel.videoUrl)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = if (isActive) viewModel.videoPlayer else null
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                }
            },
            update = { playerView ->
                val currentPlayer = if (isActive) viewModel.videoPlayer else null
                if (playerView.player != currentPlayer) {
                    playerView.player = currentPlayer
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .clickable { onPlay() }
        )

        // Hidden only when video starts playing
        AnimatedVisibility(
            visible = !isActive || viewModel.isPlayerBuffering,
            enter = fadeIn(),
            exit = fadeOut(tween(500))
        ) {
            AsyncImage(
                model = reel.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize(),
            )
        }

        if (!viewModel.isPlayerPlaying && isActive) {
            Icon(
                painter = painterResource(R.drawable.play), // Add a play icon to your res
                contentDescription = null,
                tint = Color.White.copy(0.5f),
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.Center)
            )
        }

        if (viewModel.isPlayerBuffering && isActive) {
            CircularProgressIndicator(
                Modifier.align(Alignment.Center),
                color = Color.White
            )
        }
    }
}

@Composable
private fun ReelOverlay(
    reel: Reel,
    onLike: (String) -> Unit,
    onComment: (String) -> Unit,
    onReshare: () -> Unit,
    onImageClicked: () -> Unit,
    onFollow: (String) -> Unit,
    currentUserId: String
) {
    val isLiked = reel.likedBy.contains(currentUserId)
    val following = reel.followBy.contains(currentUserId)
    Box(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReelProfileAvatar(
                profilePic = reel.userProfilePic ?: "",
                isFollowing = following,
                onFollowClick = { onFollow(reel.userId) },
                onProfileClick = onImageClicked
            )
            AnimatedContent(
                targetState = isLiked,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                },
                label = "MuteAnimation"
            ) { liked ->
                ActionIcon(
                    if (liked) R.drawable.like else R.drawable.heart,
                    reel.likesCount.toString(),
                    tint = if (liked) Color.Red else Color.White,
                    onClick = { onLike(reel.reelId) }
                )
            }
            ActionIcon(R.drawable.chat, reel.commentCount.toString(), onClick = { onComment(reel.reelId) })
            ActionIcon(R.drawable.share, null, onClick = onReshare)
        }

        Column(modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(bottom = 100.dp, end = 80.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "@${reel.userName}",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = reel.caption,
                color = Color.White,
                maxLines = 3,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis
            )
            // Row(verticalAlignment = Alignment.CenterVertically) {
            //                Icon(painterResource(R.drawable.music), null, tint = Color.White, modifier = Modifier.size(14.dp))
            //                Spacer(Modifier.width(8.dp))
            //                Text("Original Audio • ${reel.userName}", color = Color.White, style = MaterialTheme.typography.labelSmall)
            //            }
        }
    }
}

@Composable
private fun ReelProfileAvatar(
    profilePic: String,
    isFollowing: Boolean,
    onFollowClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val followGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF4A5DFF), Color(0xFF8A3FFC), Color(0xFFFF0066))
    )
    Box(
        modifier = Modifier.padding(bottom = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AsyncImage(
            model =profilePic,
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.loading),
            error = painterResource(R.drawable.user),
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = Color.White,
                    shape = CircleShape
                )
                .clickable { onProfileClick() }

        )

        AnimatedVisibility(
            visible = !isFollowing,
            enter = scaleIn(animationSpec = spring(Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(y = 10.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(followGradient)
                    .border(2.dp, Color.Black, CircleShape)
                    .clickable { onFollowClick() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.plus),
                    contentDescription = "Follow",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

    }
}

@Composable
private fun ActionIcon(icon: Int, label: String? = null, onClick: () -> Unit, tint: Color = Color.White) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            onClick = onClick,
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
        )
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(32.dp)
                .graphicsLayer {
                    translationY = 2f
                }
        )
        Spacer(Modifier.height(4.dp))
        label?.let {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    shadow = Shadow(
                        color = Color.Black.copy(0.5f),
                        offset = Offset(2f, 2f),
                        blurRadius = 4f
                    )
                ),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }


}